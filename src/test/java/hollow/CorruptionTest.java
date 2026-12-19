package hollow;

import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NBTTagCompound;

public class CorruptionTest {
    final Random random=new Random(123);
    Hollow make() {
        return new Hollow(EtherVariant.BLACK_DEATH,0,64,0,100000,random);
    }

    @Test public void depthAndLegacy() {
        for(double radius:new double[]{20,100,500,1000}) {
            for(int i=0;i<100;i++) {
                double depth=Corruption.depth(radius,random);
                assertTrue(depth>=radius*.15 && depth<=radius*.20);
            }
        }
        Hollow h=make();
        NBTTagCompound n=h.save();
        n.removeTag("transformed");
        n.removeTag("remainder");
        Hollow restored=Hollow.load(n);
        restored.setEpc(500000);
        assertEquals(h.y,restored.y,0);
        assertEquals(0,restored.transformed);
    }

    @Test public void allocationAndAtmosphere() {
        Hollow a=make(),b=make();
        HollowManager m=new HollowManager("test");
        m.all.put(a.id,a);
        m.all.put(b.id,b);
        BlockPos p=new BlockPos(0,64,0);
        Hollow winner=Corruption.owner(Arrays.asList(a,b),p);
        assertSame(winner,Corruption.owner(Arrays.asList(b,a),p));
        assertEquals(2,PacketAir.state(m,m.all.keySet())/16);
        winner.collapse();
        assertEquals(1,PacketAir.state(m,m.all.keySet())/16);
        assertNotSame(winner,Corruption.owner(m.all.values(),p));
        assertNull(Corruption.owner(m.all.values(),p.east(10000)));
        a.collapse();
        b.collapse();
        assertNull(Corruption.owner(m.all.values(),p));
        assertEquals(0,PacketAir.state(m,m.all.keySet()));
    }

    @Test public void chunkIndexRoundTrip() {
        Residue r=new Residue();
        BlockPos p=new BlockPos(-1,255,-1);
        r.put(p,Matter.Kind.ORE);
        r.put(p,Matter.Kind.ORE);
        r.put(BlockPos.ORIGIN,Matter.Kind.STONE);
        assertEquals(29,r.rate());
        Residue loaded=Residue.decode(r.encode());
        assertArrayEquals(r.counts,loaded.counts);
        loaded.put(p,Matter.Kind.GRASS);
        assertEquals(7,loaded.rate());
        loaded.put(p,null);
        assertEquals(4,loaded.rate());
    }

    @Test public void fractionalEpc() {
        Hollow h=make();
        h.rate=750;
        Corruption.emit(h);
        Hollow restored=Hollow.load(h.save());
        restored.rate=250;
        Corruption.emit(restored);
        assertEquals(100001,restored.epc);
        assertEquals(1,restored.emitted);
        restored.epc=Long.MAX_VALUE;
        assertEquals(0,Corruption.credit(restored,50));
    }
}
