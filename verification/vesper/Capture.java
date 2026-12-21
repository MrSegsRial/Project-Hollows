package hollow.client;
import hollow.*;
import net.minecraft.world.*;
import java.io.File;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import static hollow.client.SystemClient.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class Capture {
 static boolean launched,granted;
 static int tick;
 @SubscribeEvent public static void run(TickEvent.ClientTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END)return;
  if(!launched&&mc.currentScreen instanceof net.minecraft.client.gui.GuiMainMenu){
   launched=true;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.enableVsync=false;
   mc.gameSettings.renderDistanceChunks=5;mc.gameSettings.guiScale=2;
   mc.launchIntegratedServer("attr"+System.currentTimeMillis(),"Demo",new WorldSettings(125,GameType.SURVIVAL,false,false,WorldType.FLAT).enableCommands());
  }
  if(mc.player==null||mc.getIntegratedServer()==null)return;
  if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){mc.player.respawnPlayer();mc.displayGuiScreen(null);return;}
  if(mc.currentScreen!=null)return;
  mc.inGameHasFocus=true;
  ++tick;
  if(tick==5)mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
  if(tick==10)server(p->{
   p.world.getGameRules().setOrCreateGameRule("doMobSpawning","false");
   p.connection.setPlayerLocation(.5,4,-4.5,0,-6);
   p.world.getChunk(0,0);v=new Vesper(p.world);v.setLocationAndAngles(.5,4,1.5,180,0);System.out.println("SPAWN "+p.world.spawnEntity(v));
  });
  final int time=tick; if(time%5==0&&time>=20)server(p->{
   System.out.println("VESPER "+time+" "+v.action()+" "+v.isDead+" "+v.ticksExisted+" "+v.age()+" "+v.second()+" hp "+p.getHealth());
   p.setHealth(20);p.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.MAX_HEALTH).setBaseValue(200);p.setHealth(200);
   if(time>=80)p.connection.setPlayerLocation(.5,4,v.posZ-(v.clip().loop?2.9:6.0),0,-5);
   if(time==160)v.setHealth(475);
  });
  if(tick>=30&&tick%2==0)save("vesper"+tick);
  if(tick==440)mc.shutdown();
 }
 static Vesper v;
 static void server(java.util.function.Consumer<net.minecraft.entity.player.EntityPlayerMP> f){
  mc.getIntegratedServer().addScheduledTask(()->{
   try{f.accept(mc.getIntegratedServer().getPlayerList().getPlayers().get(0));}
   catch(Throwable t){System.err.println("VESPER FAILED");t.printStackTrace();}
  });
 }
 static void save(String name)throws Exception{
  javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new File(name+".png"));
 }
}
