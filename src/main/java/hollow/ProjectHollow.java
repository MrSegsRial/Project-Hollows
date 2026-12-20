package hollow;

import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

@Mod(dependencies="required-after:geckolib3",modid="projecthollow",name="Project Hollow",version="0.0.6",acceptableRemoteVersions="[0.0.6]",acceptedMinecraftVersions="[1.12.2]")
@Mod.EventBusSubscriber(modid="projecthollow")
public final class ProjectHollow {
    public static class Proxy {
        public void models() {}
        public void slowed(int[] ids,int tint){}
        public void shake(Ethereal mob) {}
        public Crystal at(net.minecraft.util.math.BlockPos p) { return null; }
        public void stains(long[] data) {}
        public void crystals(long[] data) {}
        public void fractures(long[] positions) {}
        public void air(int state) {}
        public void defense(int k,int t,int w){}
        public void receive(double[] geometry) {}
    }
    @SidedProxy(clientSide="hollow.client.HollowRenderer",serverSide="hollow.ProjectHollow$Proxy")
    public static Proxy proxy;
    static final SimpleNetworkWrapper channel=NetworkRegistry.INSTANCE.newSimpleChannel("projecthollow");
    private static final Map<EntityPlayerMP,long[]> meshes=new WeakHashMap<>();
    private static final Map<EntityPlayerMP,long[]> sent=new WeakHashMap<>();
    private static final Map<EntityPlayerMP,double[]> last=new WeakHashMap<>();

    @Mod.EventHandler public void init(FMLPreInitializationEvent event) {
        software.bernie.geckolib3.GeckoLib.initialize();
        net.minecraftforge.common.config.Configuration cfg=new net.minecraftforge.common.config.Configuration(event.getSuggestedConfigurationFile());
        if(!cfg.hasKey("migration","judge")){
            if(HollowConfig.corruptionInterval==10)cfg.get("general","corruptionInterval",40).set(HollowConfig.corruptionInterval=40);
            if(HollowConfig.globalAttempts==96)cfg.get("general","globalAttempts",32).set(HollowConfig.globalAttempts=32);
            if(HollowConfig.hollowAttempts==16)cfg.get("general","hollowAttempts",4).set(HollowConfig.hollowAttempts=4);
            cfg.get("migration","judge",true);cfg.save();
        }
        if(!cfg.hasKey("migration","ascension")){
            if(HollowConfig.dashCooldown==14)cfg.get("general","dashCooldown",10).set(HollowConfig.dashCooldown=10);
            if(HollowConfig.dashDistance==3.5)cfg.get("general","dashDistance",4.0).set(HollowConfig.dashDistance=4.0);
            if(HollowConfig.dashSpeed==17.5)cfg.get("general","dashSpeed",20.0).set(HollowConfig.dashSpeed=20.0);
            if(HollowConfig.dashProtection==3)cfg.get("general","dashProtection",4).set(HollowConfig.dashProtection=4);
            if(HollowConfig.dilationCooldown==160)cfg.get("general","dilationCooldown",80).set(HollowConfig.dilationCooldown=80);
            cfg.get("migration","ascension",true);
            cfg.save();
        }
        net.minecraftforge.fml.common.registry.EntityRegistry.registerModEntity(new net.minecraft.util.ResourceLocation("projecthollow","ethereal"),Ethereal.class,"projecthollow.ethereal",1,this,96,2,true);
        net.minecraftforge.fml.common.registry.EntityRegistry.registerModEntity(new net.minecraft.util.ResourceLocation("projecthollow","annaza"),Annaza.class,"projecthollow.annaza",2,this,128,1,true);
        net.minecraftforge.fml.common.registry.EntityRegistry.registerModEntity(new net.minecraft.util.ResourceLocation("projecthollow","prism"),Prism.class,"projecthollow.prism",3,this,96,1,true);
        proxy.models();
        channel.registerMessage(Parry.class,Parry.class,7,Side.SERVER);
        channel.registerMessage(PacketDefense.class,PacketDefense.class,8,Side.CLIENT);
        channel.registerMessage(Dilation.class,Dilation.class,6,Side.CLIENT);
        channel.registerMessage(Dash.class,Dash.class,5,Side.SERVER);
        channel.registerMessage(PacketStains.class,PacketStains.class,4,Side.CLIENT);
        channel.registerMessage(PacketCrystals.class,PacketCrystals.class,3,Side.CLIENT);
        channel.registerMessage(PacketAir.class,PacketAir.class,2,Side.CLIENT);
        channel.registerMessage(PacketFissures.class,PacketFissures.class,1,Side.CLIENT);
        channel.registerMessage(PacketHollowSync.class,PacketHollowSync.class,0,Side.CLIENT);
    }

    @Mod.EventHandler public void start(FMLServerStartingEvent event) {
        last.clear();
        Stains.sent.clear();
        sent.clear();
        meshes.clear();
        event.registerServerCommand(new CommandHollow());
    }

    @SubscribeEvent public static void tick(TickEvent.WorldTickEvent event) {
        if (event.side!=Side.SERVER || event.phase!=TickEvent.Phase.END || event.world.provider.getDimension()!=0) return;
        WorldServer w=(WorldServer)event.world;
        HollowManager m=HollowManager.get(w);
        if (++m.elapsed>=HollowConfig.intervalTicks) {
            int dt=m.elapsed;
            m.elapsed=0;
            if (!m.all.isEmpty()) m.advance(dt);
        }
        long now=w.getTotalWorldTime();
        for(Sanctuary site:m.palaces.values())site.tick(m);
        long before=System.nanoTime();
        if(now%20==0) m.crystals.reconcile();
        if(now%20==0)m.population.tick();
        if((now+1)%HollowConfig.localInterval==0) m.corruption.local(w);
        if(now%20==7) m.crystals.step();
        if(now%20==0 || now%HollowConfig.corruptionInterval==0)
            m.corruption.process(w,now%20==0,now%HollowConfig.corruptionInterval==0);
        m.corruption.drain(w);
        m.corruption.measure(System.nanoTime()-before);
        m.space.update(w);
        if (w.getTotalWorldTime()%10!=0) return;
        last.keySet().removeIf(p->p.world!=w || !w.playerEntities.contains(p));
        sent.keySet().retainAll(last.keySet());
        Stains.sent.keySet().retainAll(last.keySet());
        meshes.keySet().retainAll(last.keySet());
        for (net.minecraft.entity.player.EntityPlayer player:w.playerEntities) {
            EntityPlayerMP p=(EntityPlayerMP)player;
            if(now%20==0)Stains.sync(p);
            Distortion.Travel travel=m.space.players.get(p.getUniqueID());
            int air=PacketAir.state(m,travel.inside);
            if(air!=travel.air || !last.containsKey(p)) {
                channel.sendTo(new PacketAir(air),p);
                travel.air=air;
            }
            long[] data=m.crystals.nearby(p.posX,p.posY,p.posZ,212);
            if(!Arrays.equals(meshes.get(p),data)) {
                channel.sendTo(new PacketCrystals(data),p);
                meshes.put(p,data);
            }
            long[] nearby=m.space.rifts.values().stream().filter(f->f.pos.distanceSqToCenter(p.posX,p.posY,p.posZ)<144*144)
                .mapToLong(f->f.pos.toLong()).toArray();
            if(!Arrays.equals(sent.get(p),nearby)) {
                channel.sendTo(new PacketFissures(nearby),p);
                sent.put(p,nearby);
            }
            double[] view=HollowManager.visible(m,p.posX,p.posY,p.posZ);
            if (!Arrays.equals(last.get(p),view)) {
                channel.sendTo(new PacketHollowSync(view),p);
                last.put(p,view);
            }
        }
    }

}
