package hollow.client;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import static hollow.client.SystemClient.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class NetworkTest {
 static boolean started;static int ticks;
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
 if(e.phase!=TickEvent.Phase.END)return;
 if(!started && mc.currentScreen instanceof net.minecraft.client.gui.GuiMainMenu){
   started=true;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.renderDistanceChunks=2;
   mc.displayGuiScreen(new net.minecraft.client.multiplayer.GuiConnecting(mc.currentScreen,mc,"127.0.0.1",25573));
 }
 if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){
     mc.player.respawnPlayer();mc.displayGuiScreen(null);return;
 }
 if(mc.player!=null){
    mc.inGameHasFocus=true;
    mc.gameSettings.hideGUI=false;
    if(ticks++==1)mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
    if(ticks%10==0 && profile!=null)System.out.println("PROFILE "+profile.level+" "+profile.xp+" "+profile.points+" "+page);
    if(page==Page.NOTICE && ticks>60)close();
 }
 }
 static long first,last;
 static boolean demo;
 static int system;
 static String previous="";
 static int seen;
 @SubscribeEvent public static void render(TickEvent.RenderTickEvent e)throws Exception{
    if(e.phase!=TickEvent.Phase.END||mc.world==null||mc.player==null)return;
    int count=0;
    hollow.Annaza actor=null;
    for(net.minecraft.entity.Entity m:mc.world.loadedEntityList)if(m instanceof hollow.Annaza){count++;if(actor==null)actor=(hollow.Annaza)m;}
    if(actor==null)return;
    long clock=now();
    if(first==0){first=clock;mc.ingameGUI.getChatGUI().clearChatMessages(false);}
    String name=actor.currentAction();
    if(!name.equals(previous)){
        System.out.println("OBSERVE "+(clock-first)+" "+name+" "+actor.localTick()+" "+actor.second()+" "+count);
        previous=name;
    }
    if(name.equals("hellfire_dominion") && actor.second() && !demo){
        demo=true;system=ticks;open(Page.HOME);
    }
    if(demo&&ticks-system>12&&ticks-system<25&&page==Page.HOME)select(0);
    if(demo&&ticks-system>25&&ticks-system<36&&page!=null)close();
    if(count==2 || clock-first>20500){
        if(name.equals("hellfire_dominion")){
            if(seen++==0)System.out.println("START "+clock+" "+count);
            System.out.println("MEASURE "+clock+" "+count+" "+actor.localTick());
        }
        return;
    }
    if(!new java.io.File("record").exists() || clock-last<65)return;
    last=clock;
    javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",
        new java.io.File("/tmp/filmca/"+(clock-first)+"-"+name+"-"+actor.localTick()+".png"));
 }
}
