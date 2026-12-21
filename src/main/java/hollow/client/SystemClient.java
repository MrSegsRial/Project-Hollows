package hollow.client;

import hollow.PlayerSystem;
import hollow.SystemProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.BufferUtils;
import org.lwjgl.util.vector.Matrix4f;
import java.nio.FloatBuffer;
import static org.lwjgl.opengl.GL11.*;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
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
    enum Page { NOTICE, HOME, STATUS, SKILLS, QUESTS, TITLES, INVENTORY, SETTINGS, SHOP }
    static final Page[] pages=Page.values();
    static final KeyBinding key=new KeyBinding("key.projecthollow.system",Keyboard.KEY_K,"Project: Ascension");
    static final PanelSpace plane=new PanelSpace();
    static final Minecraft mc=Minecraft.getMinecraft();
    static SystemProfile profile;
    static Page page;
    static int quality,hover=-1,selected=-1;
    static long start,closing,lastSound,flash;
    static PanelSpace.Position position;
    private static final PanelSpace.Position[] positions=PanelSpace.Position.values();
    private static final Matrix4f view=new Matrix4f(),projection=new Matrix4f();
    static final FloatBuffer matrix=BufferUtils.createFloatBuffer(16);
    private static int dimension;
    private static boolean pending,held;
    private static Configuration config;
    private static int delay;

    static void init(){
        ClientRegistry.registerKeyBinding(key);
        config=new Configuration(new File(mc.gameDir,"config/hollow-system-client.cfg"));
        config.load();
        boolean legacy=config.hasKey("display","left") && config.get("display","left",false).getBoolean();
        String value=config.getString("position","display",legacy?"LEFT":"RIGHT","Opening position",
            new String[]{"LEFT","CENTER","RIGHT"});
        position=PanelSpace.Position.RIGHT;
        for(PanelSpace.Position candidate:positions)if(candidate.name().equalsIgnoreCase(value))position=candidate;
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
            if(profile==null||profile.revision!=p.revision)Hologram.stats.cancel();
            if(page==Page.SHOP&&p.view.hasKey("shop"))Hologram.receiveShop(p.view.getCompoundTag("shop"));
            profile=p;
        });
    }

    static long now(){return System.nanoTime()/1000000L;}

    static void open(Page next){
        if(page==null){
            plane.anchored=false;
            dimension=mc.player.dimension;
        }
        Hologram.stats.cancel();
        page=next;
        if(next==Page.SHOP)Hologram.shopAction(0);
        start=now();
        closing=0;
        hover=selected=-1;
        if(lastSound==0 || start-lastSound>=450){
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(PlayerSystem.OPEN,1));
            lastSound=start;
        }
    }

    static void close(){if(closing==0)closing=now();}

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public static void mouse(MouseEvent e){
        if(page==null || mc.currentScreen!=null || (e.getButton()!=0 && e.getButton()!=1))return;
        // Let vanilla see both attack edges, including clicks that select a button.
        if((page==Page.SHOP||e.getButton()==1) && e.isButtonstate())e.setCanceled(true);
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
        else if(page==Page.HOME&&pages[index+2]==Page.INVENTORY){
            page=null;
            mc.displayGuiScreen(new net.minecraft.client.gui.inventory.GuiInventory(mc.player));
        }else if(page==Page.HOME)open(pages[index+2]);
        else if(page==Page.SHOP)Hologram.shopAction(index);
        else if(page==Page.SETTINGS){
            if(index==3){
                position=positions[(position.ordinal()+1)%positions.length];
                config.get("display","position","RIGHT").set(position.name());
            }else{
                quality=index;
                config.get("display","quality",1).set(index);
            }
            config.save();
        }else if(page==Page.STATUS){
            StatPanel panel=Hologram.stats;
            if(index==13&&panel.sum()>0)PlayerSystem.Allocate.request(panel.pending,profile.revision);
            else panel.select(index,profile);
        }
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        if(e.phase!=TickEvent.Phase.END)return;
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
        if(page!=null && dimension!=mc.player.dimension)page=null;
        if(page!=null && closing!=0 && now()-closing>270)page=null;
        if(profile==null || !profile.awake || !mc.inGameHasFocus)return;
        if(pending){
            if(--delay<=0){pending=false;open(Page.NOTICE);}
        }else if(press){
            if(page==null)open(Page.HOME);
            else close();
        }
    }

    private static void read(int key,Matrix4f out){
        matrix.clear();
        glGetFloat(key,matrix);
        out.load(matrix);
    }

    @SubscribeEvent public static void world(RenderWorldLastEvent e){
        if(page==null)return;
        hover=-1;
        Entity camera=mc.getRenderViewEntity();
        if(camera==null || mc.player==null || mc.currentScreen!=null || mc.player.dimension!=dimension)return;
        double t=e.getPartialTicks();
        double bx=camera.lastTickPosX+(camera.posX-camera.lastTickPosX)*t;
        double by=camera.lastTickPosY+(camera.posY-camera.lastTickPosY)*t;
        double bz=camera.lastTickPosZ+(camera.posZ-camera.lastTickPosZ)*t;
        read(GL_MODELVIEW_MATRIX,view);
        read(GL_PROJECTION_MATRIX,projection);
        if(view.invert()==null || projection.m00==0 || projection.m11==0)return;
        plane.camera(view,projection,bx,by,bz);
        if(!plane.anchored)plane.place(view,projection,position,mc.gameSettings.thirdPersonView==0);
        long time=now();
        if(plane.intersect(2*Math.sin(time*.0016))){
            double d=plane.distance-.001;
            if(mc.world.rayTraceBlocks(new Vec3d(plane.ox,plane.oy,plane.oz),
                    new Vec3d(plane.ox+d*plane.dx,plane.oy+d*plane.dy,plane.oz+d*plane.dz),
                    false,true,false)!=null)plane.x=plane.y=Double.NaN;
        }
        // A turned-away panel cannot contribute any pixels. Avoid drawing the
        // scanlines and glyphs when the whole bounding sphere is behind the eye.
        double forward=(plane.cx-plane.ox)*plane.dx+(plane.cy-plane.oy)*plane.dy+(plane.cz-plane.oz)*plane.dz;
        if(forward > -400*plane.unit)Hologram.draw(time,bx,by,bz);
    }
}
