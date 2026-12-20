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
   mc.gameSettings.renderDistanceChunks=2;mc.gameSettings.guiScale=2;
   mc.launchIntegratedServer("attr"+System.currentTimeMillis(),"Demo",new WorldSettings(125,GameType.SURVIVAL,false,false,WorldType.FLAT).enableCommands());
  }
  if(mc.player==null||mc.getIntegratedServer()==null)return;
  if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){mc.player.respawnPlayer();mc.displayGuiScreen(null);return;}
  if(mc.currentScreen!=null)return;
  mc.inGameHasFocus=true;
  ++tick;
  if(tick==5)mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
  if(tick==20)server(ServerCheck::fill);
  if(tick==50)server(p->p.onKillCommand());
  if(tick==110){
   server(ServerCheck::respawn);
   mc.ingameGUI.getChatGUI().clearChatMessages(false);
   mc.player.rotationPitch=mc.player.prevRotationPitch=0;
   mc.player.rotationYaw=mc.player.prevRotationYaw=0;
   position=PanelSpace.Position.CENTER;page=null;open(Page.INVENTORY);
  }
  if(tick==150){
   save("rings");
   if(profile.view.hasKey("slot5")&&!profile.view.hasKey("slot6"))System.out.println("RINGS PASS sync");
   select(0);
  }
  if(tick==175){
   server(ServerCheck::removed);
   if(!profile.view.hasKey("slot0"))System.out.println("RINGS PASS removal sync");
  }
  if(tick==185){
   server(p->{
    long t=p.world.getTotalWorldTime();
    PlayerStats.of(p).put(new Attributes.Mod("Sprint","AGI",Attributes.Source.BUFF,Attributes.Op.FLAT,8,t+800));
    PlayerStats.of(p).put(new Attributes.Mod("Fatigue","AGI",Attributes.Source.DEBUFF,Attributes.Op.PERCENT,-.15,t+450));
   });
   open(Page.STATUS);select(21);
  }
  if(tick==225){save("agility");select(16);select(15);}
  if(tick==245){save("effects");select(16);select(26);}
  if(tick==265){save("derivedDetail");mc.shutdown();}
 }
 static void server(java.util.function.Consumer<net.minecraft.entity.player.EntityPlayerMP> f){
  mc.getIntegratedServer().addScheduledTask(()->{
   try{f.accept(mc.getIntegratedServer().getPlayerList().getPlayers().get(0));}
   catch(Throwable t){System.err.println("RINGS FAILED");t.printStackTrace();}
  });
 }
 static void save(String name)throws Exception{
  javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new File(name+".png"));
 }
}
