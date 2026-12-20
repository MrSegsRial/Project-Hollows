package hollow.client;

import org.junit.Test;
import static org.junit.Assert.*;

public class PanelSpaceTest {
    @Test public void projectedButtonCenters(){
        PanelSpace plane=new PanelSpace();
        for(double fov:new double[]{30,70,110})for(double aspect:new double[]{.75,4./3,16./9,21./9}){
            plane.aim(0,0,fov,aspect,0);
            double k=plane.unit;
            for(boolean left:new boolean[]{true,false}){
                double anchor=PanelSpace.anchor(0,left,fov,aspect);
                assertEquals(left,anchor<0);
                for(int pitch:new int[]{-90,0,90}){
                    plane.aim(-anchor,pitch,fov,aspect,0);
                    assertFalse(plane.inside(-320,-210,640,420));
                }
            }
            for(int i=0;i<6;i++){
                int x=-141+282*(i%2),y=-67+78*(i/2);
                double yaw=Math.atan(x*k);
                double pitch=Math.atan((y+2)*k*Math.cos(yaw));
                plane.aim(Math.toDegrees(yaw),Math.toDegrees(pitch),fov,aspect,2);
                assertEquals(x,plane.x,.0001);
                assertEquals(y,plane.y,.0001);
                assertTrue(plane.inside(x-124,y-29,248,58));
                assertFalse(plane.inside(x+158,y-29,248,58));
            }
        }
    }
}
