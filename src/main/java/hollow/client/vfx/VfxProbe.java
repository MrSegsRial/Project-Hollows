package hollow.client.vfx;

import hollow.HollowConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.*;
import net.minecraft.command.*;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import static org.lwjgl.opengl.GL11.*;

/** Explicitly armed client diagnostic. No packets, entities or game particles. */
public final class VfxProbe extends CommandBase {
    private final VfxProgram program=new VfxProgram("probe");
    private Vec3d center;
    private boolean fixed;
    private AdditivePass.Path last;

    public static void install(){
        VfxProbe probe=new VfxProbe();
        IResourceManager resources=Minecraft.getMinecraft().getResourceManager();
        if(resources instanceof IReloadableResourceManager)
            ((IReloadableResourceManager)resources).registerReloadListener(probe.program);
        ClientCommandHandler.instance.registerCommand(probe);
        MinecraftForge.EVENT_BUS.register(probe);
    }

    public String getName(){return "phvfx";}
    public String getUsage(ICommandSender sender){return "/phvfx <on|fixed|off>";}
    public int getRequiredPermissionLevel(){return 0;}
    public void execute(MinecraftServer server,ICommandSender sender,String[] args)throws CommandException{
        if(args.length!=1)throw new WrongUsageException(getUsage(sender));
        Entity eye=Minecraft.getMinecraft().getRenderViewEntity();
        switch(args[0]){
            case "off":center=null;program.close();break;
            case "fixed":case "on":
                if(eye==null)throw new CommandException("Enter a world first");
                fixed=args[0].equals("fixed");
                center=eye.getPositionEyes(1).add(eye.getLook(1).scale(3));
                break;
            default:throw new WrongUsageException(getUsage(sender));
        }
        last=null;
        sender.sendMessage(new TextComponentString("VFX probe "+args[0]));
    }

    @SubscribeEvent public void unload(WorldEvent.Unload event){
        if(event.getWorld().isRemote){center=null;program.close();}
    }

    @SubscribeEvent public void draw(RenderWorldLastEvent event){
        if(center==null)return;
        Minecraft mc=Minecraft.getMinecraft();
        Entity camera=mc.getRenderViewEntity();
        if(camera==null||mc.world==null)return;
        float t=event.getPartialTicks();
        Vec3d pos=center.subtract(camera.getPositionVector()).add(
            (camera.posX-camera.lastTickPosX)*(1-t),(camera.posY-camera.lastTickPosY)*(1-t),
            (camera.posZ-camera.lastTickPosZ)*(1-t));
        float phase=(mc.world.getTotalWorldTime()%120+t)*(float)(Math.PI/60);
        AdditivePass.Path path=AdditivePass.draw(program,!fixed&&HollowConfig.vfxShaders,active->{
            glTranslated(pos.x,pos.y,pos.z);
            glRotatef(-mc.getRenderManager().playerViewY,0,1,0);
            glRotatef(mc.getRenderManager().playerViewX,1,0,0);
            if(active!=null)active.scalar("phase",phase*3);
            geometry(phase);
        });
        if(path!=last){
            last=path;
            LogManager.getLogger("ProjectHollow/VFX").info("Diagnostic path {}",path);
            if(mc.player!=null)mc.player.sendStatusMessage(new TextComponentString("VFX "+path),true);
        }
    }

    private static void geometry(float phase){
        HollowConfig.Detail quality=HollowConfig.vfxQuality;
        DynamicStrip.draw(Math.min(quality.segments,HollowConfig.vfxSegments),u->{
            double a=u*2*Math.PI,r=.58+.06*Math.sin(5*a+phase*3);
            double x=Math.cos(a),y=Math.sin(a);
            glColor4f(1,.38f,.12f,.94f);
            glVertex3d(r*x,r*y,0);
            glColor4f(.85f,.05f,.2f,0);
            glVertex3d((r+.17)*x,(r+.17)*y,0);
        });
        int n=Math.min(quality.sparks,HollowConfig.vfxParticles);
        glBegin(GL_TRIANGLES);
        try{
            glColor4f(1,.65f,.18f,.86f);
            for(int i=0;i<n;i++){
                double a=phase+i*2*Math.PI/n,x=.84*Math.cos(a),y=.84*Math.sin(a);
                glVertex3d(x-.014,y,0);glVertex3d(x+.014,y,0);glVertex3d(x,y+.046,0);
            }
        }finally{glEnd();}
    }
}
