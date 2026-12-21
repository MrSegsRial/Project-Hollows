package hollow;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class VesperTest {
    @Test public void score(){
        Roster v=Roster.find("vesper");
        assertEquals("S",v.rank);
        assertEquals(Vesper.class,v.type);
        assertTrue(v.boss);
        assertEquals(11,v.clips.size());
        assertEquals(Arrays.asList("cleave","knell"),v.phase1);
        assertTrue(v.phase2.containsAll(Arrays.asList("vespers","midnight")));
        assertArrayEquals(new int[]{16,26,51},v.clips.get("vespers").physical);
        assertEquals(33,v.clips.get("phase_transition").event("phase_two"));
        assertEquals(40,v.clips.get("phase_transition").event("pulse"));
        JsonObject clips=new JsonParser().parse(new InputStreamReader(getClass().getResourceAsStream(
            "/assets/projecthollow/animations/vesper.animation.json"))).getAsJsonObject().getAsJsonObject("animations");
        v.clips.forEach((name,c)->{
            JsonObject anim=clips.getAsJsonObject("animation.vesper."+name);
            assertEquals(c.ticks-(c.loop?0:2),anim.get("animation_length").getAsDouble()*20,.001);
            for(int i=0;i<c.physical.length;i++){
                int t=c.physical[i];
                assertTrue(c.windows[i].ticks[0]<=t&&c.windows[i].ticks[1]>t);
                for(String node:new String[]{"socket_weapon","socket_edge"}){
                    assertEquals(c.ticks+1,c.tracks.get(node).length);
                    for(double[] xyz:c.tracks.get(node))for(double d:xyz)assertTrue(Double.isFinite(d));
                }
            }
        });
    }
}
