package hollow;
import java.util.*;
import net.minecraft.entity.player.*;
import net.minecraft.network.play.client.CPacketClientStatus;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Disposable local test world only. Excluded from normal source sets. */
@Mod.EventBusSubscriber(modid="projecthollow")
public class RecoveryProbe {
 static Dungeon.Run run;
 static int time;
 static Set<UUID> enemies;
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
    if(e.phase!=TickEvent.Phase.START)return;
    net.minecraft.server.MinecraftServer s=FMLCommonHandler.instance().getMinecraftServerInstance();
    EntityPlayerMP p=s.getPlayerList().getPlayerByUsername("Observer");
    if(p==null)return;
    if(time==0){
        p.connection.setPlayerLocation(200.5,4,200.5,0,0);
        run=Portal.create(s.getWorld(0),new BlockPos(200,4,203),0,false);
    }
    if(time==40||time==215)Portal.travel(p,run.id,false);
    if(time==95)p.connection.setPlayerLocation(Dungeon.center(run.id)+.5,64,7,0,0);
    if(time==115){enemies=new HashSet<>(run.active);p.onKillCommand();}
    if(time==145&&p.getHealth()<=0)p.connection.processClientStatus(new CPacketClientStatus(CPacketClientStatus.State.PERFORM_RESPAWN));
    if(time==190)p.connection.setPlayerLocation(200.5,4,200.5,0,0);
    if(time==255)p.connection.disconnect(new TextComponentString("Reconnect to test dungeon recovery"));
    if(time==320)Portal.travel(p,run.id,true);
    if(time<=360&&time%20==0)System.out.println("RECOVERY "+time+" dim="+p.dimension+" hp="+p.getHealth()+" same="+run.active.equals(enemies)+" "+run+" "+PlayerSystem.load(p).save());
    time++;
 }
}
