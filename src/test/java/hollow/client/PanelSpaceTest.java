package hollow.client;

import org.junit.Test;
import org.lwjgl.util.vector.Matrix4f;
import org.lwjgl.util.vector.Vector3f;
import static org.junit.Assert.*;
import static hollow.client.PanelSpace.Position.*;

public class PanelSpaceTest {
    private static Matrix4f projection(double degrees,double aspect){
        Matrix4f p=new Matrix4f();
        p.m11=(float)(1/Math.tan(Math.toRadians(degrees*.5)));
        p.m00=(float)(p.m11/aspect);
        return p;
    }
    @Test public void framingAndButtonCenters(){
        PanelSpace p=new PanelSpace();
        for(double fov:new double[]{30,70,110})for(double aspect:new double[]{.75,4./3,16./9,21./9})
        for(int mode=0;mode<3;mode++)for(int pitch:new int[]{-90,-35,0,35,90})
        for(PanelSpace.Position side:PanelSpace.Position.values()){
            Matrix4f v=new Matrix4f(),proj=projection(fov,aspect);
            v.translate(new Vector3f(.2f,1.62f,mode==0?0:mode==1?4:-4));
            v.rotate((float)Math.toRadians(mode==2?180:0),new Vector3f(0,1,0));
            v.rotate((float)Math.toRadians(pitch),new Vector3f(1,0,0));
            p.camera(v,proj,1400000.3,63.4,-1300000.8);
            p.place(v,proj,side,mode==0);
            if(mode==0)assertEquals(p.oy,p.cy,1e-6);
            if(mode!=0 || pitch==0)assertEquals(side==CENTER,p.intersect(0));
            assertEquals(0,p.nx*p.ux+p.ny*p.uy+p.nz*p.uz,1e-6);
            double offset=(p.cx-p.ox)*p.rx+(p.cz-p.oz)*p.rz;
            assertTrue((Math.abs(offset)+330*p.unit)*proj.m00/2.35<1);
            for(int i=0;i<6;i++){
                int x=-141+282*(i%2),y=-67+78*(i/2);
                p.dx=p.cx-p.ox+p.unit*(x*p.rx-(y+2)*p.ux);
                p.dy=p.cy-p.oy+p.unit*(x*p.ry-(y+2)*p.uy);
                p.dz=p.cz-p.oz+p.unit*(x*p.rz-(y+2)*p.uz);
                assertTrue(p.intersect(2));
                assertEquals(x,p.x,.0001);
                assertEquals(y,p.y,.0001);
                assertTrue(p.inside(x-124,y-29,248,58));
                assertFalse(p.inside(x+158,y-29,248,58));
            }
        }
    }

    @Test public void walkAroundAndLookAway(){
        PanelSpace p=new PanelSpace();
        Matrix4f v=new Matrix4f(),proj=projection(70,1.6);
        p.camera(v,proj,0,0,0);
        p.place(v,proj,CENTER,true);
        assertTrue(p.intersect(0));
        p.camera(v,proj,.4,0,0);
        assertTrue(p.intersect(0));
        assertEquals(.4/p.unit,p.x,1e-6);
        p.dx=1;p.dz=0;
        assertFalse(p.intersect(0));
        assertFalse(p.inside(-320,-210,640,420));
        p.dx=0;p.dz=1;
        assertFalse(p.intersect(0));
        p.oz=-5;
        assertTrue(p.intersect(0));
        assertEquals(-.4/p.unit,p.x,1e-6);
        p.oz=-30;
        assertFalse(p.intersect(0));
    }
}
