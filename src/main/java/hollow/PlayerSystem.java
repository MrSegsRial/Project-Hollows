package hollow;

import io.netty.buffer.ByteBuf;
import net.minecraft.command.*;
import net.minecraft.entity.player.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class PlayerSystem extends CommandBase {
    private static final String KEY="HollowSystem";
    private static final ResourceLocation ID=new ResourceLocation("projecthollow","system.open");
    public static final SoundEvent OPEN=new SoundEvent(ID).setRegistryName(ID);

    @SubscribeEvent public static void sounds(RegistryEvent.Register<SoundEvent> e){
        e.getRegistry().register(OPEN);
    }

    private static boolean orbXP;
    static void init(Configuration cfg){
        MonsterXP.configure(cfg);
        PlayerStats.configure(cfg);
        orbXP=cfg.getBoolean("convertOrbs","system",false,"Copy collected orb XP into the System");
        SystemProfile.LIMIT=cfg.getInt("levelCap","essence",200,1,10000,"Maximum level");
        SystemProfile.base=cfg.getInt("baseXP","essence",25,1,1000000,"Initial XP threshold");
        double power=cfg.get("essence","exponent",1.5).getDouble();
        SystemProfile.exponent=Double.isFinite(power)?Math.max(1,Math.min(4,power)):1.5;
        SystemProfile.reward=cfg.getInt("points","essence",3,0,100,"Points per level");
        if(cfg.hasChanged())cfg.save();
        ProjectHollow.channel.registerMessage(Snapshot.class,Snapshot.class,9,Side.CLIENT);
        ProjectHollow.channel.registerMessage(Allocate.class,Allocate.class,10,Side.SERVER);

    }

    // Forge copies the persisted subtag across respawns, including End returns.
    static SystemProfile load(EntityPlayerMP player){
        return SystemProfile.restore(player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getCompoundTag(KEY));
    }

    static void publish(EntityPlayerMP player,SystemProfile data,boolean welcome){
        NBTTagCompound root=player.getEntityData();
        NBTTagCompound persisted=root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        persisted.setTag(KEY,data.save());
        root.setTag(EntityPlayer.PERSISTED_NBT_TAG,persisted);
        PlayerStats.refresh(player,data);
        data.view.setLong("gold",Gold.balance(player));
        Snapshot packet=new Snapshot();
        packet.data=data;
        packet.welcome=welcome;
        ProjectHollow.channel.sendTo(packet,player);
    }

    private static void sync(EntityPlayer player,boolean death){
        if(!(player instanceof EntityPlayerMP) || player instanceof FakePlayer)return;
        EntityPlayerMP owner=(EntityPlayerMP)player;
        RingSlots.attach(owner);
        SystemProfile data=load(owner);
        if(death)PlayerStats.persistent(owner).removeTag("AscensionReserve");
        publish(owner,data,death && data.awaken());
        PacketDefense.send(owner,0,Dash.remaining(owner),0);
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){sync(e.player,false);}
    @SubscribeEvent public static void changed(PlayerEvent.PlayerChangedDimensionEvent e){sync(e.player,false);}
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){sync(e.player,!e.isEndConquered());}

    @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
    public static void pickup(net.minecraftforge.event.entity.player.PlayerPickupXpEvent e){
        if(orbXP && e.getEntityPlayer() instanceof EntityPlayerMP)
            grantXP((EntityPlayerMP)e.getEntityPlayer(),e.getOrb().getXpValue());
    }

    public static boolean grantXP(EntityPlayerMP player,int amount){
        if(player instanceof FakePlayer || !player.getServerWorld().isCallingFromMinecraftThread())return false;
        SystemProfile data=load(player);
        if(!data.grant(amount))return false;
        publish(player,data,false);
        return true;
    }

    public static class Snapshot implements IMessage,IMessageHandler<Snapshot,IMessage>{
        SystemProfile data;
        boolean welcome;
        public void toBytes(ByteBuf b){b.writeBoolean(welcome);ByteBufUtils.writeTag(b,data.save());ByteBufUtils.writeTag(b,data.view);}
        public void fromBytes(ByteBuf b){welcome=b.readBoolean();data=SystemProfile.read(ByteBufUtils.readTag(b));data.view=ByteBufUtils.readTag(b);}
        public IMessage onMessage(Snapshot m,MessageContext ctx){
            ProjectHollow.proxy.system(m.data,m.welcome);
            return null;
        }
    }

    public static class Allocate implements IMessage,IMessageHandler<Allocate,IMessage>{
        int[] batch;
        long revision;
        private static final java.util.Map<EntityPlayerMP,Long> last=new java.util.WeakHashMap<>();
        public static void request(int[] points,long revision){
            Allocate m=new Allocate();
            m.batch=points.clone();m.revision=revision;
            ProjectHollow.channel.sendToServer(m);
        }
        public void toBytes(ByteBuf b){b.writeLong(revision);for(int v:batch)b.writeInt(v);}
        public void fromBytes(ByteBuf b){
            batch=null;
            if(b.readableBytes()!=32){b.skipBytes(b.readableBytes());return;}
            revision=b.readLong();
            int[] a=new int[6];
            for(int i=0;i<6;i++)a[i]=b.readInt();
            for(int v:a)if(v<0)return;
            batch=a;
        }
        public IMessage onMessage(Allocate m,MessageContext ctx){
            if(m.batch==null)return null;
            EntityPlayerMP owner=ctx.getServerHandler().player;
            synchronized(last){
                long now=System.nanoTime();
                Long old=last.get(owner);
                if(old!=null&&now-old<100000000L)return null;
                last.put(owner,now);
            }
            owner.getServerWorld().addScheduledTask(()->{
                if(!owner.isEntityAlive()||owner.connection.player!=owner||owner.hasDisconnected())return;
                SystemProfile p=load(owner);
                if(p.allocate(m.batch,m.revision,PlayerStats.rules))publish(owner,p,false);
            });
            return null;
        }
    }

    public String getName(){return "phsystem";}
    public int getRequiredPermissionLevel(){return 2;}
    public String getUsage(ICommandSender s){return "/phsystem <player> inspect|grant <points>|reset";}
    public void execute(MinecraftServer server,ICommandSender s,String[] args)throws CommandException{
        if(args.length<2)throw new WrongUsageException(getUsage(s));
        EntityPlayerMP player=getPlayer(server,s,args[0]);
        SystemProfile p=load(player);
        if(args.length==2&&args[1].equals("inspect")){
            Attributes stats=PlayerStats.of(player);
            s.sendMessage(new TextComponentString(player.getName()+" "+p.save()));
            for(String id:PlayerStats.rules.ids()){
                Attributes.Value v=stats.value(id);
                s.sendMessage(new TextComponentString(id+" "+v.total+" (base "+v.base+", flat "+v.flat+", pct "+v.percent+", x"+v.factor+")"));
            }
            return;
        }
        if(!p.awake)throw new CommandException("System locked");
        if(args.length==3&&args[1].equals("grant")){
            int n=parseInt(args[2],1,1000000);
            if((long)n+p.points+java.util.Arrays.stream(p.stats).sum()>1000000000L)throw new CommandException("Point limit");
            p.points+=n;
        }else if(args.length==2&&args[1].equals("reset")){
            p.points=Math.addExact(p.points,java.util.Arrays.stream(p.stats).sum());
            java.util.Arrays.fill(p.stats,0);
        }else throw new WrongUsageException(getUsage(s));
        p.revision++;publish(player,p,false);
        s.sendMessage(new TextComponentString(player.getName()+" available points "+p.points));
    }
}
