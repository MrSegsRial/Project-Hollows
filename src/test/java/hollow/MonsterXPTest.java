package hollow;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class MonsterXPTest {
    @Test public void participationAndExpiry(){
        MonsterXP.Ledger ledger=new MonsterXP.Ledger();
        UUID a=new UUID(0,1),b=new UUID(0,2),c=new UUID(0,3);
        ledger.add(c,20,.5);
        ledger.add(b,20,10);
        ledger.add(a,0,.5);
        ledger.add(a,20,.5);
        assertEquals(Arrays.asList(a,b),ledger.eligible(25));
        ledger.add(b,620,1);
        ledger.add(a,621,.5);
        assertEquals(Collections.singletonList(b),ledger.eligible(621));
        assertTrue(ledger.eligible(1221).isEmpty());
    }

    @Test public void conservedShares(){
        for(int reward:new int[]{0,1,25,220,10000000})for(int count=1;count<=32;count++){
            int sum=0;
            for(int i=0;i<count;i++)sum+=MonsterXP.share(reward,count,i);
            assertEquals(reward,sum);
            assertTrue(MonsterXP.share(reward,count,0)>=MonsterXP.share(reward,count,count-1));
        }
    }

    @Test public void migrationAndBounds(){
        SystemProfile old=new SystemProfile();
        old.awaken();
        old.level=3;old.needed=150;old.xp=149;
        SystemProfile p=SystemProfile.restore(old.save());
        assertEquals(612,p.needed);
        assertEquals(149,p.xp);
        assertTrue(p.grant(10000));
        assertTrue(p.level>5);
        assertEquals((p.level-3)*3,p.points);
        assertEquals(p.save(),SystemProfile.restore(p.save()).save());
        assertEquals(1000000000,SystemProfile.threshold(Integer.MAX_VALUE));
    }
}
