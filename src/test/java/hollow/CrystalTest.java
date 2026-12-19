package hollow;

import java.util.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.nbt.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class CrystalTest {
    Crystal fixture(int stage,EnumFacing face) {
        return new Crystal(UUID.randomUUID(),new BlockPos(15,80,15),face,34827,stage,5,107,false,6,15);
    }

    @Test public void formationClock(){
        Crystal f=fixture(3,EnumFacing.DOWN);f.born=450;
        NBTTagCompound n=f.save();
        assertEquals(450,Crystal.load(n).next().born);
        n.removeTag("born");
        assertEquals(-1,Crystal.load(n).born);
        assertEquals(3,Crystal.load(n).stage);
    }
    @Test public void rotationAndPersistence() {
        for(int stage=1;stage<=5;stage++) {
            int count=fixture(stage,EnumFacing.UP).cells.size();
            for(EnumFacing face:EnumFacing.values()) {
                Crystal f=fixture(stage,face);
                assertTrue(f.cells.containsKey(f.anchor));
                assertEquals(count,f.cells.size());
                if(stage<=2) assertEquals(1,count);
                else assertTrue(count>2);
                for(BlockPos p:f.cells.keySet()) {
                    Vec3d offset=new Vec3d(p.subtract(f.anchor));
                    assertTrue(offset.dotProduct(f.axis)>=0);
                    for(AxisAlignedBB box:f.cells.get(p)) {
                        assertEquals(box.intersect(new AxisAlignedBB(p)),box);
                        assertTrue(box.getAverageEdgeLength()>0);
                    }
                }
                f.progress=281;
                NBTTagCompound data=f.save();
                Crystal copy=Crystal.load(data);
                assertEquals(data,copy.save());
                assertEquals(f.cells,Crystal.visual(f.anchor.toLong(),f.seed,f.descriptor()).cells);
            }
        }
    }

    @Test public void multichunkIndex() {
        Crystal f=fixture(5,EnumFacing.DOWN);
        assertTrue(f.cells.keySet().stream().map(Crystals::key).distinct().count()>1);
        HollowManager m=new HollowManager("test");
        NBTTagCompound data=new NBTTagCompound();
        NBTTagList list=new NBTTagList();
        list.appendTag(f.save());
        data.setTag("crystals",list);
        m.readFromNBT(data);
        assertEquals(f.cells.keySet(),m.crystals.byCell.keySet());
        assertEquals(1,m.crystals.all.size());
        assertEquals(f.rate(),m.crystals.all.get(f.id).rate());
    }

    @Test public void legacyAndTotals() {
        assertEquals(8,Matter.Kind.FORMATION.ordinal());
        assertEquals(40,Matter.Kind.FORMATION.value(HollowConfig.milliEpcPerSecond));
        assertEquals(53,HollowConfig.expandedChance.length);
        assertEquals(53,HollowConfig.expandedReward.length);
        assertEquals(53,HollowConfig.expandedRate.length);
        assertEquals(Long.MAX_VALUE,Corruption.sum(Long.MAX_VALUE-1,100));
        long last=0;
        for(int stage=1;stage<=5;stage++) {
            long rate=fixture(stage,EnumFacing.UP).rate();
            assertTrue(rate>last);
            last=rate;
        }
    }

    @Test public void potentialDistribution() {
        int[] frequency=new int[6];
        Random random=new Random(42);
        for(int i=0;i<10000;i++) frequency[Crystals.potential(random)]++;
        assertTrue(frequency[2]>frequency[3] && frequency[3]>frequency[4] && frequency[4]>frequency[5]);
        assertTrue(frequency[5]>0);
    }
}
