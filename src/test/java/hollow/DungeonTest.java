package hollow;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;
public class DungeonTest {
 @Test public void route(){
    for(int z=-2;z<=38;z++)assertTrue(Dungeon.room(0,z)>0);
    for(int x=-17;x<=17;x++)assertTrue(Dungeon.room(x,15)>0);
 }
 @Test public void runs(){
    Random rng=new Random(333);
    Set<String> bosses=new HashSet<>();
    for(int i=0;i<1200;i++){
        int rank=i%6;
        Dungeon.Run r=new Dungeon.Run(i+1,BlockPos.ORIGIN,rank,i%12<6,rng);
        bosses.add(r.boss);
        assertTrue(Roster.find(r.boss).boss);
        assertEquals(r.ash,Roster.find(r.boss).ash);
        assertFalse(r.pack.isEmpty());
        int cost=0;
        for(String id:r.pack){
            Roster mob=Roster.find(id);
            assertEquals(r.ash,mob.ash);assertFalse(mob.boss);
            cost+=1+Dungeon.rank(mob.rank);
        }
        assertTrue(cost<=HollowConfig.baseThreat+rank*HollowConfig.rankThreat);
        r.stage=3;
        UUID id=UUID.randomUUID();r.active.add(id);
        Dungeon.Run saved=HollowManager.gson.fromJson(HollowManager.gson.toJson(r),Dungeon.Run.class);
        assertTrue(saved.defeated(id));assertFalse(saved.defeated(id));assertEquals(4,saved.stage);
    }
    assertEquals(11,bosses.size());
 }
}
