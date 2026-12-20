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
 static boolean launched;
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
  if(tick==22)mc.getIntegratedServer().addScheduledTask(()->mc.getIntegratedServer().getPlayerList().getPlayers().get(0).onKillCommand());
  if(tick>42&&profile!=null&&profile.awake&&profile.level==1){
   mc.getIntegratedServer().addScheduledTask(()->PlayerSystem.grantXP(mc.getIntegratedServer().getPlayerList().getPlayers().get(0),50000));
   tick=43;
  }
  if(tick==60)PlayerSystem.Allocate.request(new int[]{4,10,17,27,2,2},profile.revision);
  if(tick==78)mc.getIntegratedServer().addScheduledTask(()->{
   net.minecraft.entity.player.EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayers().get(0);
   System.out.println("ATTR before heal "+p.getHealth()+"/"+p.getMaxHealth()+" armor="+PlayerStats.of(p).get("armor"));
   p.heal(29);p.setAbsorptionAmount(6);
  });
  if(tick==90){
   mc.ingameGUI.getChatGUI().clearChatMessages(false);
   mc.player.rotationPitch=mc.player.prevRotationPitch=0;
   mc.player.rotationYaw=mc.player.prevRotationYaw=0;
   position=PanelSpace.Position.CENTER;page=null;open(Page.STATUS);
   Hologram.stats.select(2,profile);Hologram.stats.select(2,profile);
  }
  if(tick==135){save("allocation");page=null;mc.gameSettings.guiScale=3;Dash.request(1,0);}
  if(tick==153){save("hud");mc.gameSettings.guiScale=1;open(Page.STATUS);Hologram.stats.select(14,profile);}
  if(tick==167)mc.getIntegratedServer().addScheduledTask(()->{
   net.minecraft.entity.player.EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayers().get(0);
   p.setAbsorptionAmount(0);p.setItemStackToSlot(net.minecraft.inventory.EntityEquipmentSlot.CHEST,new net.minecraft.item.ItemStack(net.minecraft.init.Items.DIAMOND_CHESTPLATE));
  });
  if(tick==174)mc.getIntegratedServer().addScheduledTask(()->{
   net.minecraft.entity.player.EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayers().get(0);
   float old=p.getHealth();p.attackEntityFrom(new net.minecraft.util.DamageSource("probe"),10);
   System.out.println("ATTR armor="+PlayerStats.of(p).get("armor")+" vanilla="+p.getTotalArmorValue()+" loss="+(old-p.getHealth()));
  });
  if(tick==192){save("derived");mc.shutdown();}
 }
 static void save(String name)throws Exception{
  javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new File(name+".png"));
 }
}
