package hollow;

import static org.junit.Assert.*;
import org.junit.Test;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.CompressedStreamTools;
import java.io.*;

public class SystemProfileTest {
    @Test public void curve(){
        int[] costs={25,70,129,200,279};
        for(int i=0;i<5;i++)assertEquals(costs[i],SystemProfile.threshold(i+1));
        SystemProfile p=new SystemProfile();p.awaken();p.xp=90;p.stats[0]=12;
        p=SystemProfile.restore(p.save());assertEquals(2,p.level);assertEquals(65,p.xp);assertEquals(12,p.stats[0]);
        assertTrue(p.grant(10000000));assertEquals(200,p.level);assertFalse(p.grant(1));assertEquals(597,p.points);
        p.level=220;assertEquals(220,SystemProfile.restore(p.save()).level);
    }
    @Test public void lockedAndIndependent(){
        SystemProfile a=new SystemProfile(),b=new SystemProfile();
        assertFalse(a.grant(100));
        assertTrue(a.awaken());
        assertTrue(a.grant(413));
        assertEquals(4,a.level);
        assertEquals(9,a.points);
        assertFalse(a.awaken());
        assertFalse(b.awake);
        assertEquals(1,b.level);
    }

    @Test public void persistedAndReplaySafe()throws Exception{
        SystemProfile a=new SystemProfile();
        a.awaken();
        a.profession="test:class";
        a.title="test:title";
        assertFalse(a.grant(-1));
        assertFalse(a.spend(0,a.revision));
        a.grant(140);
        long r=a.revision;
        assertFalse(a.spend(-1,r));
        assertFalse(a.spend(6,r));
        assertTrue(a.spend(2,r));
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        CompressedStreamTools.writeCompressed(a.save(),bytes);
        SystemProfile b=SystemProfile.read(CompressedStreamTools.readCompressed(new ByteArrayInputStream(bytes.toByteArray())));
        assertFalse(b.awaken());
        assertFalse(b.spend(2,r));
        assertEquals(5,b.points);
        assertEquals(45,b.xp);
        assertEquals(129,b.needed);
        assertEquals(1,b.stats[2]);
        assertEquals(a.profession,b.profession);
        assertEquals(a.title,b.title);
    }
}
