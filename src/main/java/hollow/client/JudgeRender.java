package hollow.client;

import hollow.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import static hollow.JudgeRig.*;
import static org.lwjgl.opengl.GL11.*;

final class JudgeRender extends Render<Annaza> {
    static void install(){hollow.client.vfx.Flow.install();RenderingRegistry.registerEntityRenderingHandler(Annaza.class,JudgeRender::new);}
    JudgeRender(RenderManager manager){super(manager);}
    private final float[][][] guards=new float[2][][];
    private final EtherealMesh[] meshes=new EtherealMesh[2];
    private EtherealMesh mesh(int i){
        if(meshes[i]==null)try(Reader a=read("models/"+(i==0?"rig":"phase_two")+".json");Reader b=read("animations/motion.json")){
            meshes[i]=new EtherealMesh(a,b);
        }catch(IOException ex){throw new IllegalStateException(ex);}
        return meshes[i];
    }
    private ResourceLocation texture(String s){return new ResourceLocation("projecthollow",ROOT+s+".png");}
    protected ResourceLocation getEntityTexture(Annaza e){return texture("textures/skin");}
    void use(String path){
        ResourceLocation r=texture(path);
        if(renderManager.renderEngine.getTexture(r)==null)bindTexture(r);
        glBindTexture(GL_TEXTURE_2D,renderManager.renderEngine.getTexture(r).getGlTextureId());
    }
    public void doRender(Annaza e,double x,double y,double z,float yaw,float partial){
        shadowSize=e.hidden()?0:.57f;
        if(e.hidden()||e.clip()==null)return;
        boolean phase=e.second();
        EtherealMesh mesh=mesh(phase?1:0);
        float t=e.poseAge()+(e.updateBlocked?0:partial);
        float[][] pose=mesh.sample(e.pose(),t,0,0);
        // Blend the last two settling ticks only. Never shorten an incoming warning.
        Clip clip=e.clip();
        if(clip.strikes.length>0 && t>clip.duration-2 && e.pose().equals(e.currentAction())
                && t>=clip.strikes[clip.strikes.length-1].recovery){
            int index=phase?1:0;
            if(guards[index]==null)guards[index]=mesh.sample(phase?"phase_two_idle":"combat_idle",0,0,0);
            float mix=Math.min(1,(t-clip.duration+2)*.5f);
            for(int i=0;i<pose.length;i++)for(int j=0;j<6;j++){
                float delta=guards[index][i][j]-pose[i][j];
                if(j<3)delta=net.minecraft.util.math.MathHelper.wrapDegrees(delta);
                pose[i][j]+=mix*delta;
            }
        }
        float u=OpenGlHelper.lastBrightnessX,v=OpenGlHelper.lastBrightnessY;
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try{
            glTranslated(x,y,z);glRotatef(180-yaw,0,1,0);
            glDisable(GL_CULL_FACE);glColor4f(1,1,1,1);
            use("textures/skin");mesh.draw(pose);
            glDisable(GL_LIGHTING);glDepthMask(false);glDepthFunc(GL_LEQUAL);
            glDisable(GL_ALPHA_TEST);glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,240,240);
            use(phase?"textures/phase_two_light":"textures/light");mesh.drawBodyLight(pose);
            use(phase?"textures/phase_two_core":"textures/core_emissive");
            glColor4f(1,1,1,phase?1:EtherealMesh.pulse(e.ticksExisted+partial));
            mesh.drawCoreLight(pose);
            java.util.Set<Fx> replaced=hollow.client.vfx.JudgeVfx.render(e,mesh,pose,t,yaw,partial);
            for(Fx fx:clips.get(e.pose()).effects)if(!replaced.contains(fx)&&e.poseAge()>=fx.start&&e.poseAge()<=fx.end)
                effect(e,fx,t,yaw);
        }finally{
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,u,v);
            glPopMatrix();glPopAttrib();
        }
        Hit hit=e.clip().next(e.localTick());
        if(hit==null||!Minecraft.getMinecraft().player.canEntityBeSeen(e))return;
        int left=hit.impact-e.localTick();
        boolean gold="gold".equals(hit.indicator),red=hit.fatal;

        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glPushMatrix();
        try{
            glTranslated(x,y+Math.min(1.7,e.height*.78),z);
            glRotatef(-renderManager.playerViewY,0,1,0);
            glRotatef(renderManager.playerViewX,1,0,0);
            glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_DEPTH_TEST);
            glDisable(GL_CULL_FACE);glDisable(GL_ALPHA_TEST);glDepthMask(false);
            glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            boolean now=e.localTick()>=hit.bright;
            
            float r=.39f;
            glColor4f(.01f,.06f,.22f,.72f);
            ring(r,.042f);
            for(int i=6;i>=1;i--){
                glColor4f(gold||red?1:.01f,gold?.65f:red?.08f:.37f,gold||red?.05f:1,now?.19f:.08f);
                ring(r,.018f+i*.018f);
            }
            glColor4f(gold||red?1:.08f,gold?.8f:red?.12f:.66f,gold||red?.12f:1,1);
            if(gold)ring(.29f,.014f);
            for(Cast shot:clip.projectiles)if(shot.release==hit.impact && "crescent".equals(shot.shape)){
                glColor4f(.08f,.6f,1,1);
                ring(.49f,.023f);
            }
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
    void effect(Annaza e,Fx fx,float tick,float yaw){
        use("effects/"+fx.sprite);
        double[][][][] track=tracks.get(e.pose());
        int sample=track==null?0:Math.min(track.length-1,(int)(tick*2));
        if(fx.sprite.equals("trail")&&track!=null){
            int side="swordL".equals(fx.anchor)?0:1;
            glBegin(GL_TRIANGLE_STRIP);
            for(int i=Math.max(0,sample-6);i<=sample;i++){
                float f=1-(sample-i)/6f;
                glColor4f(1,.48f,.5f,f);
                for(int k=0;k<=2;k+=2){
                    double[] p=track[i][side][k];
                    glTexCoord2f(f,k/2);glVertex3d(p[0],p[1],p[2]);
                }
            }
            glEnd();return;
        }
        glPushMatrix();
        float life=(tick-fx.start)/(fx.end+1-fx.start);
        boolean flat="sweep".equals(fx.sprite)||"wind".equals(fx.sprite);
        float r=flat?3+life:fx.width>0?fx.width/2:1;
        Vec3d center=new Vec3d(0,flat?.32:1.9,0);
        if("cross".equals(fx.sprite)&&track!=null){
            double best=Double.MAX_VALUE;
            for(int i=0;i<=20;i++)for(int j=0;j<=20;j++){
                Vec3d l=edge(track[sample][0],i),right=edge(track[sample][1],j);
                if(l.squareDistanceTo(right)<best){best=l.squareDistanceTo(right);center=l.add(right).scale(.5);}
            }
        }
        if("ash".equals(fx.sprite))glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
        glTranslated(center.x,center.y,center.z);
        if(flat){glRotatef(90,1,0,0);glRotatef(life*135,0,0,1);}
        else{glRotatef(yaw-180-renderManager.playerViewY,0,1,0);glRotatef(renderManager.playerViewX,1,0,0);}
        glColor4f(1,1,1,1-life);
        glBegin(GL_QUADS);
        glTexCoord2f(0,1);glVertex2f(-r,-r);glTexCoord2f(1,1);glVertex2f(r,-r);
        glTexCoord2f(1,0);glVertex2f(r,r);glTexCoord2f(0,0);glVertex2f(-r,r);
        glEnd();glPopMatrix();glBlendFunc(GL_SRC_ALPHA,GL_ONE);
    }
    Vec3d edge(double[][] points,int i){
        int k=i>10?1:0;
        return point(points[k]).scale(1-(i-k*10)*.1).add(point(points[k+1]).scale((i-k*10)*.1));
    }
}
