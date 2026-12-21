package hollow.client.vfx;

import static org.lwjgl.opengl.GL11.*;

/** Emit two vertices at each station. Supply colors and positions only, no state switches. */
public final class DynamicStrip {
    private DynamicStrip(){}
    public interface Station { void pair(float fraction); }
    public static void draw(int segments,Station station){
        if(segments<1)return;
        glBegin(GL_TRIANGLE_STRIP);
        try{
            for(int i=0;i<=segments;i++)station.pair((float)i/segments);
        }finally{glEnd();}
    }
}
