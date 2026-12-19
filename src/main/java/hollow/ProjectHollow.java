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

@Mod(modid="projecthollow",name="Project Hollow",version="0.0.1",acceptedMinecraftVersions="[1.12.2]")
@Mod.EventBusSubscriber(modid="projecthollow")
public final class ProjectHollow {
    public static class Proxy {
        public void receive(double[] geometry) {}
    }
    @SidedProxy(clientSide="hollow.client.HollowRenderer",serverSide="hollow.ProjectHollow$Proxy")
    public static Proxy proxy;
    private static final SimpleNetworkWrapper channel=NetworkRegistry.INSTANCE.newSimpleChannel("projecthollow");
    private static final Map<EntityPlayerMP,double[]> last=new WeakHashMap<>();

    @Mod.EventHandler public void init(FMLPreInitializationEvent event) {
        channel.registerMessage(PacketHollowSync.class,PacketHollowSync.class,0,Side.CLIENT);
    }

    @Mod.EventHandler public void start(FMLServerStartingEvent event) {
        last.clear();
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
        if (w.getTotalWorldTime()%10!=0) return;
        last.keySet().removeIf(p->p.world!=w || !w.playerEntities.contains(p));
        for (net.minecraft.entity.player.EntityPlayer player:w.playerEntities) {
            EntityPlayerMP p=(EntityPlayerMP)player;
            double[] view=HollowManager.visible(m,p.posX,p.posY,p.posZ);
            if (!Arrays.equals(last.get(p),view)) {
                channel.sendTo(new PacketHollowSync(view),p);
                last.put(p,view);
            }
        }
    }

}
