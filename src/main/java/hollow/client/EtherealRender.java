package hollow.client;

import hollow.Ethereal;
import java.util.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.*;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import projecthollow.client.ethereal.EtherealMesh;
import static org.lwjgl.opengl.GL11.*;

final class EtherealRender extends Render<Ethereal> {
    static final Map<String,Rig> cache=new HashMap<>();
    static void install(){
        RenderingRegistry.registerEntityRenderingHandler(Ethereal.class,EtherealRender::new);
        ((IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener(r->cache.clear());
    }
    EtherealRender(RenderManager manager){super(manager);shadowSize=.5f;}
    static final class Rig {
        final String root;
        final EtherealMesh mesh;
        ResourceLocation file(String path){return new ResourceLocation("projecthollow",root+path);}
        IResource open(String name)throws IOException{return Minecraft.getMinecraft().getResourceManager().getResource(file(name));}
        Rig(String name){
            root="ethereal_assets/"+name.replace('_','/')+"/";
            try(IResource model=open("models/rig.json"); IResource clips=open("animations/motion.json")){
                mesh=new EtherealMesh(new InputStreamReader(model.getInputStream(),"UTF-8"),new InputStreamReader(clips.getInputStream(),"UTF-8"));
            }catch(IOException e){throw new IllegalStateException(name,e);}
        }
        void bind(String name){
            glBindTexture(GL_TEXTURE_2D,Minecraft.getMinecraft().getTextureManager().getTexture(file("textures/"+name+".png")).getGlTextureId());
        }
    }
    protected ResourceLocation getEntityTexture(Ethereal e){return cache.computeIfAbsent(e.id(),Rig::new).file("textures/skin.png");}
    public void doRender(Ethereal e,double x,double y,double z,float yaw,float partial){
        Rig rig=cache.computeIfAbsent(e.id(),Rig::new);
        float time=e.ticksExisted-e.start+partial;
        float[][] pose=rig.mesh.sample(e.action,time,e.rotationPitch,e.rotationYawHead-e.renderYawOffset);
        if(time<4 && e.previous!=null){
            float[][] before=rig.mesh.sample(e.previous,e.oldTime+time,0,0);
            for(int i=0;i<pose.length;i++)for(int j=0;j<6;j++)pose[i][j]=before[i][j]+(pose[i][j]-before[i][j])*time/4;
        }
        for(String name:new String[]{"skin","light","core_emissive"}){
            ResourceLocation loc=rig.file("textures/"+name+".png");
            if(renderManager.renderEngine.getTexture(loc)==null)bindTexture(loc);
        }
        float u=OpenGlHelper.lastBrightnessX,v=OpenGlHelper.lastBrightnessY;
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glPushMatrix();
        try{
            glTranslated(x,y,z);
            glRotatef(180-yaw,0,1,0);
            glDisable(GL_CULL_FACE);
            glColor4f(1,1,1,1);
            rig.bind("skin");
            rig.mesh.draw(pose);
            glDisable(GL_LIGHTING);
            glDepthMask(false);
            glDepthFunc(GL_LEQUAL);
            glDisable(GL_ALPHA_TEST);
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA,GL_ONE);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,240,240);
            rig.bind("light");
            rig.mesh.drawBodyLight(pose);
            rig.bind("core_emissive");
            glColor4f(1,1,1,EtherealMesh.pulse(e.ticksExisted+partial));
            rig.mesh.drawCoreLight(pose);
        }finally{
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,u,v);
            glPopMatrix();
            glPopAttrib();
        }
    }
}
