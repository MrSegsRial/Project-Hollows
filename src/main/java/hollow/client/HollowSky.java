package hollow.client;

import static org.lwjgl.opengl.GL11.*;


/** Render at the far depth value only. No change to the dimension or camera projection. */
final class HollowSky {
    private static void pigment(int color,float scale,float alpha){
        glColor4f(((color>>16)&255)*scale/255,((color>>8)&255)*scale/255,(color&255)*scale/255,alpha);
    }
    private static void disk(double radius,int rgb,float alpha){
        pigment(rgb,1,alpha);glBegin(GL_TRIANGLE_FAN);glVertex3d(0,0,-10);
        for(int i=0;i<=96;i++){double t=i*Math.PI/48;glVertex3d(radius*Math.cos(t),radius*Math.sin(t),-10);}
        glEnd();
    }
    static void draw(float a,float rage,float time){
        if(a<=0)return;
        glPushAttrib(GL_ALL_ATTRIB_BITS);glPushMatrix();
        try{
            glDisable(GL_FOG);glDisable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_ALPHA_TEST);glDisable(GL_CULL_FACE);
            glEnable(GL_DEPTH_TEST);glDepthFunc(GL_LEQUAL);glDepthRange(1,1);glDepthMask(false);
            glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);glShadeModel(GL_SMOOTH);
            for(int j=-6;j<6;j++){
                glBegin(GL_TRIANGLE_STRIP);
                for(int i=0;i<=48;i++)for(int k=j;k<=j+1;k++){
                    double h=k*Math.PI/12,t=i*Math.PI/24;
                    pigment(rage>.5?0xa61227:0x651523,(float)(.095+.9*Math.exp(-6*Math.abs(h))),a*.98f);
                    glVertex3d(12*Math.cos(h)*Math.cos(t),12*Math.sin(h),12*Math.cos(h)*Math.sin(t));
                }
                glEnd();
            }
            {
                glRotatef(-29,0,1,0);glRotatef(21,1,0,0);
                glBlendFunc(GL_SRC_ALPHA,GL_ONE);
                for(int i=42;i>0;i--)disk(2.52+i*(.05+.015*rage),0xff1024,a*(.053f+.042f*rage)*(43-i)/43);
                glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
                disk(2.57,0xff3445,a);disk(2.48,0xff8064,a);disk(2.42,0x040208,a);
                return;
            }
        }finally{glPopMatrix();glPopAttrib();}
    }
}
