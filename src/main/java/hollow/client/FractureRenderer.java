package hollow.client;

import hollow.HollowConfig;
import net.minecraft.util.math.*;
import static org.lwjgl.opengl.GL11.*;

final class FractureRenderer {
    // Called within the sphere renderer's saved GL state.
    static void draw(long[] positions,double x,double y,double z,Vec3d camera,float phase) {
        glDepthMask(false);
        double range=HollowConfig.fractureDistance;
        for(long packed:positions) {
            BlockPos p=BlockPos.fromLong(packed);
            double dx=p.getX()+.5-camera.x,dz=p.getZ()+.5-camera.z,dy=p.getY()+1-camera.y;
            if(dx*dx+dy*dy+dz*dz>range*range) continue;
            double time=phase*2*Math.PI+(p.hashCode()&255);
            glPushMatrix();
            try {
                glTranslated(p.getX()+.5-x,p.getY()+1.16-y+.055*Math.sin(time*3),p.getZ()+.5-z);
                glRotated(Math.toDegrees(Math.atan2(dx,dz)),0,1,0);
                glRotated(12*Math.sin(time)+8,0,0,1);
                for(int layer=0;layer<4;layer++) {
                    glBegin(GL_QUAD_STRIP);
                    for(int i=0;i<=14;i++) {
                        double u=i/14.0;
                        double taper=Math.sin(Math.PI*u);
                        double center=.12*Math.sin(i*4.2)+.055*Math.sin(i+time*5);
                        double width=taper*(.18+.07*Math.sin(i*2.3+time*2));
                        double height=1.95*(u-.5);
                        if(layer==0) {
                            glColor4f(.016f,.004f,.042f,1);
                            glVertex3d(center-width,height,0);
                            glVertex3d(center+width,height,0);
                        } else {
                            int sign=layer==1?-1:1;
                            if(layer==3) {
                                glColor4f(.45f,.25f,1,.34f);
                                glVertex3d(center-width*.6,height,0);
                                glColor4f(.1f,.01f,.22f,0);
                                glVertex3d(center,height,0);
                            } else {
                                glColor4f(.78f,.98f,1,1);
                                glVertex3d(center+sign*width,height,0);
                                glColor4f(.47f,.07f,1,0);
                                glVertex3d(center+sign*(width+.19*taper),height,0);
                            }
                        }
                    }
                    glEnd();
                }
                glBegin(GL_TRIANGLES);
                for(int i=0;i<12;i++) {
                    double a=time*2+i*2.4,b=.46*Math.sin(a),c=.94*Math.cos(i+time);
                    glColor4f(.6f,.92f,1,.78f);
                    glVertex3d(b,c,.04);
                    glVertex3d(b+.037,c+.035,.04);
                    glVertex3d(b+.014,c+.115,.04);
                }
                glEnd();
            } finally { glPopMatrix(); }
        }
    }
}
