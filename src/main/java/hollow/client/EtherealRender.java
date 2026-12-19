package hollow.client;

import hollow.Ethereal;
import hollow.Parry;
import java.util.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.*;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import hollow.EtherealMesh;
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
        shadowSize=e.hidden()?0:.5f;
        if(e.hidden())return;
        Rig rig=cache.computeIfAbsent(e.id(),Rig::new);
        float time=e.ticksExisted-e.start+partial;
        float[][] pose=rig.mesh.sample(e.action,e.clipTime(partial),e.rotationPitch,e.rotationYawHead-e.renderYawOffset);
        float blend=e.action.equals("parried")?1:4;
        if(time<blend && !e.previous.equals("disappear") && e.previous!=null){
            float[][] before=rig.mesh.sample(e.previous,e.oldTime+time,0,0);
            for(int i=0;i<pose.length;i++)for(int j=0;j<6;j++)pose[i][j]=before[i][j]+(pose[i][j]-before[i][j])*time/blend;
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
        net.minecraft.entity.player.EntityPlayer viewer=Minecraft.getMinecraft().player;
        if(viewer==null||viewer.isSpectator()||viewer.capabilities.disableDamage)return;
        int left=e.dodgeCue(viewer);
        if(left==0||!viewer.canEntityBeSeen(e))return;
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glPushMatrix();
        try{
            glTranslated(x,y+Math.min(1.7,e.height*.78),z);
            glRotatef(-renderManager.playerViewY,0,1,0);
            glRotatef(renderManager.playerViewX,1,0,0);
            glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_DEPTH_TEST);
            glDisable(GL_CULL_FACE);glDisable(GL_ALPHA_TEST);glDepthMask(false);
            glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            boolean now=left<=3;
            boolean gold=e.cue()==Parry.Cue.GOLD,red=e.cue()==Parry.Cue.RED;
            float r=.39f;
            glColor4f(.01f,.06f,.22f,.72f);
            ring(r,.042f);
            for(int i=6;i>=1;i--){
                glColor4f(gold||red?1:.01f,gold?.65f:red?.08f:.37f,gold||red?.05f:1,now?.19f:.08f);
                ring(r,.018f+i*.018f);
            }
            glColor4f(gold||red?1:.08f,gold?.8f:red?.12f:.66f,gold||red?.12f:1,1);
            if(gold)ring(.29f,.014f);
            if(red){
                glBegin(GL_LINES);
                for(int i:new int[]{1,-1}){glVertex2f(-.17f,.17f*i);glVertex2f(.17f,-.17f*i);}
                glEnd();
            }
            ring(r,now?.038f:.012f);
            glColor4f(.75f,.98f,1,now?1:.78f);
            ring(r+Math.max(0,left-3-partial)*.061f,now?.016f:.009f);
        }finally{glPopMatrix();glPopAttrib();}
    }
    private static void ring(float r,float width){
        glBegin(GL_TRIANGLE_STRIP);
        for(int i=0;i<=64;i++){
            double a=i*Math.PI/32,c=Math.cos(a),s=Math.sin(a);
            glVertex2d(c*(r-width),s*(r-width));
            glVertex2d(c*(r+width),s*(r+width));
        }
        glEnd();
    }
}
