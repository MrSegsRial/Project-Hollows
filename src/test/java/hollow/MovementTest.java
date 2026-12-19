package hollow;

import java.io.*;
import org.junit.Test;
import static org.junit.Assert.*;
import net.minecraft.util.math.Vec3d;

public class MovementTest {
    @Test public void contactsAndRate(){
        assertTrue(Gait.crossed(15.6f,16.2f,16,32));
        assertFalse(Gait.crossed(16,16.8f,16,32));
        assertTrue(Gait.crossed(31.5f,32.3f,0,32));
        assertEquals(5,Gait.advance(5,0,2.1),0);
        assertEquals(6.5,Gait.advance(5,50,2.1),0);
        assertEquals(1.5/2.1,Gait.advance(0,.075,2.1),.0001);
    }

    @Test public void acceleration(){
        double last=2.8;
        for(int t=0;t<=24;t++){
            double speed=HeavyMotion.ease(2.8,7,t/24.);
            assertTrue(speed>=last && speed-last<.27);
            last=speed;
        }
        assertEquals(7,last,1e-6);
        assertEquals(0,HeavyMotion.ease(7,0,1.2),1e-6);
    }

    private Reader read(String path)throws Exception{
        return new InputStreamReader(getClass().getResourceAsStream(path),"UTF-8");
    }
    @Test public void plantedFeet()throws Exception{
        for(String variant:new String[]{"petra","irradiant"}){
            String root="/assets/projecthollow/ethereal_assets/"+variant+"/heavy/";
            try(Reader a=read(root+"models/rig.json");Reader b=read(root+"animations/motion.json")){
                Skeleton rig=new Skeleton(a,b);
                int count=0;
                for(Skeleton.Bone bone:rig.bones){
                    if(!bone.name.matches("leg[LR]Foot"))continue;
                    count++;
                    float[] p=bone.pivot;
                    for(float t=0;t<=16;t+=.5f){
                        float tick=bone.name.equals("legLFoot")?t:t+16;
                        Vec3d v=rig.transformBone(new Vec3d(p[0],p[1],p[2]),rig.sample("walk",tick,0,0),bone.name);
                        assertEquals(bone.name+" "+t,.282,v.y,.001);
                        assertEquals(bone.name+" "+t,(t-8)*2.1/20,v.z,.001);
                    }
                }
                assertEquals(2,count);
            }
        }
    }
}
