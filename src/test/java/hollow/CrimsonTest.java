package hollow;

import org.junit.Test;
import static org.junit.Assert.*;
import static hollow.JudgeRig.*;
import net.minecraft.util.math.Vec3d;

public class CrimsonTest {
    @Test public void timing(){
        Clip v=clips.get("final_verdict");
        assertEquals(94,v.duration);
        assertFalse(v.available(false));
        assertTrue(v.available(true));
        for(int t=0;t<=94;t++){
            int b=bind(t);
            if(b>0){
                assertTrue(v.at(t).parryable);
                assertEquals(t+4,clips.get("verdict_bind_"+b).parry.rejoin);
            }else assertFalse(t==18||t==24||t==30||t==36);
        }
        assertTrue(v.at(67).fatal && v.at(86).fatal && v.projectiles[0].fatal);
        assertEquals(87,v.projectiles[0].release);
        assertTrue(v.hidden(54)&&v.hidden(59)&&!v.hidden(60));
        assertTrue(clips.get("rejection_ii").catches(5));
        assertFalse(clips.get("rejection_ii").catches(6));
        for(Clip c:clips.values())for(Hit h:c.strikes){
            assertTrue(h.sample_interval[0]<=h.impact && h.impact<=h.sample_interval[1]);
            assertTrue(2*h.sample_interval[1]<tracks.get(c.id).length);
            assertTrue(c.id,h.fatal||Annaza.damage(c.id)>0);
        }
    }
    @Test public void lateTrackerReconstructsActiveCast(){
        CrimsonField server=new CrimsonField(),client=new CrimsonField();
        server.sites.add(new CrimsonField.Site(0,0,100,7,"final_verdict",new Vec3d(3,4,5),90));
        client.restore(server.snapshot());
        CrimsonField.Site shot=client.sites.get(0);
        assertEquals(7,shot.sequence);
        assertEquals(100,shot.start);
        assertEquals(-15.5,shot.at(shot.travel(10)).x,.001);
        assertTrue(shot.cast.fatal);
        server.clear();
        client.restore(server.snapshot());
        assertTrue(client.sites.isEmpty());
    }
    @Test public void cancellationAndDespawn(){
        CrimsonField f=new CrimsonField();
        f.sites.add(new CrimsonField.Site(2,0,12,1,"hellfire_dominion",Vec3d.ZERO,0));
        f.sites.add(new CrimsonField.Site(0,0,0,1,"final_verdict",Vec3d.ZERO,0));
        f.cancelWarnings(1);
        assertEquals(1,f.sites.size());
        assertEquals(20,f.sites.get(0).travel(20),0);
        f.clear();
        assertTrue(f.sites.isEmpty());
    }
}
