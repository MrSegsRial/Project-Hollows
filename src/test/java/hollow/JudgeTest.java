package hollow;
import org.junit.Test;
import static org.junit.Assert.*;
import static hollow.JudgeRig.*;
public class JudgeTest {
 @Test public void contract(){
    assertEquals(60,clips.size());
    Skeleton second=rig("phase_two");
    int hits=0;
    for(String id:clips.keySet()){
        Clip c=clips.get(id);
        assertEquals(id,c.duration,base.clips.get(id).ticks);
        for(int i=0;i<=c.duration;i++){
            for(Skeleton s:new Skeleton[]{base,second})for(float[] p:s.sample(id,i,0,0))for(float v:p)assertTrue(Float.isFinite(v));
        }
        for(Hit h:c.strikes){
            hits++;
            assertSame(h,c.next(h.impact-1));
            assertTrue(tracks.get(id).length>h.impact*2);
            assertFalse(h.fatal&&h.parryable);
        }
    }
    assertEquals(25,hits);
    for(int i=1;i<=4;i++)assertEquals(i,bind(24+11*i));
    for(Species s:Species.roster.values()){
        assertEquals(7,s.clips.get("parried").duration_ticks);
        assertNotNull(s.clips.get("parry").parry);
    }
 }
}
