package hollow;
import hollow.client.vfx.*;
import static org.lwjgl.opengl.GL11.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.world.*;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import java.util.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class Gallery{
 static int tick;
 static boolean launched;
 static volatile Sanctuary site;
 static volatile Annaza judge;
 static volatile String capture="";
 @SubscribeEvent public static void test(TickEvent.ClientTickEvent ev){
    if(ev.phase!=TickEvent.Phase.END)return;
    Minecraft mc=Minecraft.getMinecraft();
    if(!launched&&mc.currentScreen instanceof GuiMainMenu){
      launched=true;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.hideGUI=true;mc.gameSettings.clouds=0;
      mc.launchIntegratedServer("J"+System.currentTimeMillis(),"judge",new WorldSettings(125,GameType.CREATIVE,false,false,WorldType.FLAT).enableCommands());
    }
    if(mc.player==null||mc.getIntegratedServer()==null)return;
    tick++;
    if(tick==45||tick==125||tick==185||tick==230){
        String action=tick==125?"fixed":tick==230?"off":"on";
        net.minecraftforge.client.ClientCommandHandler.instance.executeCommand(mc.player,"/phvfx "+action);
    }
    if(tick==90||tick==155)capture="probe"+tick;
    if(tick==170)mc.refreshResources();
    if(tick==250)mc.shutdown();
 }
 static int[] state(){
    return new int[]{org.lwjgl.opengl.GL11.glGetInteger(35725),org.lwjgl.opengl.GL11.glGetInteger(34016),
      org.lwjgl.opengl.GL11.glGetInteger(2976),org.lwjgl.opengl.GL11.glGetInteger(3042),
      org.lwjgl.opengl.GL11.glGetInteger(2930),org.lwjgl.opengl.GL11.glGetInteger(3553),
      org.lwjgl.opengl.GL11.glGetInteger(2884),org.lwjgl.opengl.GL11.glGetInteger(2896),org.lwjgl.opengl.GL11.glGetInteger(2900)};
 }
 static boolean done;
 static String snapshot(){
    StringBuilder s=new StringBuilder(Arrays.toString(state()));
    for(int key:new int[]{GL_BLEND_SRC,GL_BLEND_DST,GL_ALPHA_TEST,GL_ATTRIB_STACK_DEPTH,GL_MODELVIEW_STACK_DEPTH})
        s.append(" ").append(glGetInteger(key));
    for(int key:new int[]{GL_MODELVIEW_MATRIX,GL_CURRENT_COLOR}){
        java.nio.FloatBuffer b=org.lwjgl.BufferUtils.createFloatBuffer(16);
        glGetFloat(key,b);
        for(int i=0;i<(key==GL_CURRENT_COLOR?4:16);i++)s.append(" ").append(b.get(i));
    }
    return s.toString();
 }
 static void check(boolean ok,String name){
    System.out.println("VFXTEST "+name+" "+ok);
 }
 @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
 public static void verify(net.minecraftforge.client.event.RenderWorldLastEvent ev){
    if(done||tick<80)return;
    done=true;
    Annaza entity=new Annaza(Minecraft.getMinecraft().world);
    float[][] pose=JudgeRig.base.sample(entity.pose(),entity.poseAge(),0,0);
    JudgeRig.Fx fx=new JudgeRig.Fx();
    int[] calls={0};
    String before=snapshot();
    try(VfxProgram p=new VfxProgram("probe");VfxProgram bad=new VfxProgram("mismatch")){
        check(AdditivePass.draw(bad,true,active->check(active==null,"link failure null program"))==AdditivePass.Path.FIXED,"link fallback");
        JudgeVfx.install(null,(frame,active)->{
            calls[0]++;
            check(frame.crossed(frame.tick),"marker on first visible pass");
            frame.replace(fx);
        });
        AdditivePass.Path path=AdditivePass.draw(p,true,active->{
            check(JudgeVfx.render(entity,JudgeRig.base,pose,0).isEmpty()&&calls[0]==0,"foreign program skipped");
        });
        check(path==AdditivePass.Path.SHADER,"outer shader");
        check(JudgeVfx.render(entity,JudgeRig.base,pose,0).contains(fx)&&calls[0]==1,"one successful claim");
        JudgeVfx.install(p,(frame,active)->{
            calls[0]++;
            frame.replace(fx);
            glTranslated(5,4,3);
            glColor4f(.4f,.3f,.2f,.1f);
            DynamicStrip.draw(3,u->{throw new IllegalStateException("intentional strip failure");});
        });
        check(JudgeVfx.render(entity,JudgeRig.base,pose,0).isEmpty(),"discard failed claim");
        check(JudgeVfx.render(entity,JudgeRig.base,pose,0).isEmpty()&&calls[0]==2,"faulty layer disabled");
        check(before.equals(snapshot()),"GL state after exception");
        check(AdditivePass.draw(p,true,active->{})==AdditivePass.Path.SHADER,"subsequent shader");
    }finally{JudgeVfx.install(null,null);}
 }
 @SubscribeEvent public static void shoot(TickEvent.RenderTickEvent e){
    if(e.phase!=TickEvent.Phase.END||capture.isEmpty())return;
    Minecraft mc=Minecraft.getMinecraft();
    try{javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new java.io.File("/workspace/work/"+capture+".png"));}catch(Exception ex){ex.printStackTrace();}
    capture="";
 }
}
