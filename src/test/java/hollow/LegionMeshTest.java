package hollow;
import java.io.*;
import java.util.*;
import hollow.client.vfx.LegionFx;
import hollow.client.vfx.LegionFx.V;
import static org.junit.Assert.*;
import org.junit.Test;
public class LegionMeshTest implements LegionFx.Pose,LegionFx.Sink {
 int vertices;
 public void vertex(V v,int rgb,double alpha){
    assertTrue(Double.isFinite(v.x+v.y+v.z+alpha));vertices++;
 }
 public V at(String node,double t){return new V(Math.sin(t),1,Math.cos(t));}
 public V ground(V v){return new V(v.x,0,v.z);}
 public V target(int t){return new V(3,0,0);}
 public V projectile(double t){return at("",t);}
 @Test public void sweep(){
    Map<String,LegionFx.Cue[]> map=new com.google.gson.Gson().fromJson(new InputStreamReader(getClass().getResourceAsStream("/assets/projecthollow/legion_fx.json")),new com.google.gson.reflect.TypeToken<Map<String,LegionFx.Cue[]>>(){}.getType());
    for(int quality=0;quality<3;quality++){
        LegionFx mesh=new LegionFx(this,quality);
        long start=System.nanoTime();
        int peak=0,total=0,frames=0;
        for(String key:map.keySet()){
            String[] a=key.split("/");
            int ticks=Roster.find(a[0]).clips.get(a[1]).ticks;
            for(double t=0;t<ticks;t+=.25){
                vertices=0;mesh.draw(map.get(key),t,this);
                peak=Math.max(peak,vertices);total+=vertices;frames++;
                assertTrue(key,vertices<=4096);
            }
        }
        System.out.println("mesh "+quality+" frames="+frames+" peak="+peak+" total="+total+" ns/frame="+(System.nanoTime()-start)/frames);
        assertTrue(total>0);
    }
 }
}
