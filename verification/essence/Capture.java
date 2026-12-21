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
  if(tick==20)server(Check::init);
  if(tick==45){
    for(Stones s:Stones.items){
     net.minecraft.client.renderer.ItemModelMesher m=mc.getRenderItem().getItemModelMesher();
     if(m.getItemModel(new net.minecraft.item.ItemStack(s))==m.getModelManager().getMissingModel())throw new AssertionError(s.rank);
    }
    System.out.println("ESSENCE PASS all models");
    mc.player.rotationPitch=mc.player.prevRotationPitch=mc.player.rotationYaw=mc.player.prevRotationYaw=0;
    position=PanelSpace.Position.CENTER;page=null;open(Page.SHOP);
  }
  if(tick==80){for(int i=0;i<5;i++)select(4);select(6);}
  if(tick==90){save("shop");token=profile.view.getCompoundTag("shop").getLong("token");select(7);}
  if(tick==103)Shop.request(token,0,6);
  if(tick==115){save("sold");server(Check::persist);}
  if(tick==160)server(p->{if(Gold.balance(p)!=4075000000L||!p.isEntityAlive())throw new AssertionError();System.out.println("ESSENCE PASS server respawn");});
  if(tick==175){
   if(profile.view.getLong("gold")==4075000000L)System.out.println("ESSENCE PASS respawn balance sync");
   mc.shutdown();
  }
 }
 static long token;
 @SubscribeEvent public static void audio(net.minecraftforge.client.event.sound.PlaySoundEvent e){
  if(e.getName().contains("ashjaw_detect"))System.out.println("ESSENCE PASS playback hook");
 }
 static void server(java.util.function.Consumer<net.minecraft.entity.player.EntityPlayerMP> f){
  mc.getIntegratedServer().addScheduledTask(()->{
   try{f.accept(mc.getIntegratedServer().getPlayerList().getPlayers().get(0));}
   catch(Throwable t){System.err.println("ESSENCE FAILED");t.printStackTrace();}
  });
 }
 static void save(String name)throws Exception{
  javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new File(name+".png"));
 }
}
