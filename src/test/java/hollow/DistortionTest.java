package hollow;

import org.junit.Test;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import static org.junit.Assert.*;

public class DistortionTest {
    final HollowManager manager=new HollowManager("test");
    final Distortion space=manager.space;
    final BlockPos start=new BlockPos(0,64,0);

    Hollow create(int x) {
        Hollow h=new Hollow(EtherVariant.MIASMA,x,64,0,100000,manager.random);
        h.resize(20);
        manager.all.put(h.id,h);
        manager.changed();
        return h;
    }

    @Test public void membership() {
        Hollow a=create(0),b=create(30);
        assertTrue(space.membership(-21,64,0).isEmpty());
        assertEquals(Collections.singleton(a.id),space.membership(0,64,0));
        assertEquals(new HashSet<>(Arrays.asList(a.id,b.id)),space.membership(15,64,0));
        assertTrue(space.membership(51,64,0).isEmpty());
    }

    @Test public void travel() {
        Distortion.Travel t=new Distortion.Travel();
        assertTrue(t.entered(true,10));
        t.arrived(10);
        t.entered(false,11);
        assertFalse(t.entered(true,12));
        assertFalse(t.entered(true,1000));
        t.entered(false,1001);
        assertTrue(t.entered(true,1002));
    }

    @Test public void destinations() {
        manager.random.setSeed(7);
        Hollow a=create(0);
        Fissure origin=space.add(a,start,Fissure.Type.SPATIAL);
        space.add(create(2),start.west(3),Fissure.Type.SPATIAL);
        assertNull(space.spatial(origin,p->true));
        space.add(a,start.east(3),Fissure.Type.EXTRACTION);
        space.add(a,start.east(6),Fissure.Type.SPATIAL);
        assertNull(space.spatial(origin,p->false));
        Set<BlockPos> choices=new HashSet<>();
        for(int i=0;i<50;i++) choices.add(space.spatial(origin,p->true));
        assertEquals(new HashSet<>(Arrays.asList(start.east(3),start.east(6))),choices);
    }

    @Test public void lifecycle() {
        Hollow a=create(0);
        int small=space.target(a);
        a.resize(120);
        assertTrue(space.target(a)>small);
        Fissure f=space.add(a,start,Fissure.Type.EXTRACTION);
        HollowManager copy=new HollowManager("test");
        copy.readFromNBT(manager.writeToNBT(new NBTTagCompound()));
        assertEquals(f.save(),copy.space.rifts.get(f.id).save());
        a.collapse();
        manager.advance(a.remaining);
        assertTrue(space.rifts.isEmpty());
        copy.all.clear();
        copy.changed();
        assertTrue(copy.space.rifts.isEmpty());
    }
}
