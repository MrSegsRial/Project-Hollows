package hollow;

import org.junit.Test;
import static org.junit.Assert.*;

public class FurnaceClockTest {
    @Test public void heatBoundaries(){
        assertEquals(100,FurnaceClock.heat(109,0));
        assertEquals(100,FurnaceClock.heat(100,60));
        assertEquals(99,FurnaceClock.heat(100,65));
        assertEquals(60,FurnaceClock.heat(100,260));
        assertEquals(59,FurnaceClock.heat(100,265));
        assertEquals(0,FurnaceClock.heat(100,560));
        assertEquals(0,FurnaceClock.heat(100,Long.MAX_VALUE));
        assertEquals(0,FurnaceClock.heat(Integer.MIN_VALUE,250));
        assertEquals(60,FurnaceClock.heat(60,-100));
    }
    @Test public void noHeatCreatedDuringStorage(){
        for(int start=0;start<=100;start++){
            int previous=start;
            for(int age=0;age<600;age++){
                int next=FurnaceClock.heat(start,age);
                assertTrue(next>=0&&next<=previous);
                previous=next;
            }
        }
    }
}
