package hollow.client;
import hollow.PlayerSystem;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.*;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import java.io.File;
import static hollow.client.SystemClient.*;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class ProgressionGallery {
    static boolean launched;
    static int tick,frame;
    @SubscribeEvent public static void sound(net.minecraftforge.client.event.sound.PlaySoundEvent e){
        if(e.getName().equals("system.open"))System.out.println("PHSOUND "+tick+" "+(now()-began));
    }
    static long began,last;
    @Cancelable public static class Click extends MouseEvent {
        int button;
        Click(int b){button=b;}
        public int getButton(){return button;}
        public boolean isButtonstate(){return true;}
    }
    static void click(int b){
        System.out.println("PHCLICK "+tick+" "+page+" "+hover+" "+plane.x+" "+plane.y+" "+MinecraftForge.EVENT_BUS.post(new Click(b)));
    }
    static void aim(double x,double y){
        double a=plane.cx+plane.unit*(x*plane.rx-y*plane.ux)-mc.player.posX;
        double b=plane.cy+plane.unit*(x*plane.ry-y*plane.uy)-mc.player.posY-mc.player.getEyeHeight();
        double c=plane.cz+plane.unit*(x*plane.rz-y*plane.uz)-mc.player.posZ;
        int sign=mc.gameSettings.thirdPersonView==1?-1:1;
        mc.player.rotationYaw=mc.player.prevRotationYaw=(float)Math.toDegrees(Math.atan2(-sign*a,sign*c));
        mc.player.rotationPitch=mc.player.prevRotationPitch=(float)Math.toDegrees(Math.atan2(-sign*b,Math.hypot(a,c)));
    }
    static EntityPlayerMP player(){return mc.getIntegratedServer().getPlayerList().getPlayers().get(0);}
    @SubscribeEvent public static void run(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
        if(!launched && mc.currentScreen instanceof net.minecraft.client.gui.GuiMainMenu){
            new File("system-captures").mkdirs();
            launched=true;
            mc.gameSettings.pauseOnLostFocus=false;
            mc.gameSettings.hideGUI=false;
            mc.gameSettings.renderDistanceChunks=4;
            mc.gameSettings.enableVsync=false;
            mc.launchIntegratedServer("sy"+System.currentTimeMillis(),"System",new WorldSettings(125,GameType.SURVIVAL,false,false,WorldType.FLAT).enableCommands());
        }
        if(mc.player==null || mc.getIntegratedServer()==null)return;
        if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){
            mc.player.respawnPlayer();
            mc.displayGuiScreen(null);
            return;
        }
        if(mc.currentScreen!=null)return;
        if(!mc.inGameHasFocus)mc.inGameHasFocus=true;
        tick++;
        if(tick==10)mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        if(tick==25){position=PanelSpace.Position.CENTER;began=now();}
        if(tick==40 || tick==361)mc.getIntegratedServer().addScheduledTask(()->player().onKillCommand());
        if(tick==42 && page==null){if(frame++%20==0)System.out.println("PHWAIT "+(profile==null?"null":profile.awake)+" "+mc.inGameHasFocus+" "+mc.player.isEntityAlive()); if(frame>200)mc.shutdown();tick--;return;}
        if(tick==42){mc.ingameGUI.getChatGUI().clearChatMessages(false);System.out.println("PHNOTICE "+page);}
        if(tick==70)mc.getIntegratedServer().addScheduledTask(()->{ PlayerSystem.grantXP(player(),170);
            EntityPlayerMP p=player();
            p.world.spawnEntity(new net.minecraft.entity.item.EntityXPOrb(p.world,p.posX,p.posY,p.posZ,170));
        });
        if(tick>=88 && tick<102)aim(0,104*(tick-88)/13.);
        if(tick==102 || tick==165 || tick==221)click(0);
        if(tick>=143 && tick<163)aim(-141*(tick-143)/19.,-67*(tick-143)/19.);
        if(tick>=193 && tick<216)aim(242*(tick-193)/22.,-90*(tick-193)/22.);
        if(tick==250 || tick==290)click(1);
        if(tick==304){
            quality=0;
            position=PanelSpace.Position.RIGHT;
            page=null;
        }
        if(tick==305 || tick==345)net.minecraft.client.settings.KeyBinding.onTick(key.getKeyCode());
        if(tick==355)System.out.println("PHAFTER "+page+" "+profile.level+" "+profile.points+" "+profile.stats[0]);
        if(tick==412){
            System.out.println("PHREPEAT "+page+" "+profile.level+" "+profile.points+" "+profile.stats[0]);
            mc.getIntegratedServer().addScheduledTask(()->player().changeDimension(-1,(world,entity,yaw)->entity.setPosition(0,130,0)));
        }
        if(tick==445){
            System.out.println("PHDIM "+mc.player.dimension+" "+profile.level+" "+profile.points+" "+profile.stats[0]);
            mc.getIntegratedServer().addScheduledTask(()->player().changeDimension(0,(world,entity,yaw)->entity.setPosition(0,5,0)));
        }
        if(tick==490){
            System.out.println("PHRETURN "+mc.player.dimension+" "+profile.level+" "+profile.points+" "+profile.stats[0]);
            mc.shutdown();
        }
    }
    @SubscribeEvent public static void capture(TickEvent.RenderTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || began==0 || tick>354 || now()-last<65)return;
        last=now();
        javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",
            new File("system-captures/"+(last-began)+"-"+tick+".png"));
        frame++;
    }
}
