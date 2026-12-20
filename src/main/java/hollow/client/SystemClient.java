package hollow.client;

import hollow.PlayerSystem;
import hollow.SystemProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;
import java.io.File;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class SystemClient {
    enum Page { NOTICE, HOME, STATUS, SKILLS, QUESTS, TITLES, INVENTORY, SETTINGS }
    static final Page[] pages=Page.values();
    static final KeyBinding key=new KeyBinding("key.projecthollow.system",Keyboard.KEY_K,"Project Hollow");
    static final PanelSpace plane=new PanelSpace();
    static final Minecraft mc=Minecraft.getMinecraft();
    static SystemProfile profile;
    static Page page;
    static int quality,hover=-1,selected=-1;
    static long start,closing,lastSound,flash;
    static float anchorYaw,anchorPitch;
    private static boolean pending,held;
    private static Configuration config;
    private static int delay;

    static void init(){
        ClientRegistry.registerKeyBinding(key);
        config=new Configuration(new File(mc.gameDir,"config/hollow-system-client.cfg"));
        config.load();
        quality=config.getInt("quality","display",1,0,2,"0 Low, 1 High, 2 Ultra");
        if(config.hasChanged())config.save();
        Hologram.init();
    }

    static void receive(SystemProfile p,boolean welcome){
        mc.addScheduledTask(()->{
            if(profile!=null && p.revision<profile.revision)return;
            if(welcome && p.awake && (profile==null || !profile.awake)){
                pending=true;
                delay=6;
            }
            profile=p;
            Hologram.refresh(p);
        });
    }

    static long now(){return System.nanoTime()/1000000L;}

    static void open(Page next){
        page=next;
        start=now();
        closing=0;
        hover=selected=-1;
        anchorYaw=mc.player.rotationYaw;
        anchorPitch=MathHelper.clamp(mc.player.rotationPitch,-70,70);
        if(lastSound==0 || start-lastSound>=450){
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(PlayerSystem.OPEN,1));
            lastSound=start;
        }
        mc.playerController.resetBlockRemoving();
        if(mc.player.isHandActive())mc.playerController.onStoppedUsingItem(mc.player);
        suppress();
    }

    static void close(){if(closing==0)closing=now();}
    private static void suppress(){
        for(int i=0;i<2;i++){
            KeyBinding k=i==0?mc.gameSettings.keyBindAttack:mc.gameSettings.keyBindUseItem;
            KeyBinding.setKeyBindState(k.getKeyCode(),false);
            while(k.isPressed()){}
        }
    }

    @SubscribeEvent public static void keys(net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent e){
        if(page!=null && mc.currentScreen==null)suppress();
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void mouse(MouseEvent e){
        if(page==null || mc.currentScreen!=null || (e.getButton()!=0 && e.getButton()!=1))return;
        e.setCanceled(true);
        suppress();
        if(!e.isButtonstate() || closing!=0 || !mc.inGameHasFocus)return;
        if(e.getButton()==1){
            if(page==Page.HOME || page==Page.NOTICE)close();
            else open(Page.HOME);
        }else if(now()-start>400 && hover>=0)select(hover);
    }

    static void select(int index){
        selected=index;
        flash=now();
        if(page==Page.NOTICE)open(Page.HOME);
        else if(page==Page.HOME)open(pages[index+2]);
        else if(page==Page.SETTINGS){
            quality=index;
            config.get("display","quality",1).set(index);
            config.save();
        }else if(page==Page.STATUS && profile.points>0)
            PlayerSystem.Allocate.request(index,profile.revision);
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase==TickEvent.Phase.START){
            if(page!=null && mc.currentScreen==null)suppress();
            return;
        }
        boolean press=key.isPressed()&&!held;
        while(key.isPressed()){}
        held=key.isKeyDown();
        if(mc.world==null){
            profile=null;
            pending=false;
            page=null;
            return;
        }
        if(mc.player==null || !mc.player.isEntityAlive() || mc.currentScreen!=null){
            page=null;
            return;
        }
        if(page!=null && closing!=0 && now()-closing>270)page=null;
        if(profile==null || !profile.awake || !mc.inGameHasFocus)return;
        if(pending){
            if(--delay<=0){pending=false;open(Page.NOTICE);}
        }else if(press){
            if(page==null)open(Page.HOME);
            else close();
        }
    }

    @SubscribeEvent public static void overlay(RenderGameOverlayEvent.Post e){
        if(page==null || e.getType()!=RenderGameOverlayEvent.ElementType.ALL || mc.player==null)return;
        double yaw=MathHelper.wrapDegrees(mc.player.rotationYaw-anchorYaw);
        double pitch=mc.player.rotationPitch-anchorPitch;
        long time=now();
        plane.aim(yaw,pitch,mc.gameSettings.fovSetting,(double)mc.displayWidth/mc.displayHeight,2*Math.sin(time*.0016));
        if(Math.abs(yaw)>85 || Math.abs(pitch)>85 || Math.abs(plane.x)>510 || (Math.abs(plane.y)>385 && Math.abs(mc.player.rotationPitch)<70)){
            anchorYaw=mc.player.rotationYaw;
            anchorPitch=MathHelper.clamp(mc.player.rotationPitch,-70,70);
            hover=-1;
            return;
        }
        Hologram.draw(time);
    }
}
