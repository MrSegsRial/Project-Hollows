package hollow;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import org.junit.Test;
import static org.junit.Assert.*;
public class DungeonTest {
 @Test public void lootBounds(){
    Random rng=new Random(444);Loot.upgrade=20;
    for(int i=0;i<1000;i++)for(int rank=0;rank<6;rank++)for(Layout.Role role:Layout.Role.values()){
        int tier=Loot.tier(rank,role,rng);
        assertTrue(tier>=0&&tier<=rank+1);
        if(role==Layout.Role.BOSS)assertTrue(tier>=rank);
    }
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
        assertTrue(cost<=HollowConfig.baseThreat+rank*HollowConfig.rankThreat+HollowConfig.extraThreat*(1+rank/2));
        r.stage=3;
        UUID id=UUID.randomUUID();r.active.add(id);
        Dungeon.Run saved=HollowManager.gson.fromJson(HollowManager.gson.toJson(r),Dungeon.Run.class);
        assertTrue(saved.defeated(id));assertFalse(saved.defeated(id));assertEquals(4,saved.stage);
    }
    assertEquals(11,bosses.size());
 }
}
