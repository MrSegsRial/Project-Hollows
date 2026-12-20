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
        orbXP=cfg.getBoolean("convertOrbs","system",false,"Copy collected orb XP into the System");
        SystemProfile.base=cfg.getInt("baseXP","system",100,1,1000000,"Initial XP threshold");
        double power=cfg.get("system","exponent",1.65).getDouble();
        SystemProfile.exponent=Double.isFinite(power)?Math.max(1,Math.min(4,power)):1.65;
        SystemProfile.reward=cfg.getInt("points","system",3,1,100,"Points per level");
        if(cfg.hasChanged())cfg.save();
        ProjectHollow.channel.registerMessage(Snapshot.class,Snapshot.class,9,Side.CLIENT);
        ProjectHollow.channel.registerMessage(Allocate.class,Allocate.class,10,Side.SERVER);
    }

    // Forge copies the persisted subtag across respawns, including End returns.
    static SystemProfile load(EntityPlayerMP player){
        SystemProfile p=SystemProfile.read(player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).getCompoundTag(KEY));
        p.needed=SystemProfile.threshold(p.level);
        if(p.xp>=p.needed)p.advance(p.xp);
        return p;
    }

    private static void publish(EntityPlayerMP player,SystemProfile data,boolean welcome){
        NBTTagCompound root=player.getEntityData();
        NBTTagCompound persisted=root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        persisted.setTag(KEY,data.save());
        root.setTag(EntityPlayer.PERSISTED_NBT_TAG,persisted);
        Snapshot packet=new Snapshot();
        packet.data=data;
        packet.welcome=welcome;
        ProjectHollow.channel.sendTo(packet,player);
    }

    private static void sync(EntityPlayer player,boolean death){
        if(!(player instanceof EntityPlayerMP) || player instanceof FakePlayer)return;
        EntityPlayerMP owner=(EntityPlayerMP)player;
        SystemProfile data=load(owner);
        publish(owner,data,death && data.awaken());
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
        public void toBytes(ByteBuf b){b.writeBoolean(welcome);ByteBufUtils.writeTag(b,data.save());}
        public void fromBytes(ByteBuf b){welcome=b.readBoolean();data=SystemProfile.read(ByteBufUtils.readTag(b));}
        public IMessage onMessage(Snapshot m,MessageContext ctx){
            ProjectHollow.proxy.system(m.data,m.welcome);
            return null;
        }
    }

    public static class Allocate implements IMessage,IMessageHandler<Allocate,IMessage>{
        int index;
        long revision;
        public static void request(int index,long revision){
            Allocate m=new Allocate();
            m.index=index;
            m.revision=revision;
            ProjectHollow.channel.sendToServer(m);
        }
        public void toBytes(ByteBuf b){b.writeByte(index);b.writeLong(revision);}
        public void fromBytes(ByteBuf b){index=b.readByte();revision=b.readLong();}
        public IMessage onMessage(Allocate m,MessageContext ctx){
            EntityPlayerMP owner=ctx.getServerHandler().player;
            owner.getServerWorld().addScheduledTask(()->{
                if(!owner.isEntityAlive() || owner.connection.player!=owner || owner.hasDisconnected())return;
                SystemProfile p=load(owner);
                if(p.spend(m.index,m.revision))publish(owner,p,false);
            });
            return null;
        }
    }

    public String getName(){return "phsystem";}
    public int getRequiredPermissionLevel(){return 2;}
    public String getUsage(ICommandSender s){return "/phsystem <player> awaken | xp <amount> | levels <count> | inspect";}
    public void execute(MinecraftServer server,ICommandSender s,String[] args)throws CommandException{
        if(args.length<2)throw new WrongUsageException(getUsage(s));
        EntityPlayerMP player=getPlayer(server,s,args[0]);
        SystemProfile p=load(player);
        boolean welcome=false;
        if(args.length==2 && args[1].equals("awaken"))welcome=p.awaken();
        else if(args.length==3 && p.awake && args[1].equals("xp"))p.grant(parseInt(args[2],1,10000000));
        else if(args.length==3 && p.awake && args[1].equals("levels")){
            int count=parseInt(args[2],1,100);
            for(int i=0;i<count && p.level<SystemProfile.LIMIT;i++){
                p.advance(p.needed);
                p.revision++;
            }
        }else if(args.length!=2 || !args[1].equals("inspect"))throw new WrongUsageException(getUsage(s));
        publish(player,p,welcome);
        s.sendMessage(new TextComponentString(player.getName()+" "+p.save()));
    }
}
