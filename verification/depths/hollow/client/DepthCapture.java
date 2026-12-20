package hollow.client;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraft.inventory.ClickType;
import static hollow.client.SystemClient.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class DepthCapture {
 static String shot;
 static int delay,t;
 @SubscribeEvent public static void chat(net.minecraftforge.client.event.ClientChatReceivedEvent e){
    String msg=e.getMessage().getUnformattedText();
    if(msg.startsWith("SHOT ")){shot=msg.substring(5);delay=20;e.setCanceled(true);}
 }
 static void click(int i){mc.playerController.windowClick(0,i,0,ClickType.PICKUP,mc.player);}
 static void photo(String id)throws Exception{
    javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new java.io.File(id+".png"));
    System.out.println("PHOTO "+id);
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e)throws Exception{
    if(e.phase!=TickEvent.Phase.END||mc.player==null)return;
    if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){mc.player.respawnPlayer();mc.displayGuiScreen(null);return;}
    if(shot!=null&&--delay==0){photo(shot);shot=null;}
    if(t==0&&(profile==null||!profile.awake||!(mc.player.inventory.getStackInSlot(5).getItem() instanceof hollow.Artifacts.Ring)))return;
    t++;
    if(t==1){
        mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        mc.ingameGUI.getChatGUI().clearChatMessages(false);
        mc.displayGuiScreen(new net.minecraft.client.gui.inventory.GuiInventory(mc.player));
        System.out.println("SLOTS "+mc.player.inventoryContainer.inventorySlots.size()+" "+mc.currentScreen);
    }
    if(t>=10&&t<40&&t%5==0){
        int i=(t-10)/5;
        click(36+i);click(46+i);
    }
    if(t==55)photo("inventory");
    if(t==60){click(51);click(41);}
    if(t==75){click(41);click(51);}
    if(t==86){
        mc.player.closeScreen();mc.inGameHasFocus=true;
        position=PanelSpace.Position.CENTER;
        mc.player.rotationPitch=mc.player.prevRotationPitch=0;mc.player.rotationYaw=mc.player.prevRotationYaw=0;
        page=null;open(Page.STATUS);select(20);
    }
    if(t==128){photo("strength");select(16);select(26);}
    if(t==160){photo("derived");page=null;}
 }
}
