package hollow;
import java.io.*;
import java.util.*;
import hollow.client.vfx.LegionFx;
import static org.junit.Assert.*;
import org.junit.Test;
public class RosterTest {
 @Test public void resources(){
    int count=0;
    assertEquals(22,Roster.all.length);
    for(Roster r:Roster.all){
        assertNotNull(r.type);
        if(r.boss)count++;
        for(String s:new String[]{"geo/"+r.id+".geo.json","textures/entity/"+r.id+".png","animations/"+r.id+".animation.json"})
            assertNotNull(s,getClass().getResource("/assets/projecthollow/"+s));
        for(Roster.Clip c:r.clips.values())for(int t:c.physical){
            assertTrue(t>=0&&t<c.ticks);
            assertNotNull(c.tracks);
        }
    }
    assertEquals(11,count);
 }
 @Test public void effects(){
    Map<String,LegionFx.Cue[]> map=new com.google.gson.Gson().fromJson(new InputStreamReader(getClass().getResourceAsStream("/assets/projecthollow/legion_fx.json")),new com.google.gson.reflect.TypeToken<Map<String,LegionFx.Cue[]>>(){}.getType());
    int total=0;
    for(String key:map.keySet()){
        String[] a=key.split("/");
        assertNotNull(Roster.find(a[0]).clips.get(a[1]));
        total+=map.get(key).length;
    }
    assertEquals(33,map.size());assertEquals(155,total);
 }
}
