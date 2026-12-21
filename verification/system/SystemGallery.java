package hollow.client;

import java.io.File;
import net.minecraft.world.*;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import static hollow.client.SystemClient.*;

/** Opt-in integrated test only. Run in an isolated game directory at 1152x810. */
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class SystemGallery {
    static boolean launched;
    static int tick,stage,index;
    static long since;
    static double anchor;
    static net.minecraft.entity.passive.EntityCow target;
    @Cancelable public static class Click extends MouseEvent {
        final int button;
        Click(int b){button=b;}
        public int getButton(){return button;}
        public boolean isButtonstate(){return true;}
    }
    static void aim(double x,double y){
        double a=plane.cx+plane.unit*(x*plane.rx-y*plane.ux)-mc.player.posX;
        double b=plane.cy+plane.unit*(x*plane.ry-y*plane.uy)-mc.player.posY-mc.player.getEyeHeight();
        double c=plane.cz+plane.unit*(x*plane.rz-y*plane.uz)-mc.player.posZ;
        int sign=mc.gameSettings.thirdPersonView==1?-1:1;
        mc.player.rotationYaw=mc.player.prevRotationYaw=(float)Math.toDegrees(Math.atan2(-sign*a,sign*c));
        mc.player.rotationPitch=mc.player.prevRotationPitch=(float)Math.toDegrees(Math.atan2(-sign*b,Math.hypot(a,c)));
    }
    @SubscribeEvent public static void run(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!launched && mc.currentScreen instanceof net.minecraft.client.gui.GuiMainMenu){
            new File("system-captures").mkdirs();
            launched=true;
            mc.gameSettings.pauseOnLostFocus=false;
            mc.gameSettings.hideGUI=false;
            mc.gameSettings.renderDistanceChunks=2;
            mc.gameSettings.enableVsync=false;
            mc.launchIntegratedServer("sy"+System.currentTimeMillis(),"System",new WorldSettings(125,GameType.SURVIVAL,false,false,WorldType.FLAT).enableCommands());
        }
        if(mc.player==null || mc.getIntegratedServer()==null)return;
        if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){
            mc.player.respawnPlayer();mc.displayGuiScreen(null);return;
        }
        if(mc.currentScreen!=null)return;
        mc.inGameHasFocus=true;
        if(++tick==10)mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        if(tick==30)mc.getIntegratedServer().addScheduledTask(()->mc.getIntegratedServer().getPlayerList().getPlayers().get(0).onKillCommand());
    }
    static void save(String label)throws Exception{
        javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",
            new File("system-captures/"+index+"-"+label+".png"));
    }
    @SubscribeEvent public static void capture(TickEvent.RenderTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || tick<70 || profile==null || !profile.awake || mc.currentScreen!=null || now()-since<550)return;
        since=now();
        if(index==9){
            combat();
            return;
        }
        if(stage==0){
            mc.ingameGUI.getChatGUI().clearChatMessages(false);
            mc.gameSettings.thirdPersonView=index/3;
            mc.gameSettings.guiScale=1+index%3;
            mc.player.rotationPitch=mc.player.prevRotationPitch=0;
            mc.player.rotationYaw=mc.player.prevRotationYaw=0;
            quality=index%3;
            position=PanelSpace.Position.values()[index%3];
            page=null;open(Page.HOME);
        }else if(stage==1){
            save("open");anchor=plane.cx;
            aim(-141,-67);
        }else if(stage==2){
            save("aim");
            int hit=hover;
            boolean blocked=MinecraftForge.EVENT_BUS.post(new Click(0));
            System.out.println("PICK "+index+" "+hit+" "+page+" cancelled="+blocked+" xy="+plane.x+","+plane.y+" scale="+new net.minecraft.client.gui.ScaledResolution(mc).getScaleFactor());
        }else if(stage==3){
            save("status");
            System.out.println("BACK "+index+" "+MinecraftForge.EVENT_BUS.post(new Click(1))+" "+page+" fixed="+(anchor==plane.cx));
            index++;
        }
        stage=(stage+1)%4;
    }

    // Emulate the vanilla attack binding only if Forge passed the button down.
    static void combat()throws Exception{
        switch(stage++){
            case 0:
                mc.gameSettings.thirdPersonView=0;
                mc.player.rotationPitch=mc.player.prevRotationPitch=0;
                mc.player.rotationYaw=mc.player.prevRotationYaw=0;
                position=PanelSpace.Position.CENTER;
                page=null;open(Page.HOME);break;
            case 1:
                aim(-141,-67);
                net.minecraft.util.math.Vec3d eye=mc.player.getPositionEyes(1);
                net.minecraft.util.math.Vec3d point=eye.add(mc.player.getLookVec().scale(3.08));
                mc.getIntegratedServer().addScheduledTask(()->{
                    net.minecraft.world.WorldServer w=mc.getIntegratedServer().getWorld(0);
                    target=new net.minecraft.entity.passive.EntityCow(w);
                    target.setNoAI(true);target.setNoGravity(true);
                    target.setPosition(point.x,point.y-.7,point.z);
                    w.spawnEntity(target);
                });
                break;
            case 2:
                save("target");
                boolean cancel=MinecraftForge.EVENT_BUS.post(new Click(0));
                if(!cancel)net.minecraft.client.settings.KeyBinding.onTick(mc.gameSettings.keyBindAttack.getKeyCode());
                System.out.println("ATTACK "+page+" cancelled="+cancel+" target="+mc.objectMouseOver.entityHit);
                break;
            case 3:
                mc.getIntegratedServer().addScheduledTask(()->System.out.println("DAMAGE "+target.getHealth()+"/"+target.getMaxHealth()));
                aim(242,-90);
                break;
            case 4:
                aim(0,0);
                anchor=plane.cz;
                mc.getIntegratedServer().addScheduledTask(()->{
                    net.minecraft.entity.player.EntityPlayerMP p=mc.getIntegratedServer().getPlayerList().getPlayers().get(0);
                    p.connection.setPlayerLocation(p.posX,p.posY,p.posZ+1,0,0);
                });
                break;
            case 5:
                System.out.println("WALK fixed="+(anchor==plane.cz)+" distance="+plane.distance);
                mc.shutdown();
        }
    }
}
