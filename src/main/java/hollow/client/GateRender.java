package hollow.client;
import hollow.*;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.util.ResourceLocation;
import static org.lwjgl.opengl.GL11.*;

final class GateRender extends Render<Portal> {
    GateRender(RenderManager manager){super(manager);}
    protected ResourceLocation getEntityTexture(Portal gate){return null;}
    public void doRender(Portal gate,double x,double y,double z,float yaw,float partial){
        double time=(gate.ticksExisted+partial)*.06;
        int n=HollowConfig.vfxQuality.segments;
        boolean ash=gate.label().endsWith("ASHJAW");
        int unit=glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE);
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glPushMatrix();
        try{
            glTranslated(x,y+1.5,z);
            glRotatef(-renderManager.playerViewY,0,1,0);
            OpenGlHelper.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            glDisable(GL_TEXTURE_2D);
            OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
            glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_CULL_FACE);
            glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            glDepthMask(false);glDisable(GL_ALPHA_TEST);glShadeModel(GL_SMOOTH);
            for(int layer=0;layer<3;layer++){
                glBegin(GL_TRIANGLE_STRIP);
                for(int i=0;i<=n;i++){
                    double a=i*Math.PI*2/n,dx=Math.cos(a),dy=1.46*Math.sin(a);
                    double r=.94+.04*Math.sin(a*5+time)+.02*Math.cos(time*2-a*3);
                    if(layer==0){glColor4f(.055f,.02f,.12f,.92f);glVertex3d(0,0,0);}
                    else{
                        glColor4f(ash?1:.35f,.87f,ash?.25f:1,.9f);
                        glVertex3d(dx*r,dy*r,0);
                    }
                    glColor4f(ash?1:.12f,.45f,ash?.08f:1,layer==0?.83f:0);
                    double edge=layer==0?r:layer==1?r+.21:r-.24;
                    glVertex3d(dx*edge,dy*edge,0);
                }
                glEnd();
            }
        }finally{glPopMatrix();glPopAttrib();OpenGlHelper.setActiveTexture(unit);}
        renderLivingLabel(gate,gate.label(),x,y,z,32);
    }
}
