package hollow.client;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import static hollow.client.SystemClient.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class LocalClient {
 static int tick;
 @SubscribeEvent public static void run(TickEvent.ClientTickEvent e){
  if(e.phase!=TickEvent.Phase.END||!Boolean.getBoolean("probe"))return;
  mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.renderDistanceChunks=2;
  if(mc.player==null||profile==null||!profile.awake)return;
  ++tick;
  if(tick==10&&mc.player.getName().equals("Alice")&&profile.view.getLong("gold")==100)open(Page.SHOP);
  if(tick==45&&page==Page.SHOP){select(5);select(6);select(7);}
  if(tick==130)System.out.println("LOCAL owner "+mc.player.getName()+" "+profile.view.getLong("gold")+" XP "+profile.xp);
 }
}
