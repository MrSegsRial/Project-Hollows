package hollow;

import static org.junit.Assert.*;
import org.junit.Test;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.CompressedStreamTools;
import java.io.*;

public class SystemProfileTest {
    @Test public void lockedAndIndependent(){
        SystemProfile a=new SystemProfile(),b=new SystemProfile();
        assertFalse(a.grant(100));
        assertTrue(a.awaken());
        assertTrue(a.grant(413));
        assertEquals(3,a.level);
        assertEquals(10,a.points);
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
        assertEquals(4,b.points);
        assertEquals(40,b.xp);
        assertEquals(313,b.needed);
        assertEquals(1,b.stats[2]);
        assertEquals(a.profession,b.profession);
        assertEquals(a.title,b.title);
    }
}
