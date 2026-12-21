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

@Mod(dependencies="required-after:geckolib3",modid="projecthollow",name="Project: Ascension",version="0.0.9.1",acceptableRemoteVersions="[0.0.9.1]",acceptedMinecraftVersions="[1.12.2]")
@Mod.EventBusSubscriber(modid="projecthollow")
public final class ProjectHollow {
    @Mod.Instance("projecthollow") public static ProjectHollow instance;
    public static class Proxy {
        public void gate(GateStatus m){}
        public Object equipment(net.minecraft.entity.player.EntityPlayer p){return null;}
        public void models() {}
        public void system(SystemProfile profile,boolean welcome) {}
        public void slowed(int[] ids,int tint){}
        public void defense(int k,int t,int w){}
    }
    @SidedProxy(clientSide="hollow.client.HollowRenderer",serverSide="hollow.ProjectHollow$Proxy")
    public static Proxy proxy;
    static final SimpleNetworkWrapper channel=NetworkRegistry.INSTANCE.newSimpleChannel("projecthollow");

    @Mod.EventHandler public void init(FMLPreInitializationEvent event) {
        net.minecraftforge.common.config.Configuration cfg=new net.minecraftforge.common.config.Configuration(event.getSuggestedConfigurationFile());
        if(!cfg.hasKey("migration","ascension")){
            if(HollowConfig.dashCooldown==14)cfg.get("general","dashCooldown",10).set(HollowConfig.dashCooldown=10);
            if(HollowConfig.dashDistance==3.5)cfg.get("general","dashDistance",4.0).set(HollowConfig.dashDistance=4.0);
            if(HollowConfig.dashSpeed==17.5)cfg.get("general","dashSpeed",20.0).set(HollowConfig.dashSpeed=20.0);
            if(HollowConfig.dashProtection==3)cfg.get("general","dashProtection",4).set(HollowConfig.dashProtection=4);
            if(HollowConfig.dilationCooldown==160)cfg.get("general","dilationCooldown",80).set(HollowConfig.dilationCooldown=80);
            cfg.get("migration","ascension",true);
            cfg.save();
        }
        net.minecraftforge.fml.common.registry.EntityRegistry.registerModEntity(new net.minecraft.util.ResourceLocation("projecthollow","annaza"),Annaza.class,"projecthollow.annaza",2,this,128,1,true);
        software.bernie.geckolib3.GeckoLib.initialize();
        Roster.register(this,cfg);
        Portal.register(this);
        Stones.init(cfg);
        EssenceAudio.init(cfg);
        PlayerSystem.init(cfg);
        Artifacts.configure(event.getModConfigurationDirectory());
        Loot.init(cfg);
        NetworkRegistry.INSTANCE.registerGuiHandler(this,new EquipmentWindow.Handler());
        channel.registerMessage(EquipmentWindow.Open.class,EquipmentWindow.Open.class,13,Side.SERVER);
        proxy.models();
        channel.registerMessage(Shop.class,Shop.class,12,Side.SERVER);
        channel.registerMessage(GateStatus.class,GateStatus.class,11,Side.CLIENT);
        channel.registerMessage(Parry.class,Parry.class,7,Side.SERVER);
        channel.registerMessage(PacketDefense.class,PacketDefense.class,8,Side.CLIENT);
        channel.registerMessage(Dilation.class,Dilation.class,6,Side.CLIENT);
        channel.registerMessage(Dash.class,Dash.class,5,Side.SERVER);
    }
    @Mod.EventHandler public void start(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandHollow());
        event.registerServerCommand(new PlayerSystem());
        event.registerServerCommand(new Gold());
    }

    @SubscribeEvent public static void tick(TickEvent.WorldTickEvent event) {
        if(event.side!=Side.SERVER||event.phase!=TickEvent.Phase.END)return;
        int dim=event.world.provider.getDimension();
        if((dim==0||dim==HollowConfig.dungeonDimension)&&event.world.getTotalWorldTime()%20==0){
            WorldServer world=(WorldServer)event.world;
            GateStatus.update(world,Portal.manager(world));
        }
        if(dim==HollowConfig.dungeonDimension&&event.world.getTotalWorldTime()%5==0){
            HollowManager data=Portal.manager((WorldServer)event.world);
            for(net.minecraft.entity.player.EntityPlayer p:event.world.playerEntities){Dungeon.Run run=data.runs.get(Portal.current(p));if(run!=null)run.visit((EntityPlayerMP)p,data);}
        }
        if(dim!=0)return;
        HollowManager data=HollowManager.get((WorldServer)event.world);
        data.depths.tick(data);
        for(Sanctuary site:data.palaces.values())site.tick(data);
    }
}
