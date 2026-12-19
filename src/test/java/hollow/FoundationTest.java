package hollow;

import org.junit.Test;
import static org.junit.Assert.*;
import io.netty.buffer.*;
import net.minecraft.nbt.*;
import net.minecraft.util.math.Vec3d;
import java.io.*;

public class FoundationTest {
    final HollowManager m=new HollowManager("test");
    final CommandHollow command=new CommandHollow();

    Hollow spawn(int x) throws Exception {
        command.run(m,new Vec3d(x,64,0),0,"spawn","black_death","20");
        return m.all.values().stream().filter(h->h.x==x).findFirst().get();
    }

    @Test public void commandsAndGrowth() throws Exception {
        Hollow h=spawn(0);
        assertEquals(7,EtherVariant.values().length);
        assertEquals(2,command.getRequiredPermissionLevel());
        assertEquals(32,h.z,0);
        long start=h.epc;
        m.advance(7);
        m.advance(13);
        assertEquals(start+10,h.epc);
        assertTrue(h.radius>20);
        command.run(m,Vec3d.ZERO,0,"radius",h.id.toString(),"1000");
        assertEquals(1000,h.radius,0);
        command.run(m,Vec3d.ZERO,0,"remove",h.id.toString());
        assertTrue(m.all.isEmpty());
    }

    @Test public void persistence() throws Exception {
        Hollow h=spawn(0);
        h.setEpc(Long.MAX_VALUE);
        m.advance(7);
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        CompressedStreamTools.writeCompressed(m.writeToNBT(new NBTTagCompound()),bytes);
        HollowManager other=new HollowManager("test");
        other.readFromNBT(CompressedStreamTools.readCompressed(new ByteArrayInputStream(bytes.toByteArray())));
        assertEquals(Long.MAX_VALUE,h.epc);
        assertEquals(h.save(),other.all.get(h.id).save());
    }

    @Test public void reproduction() throws Exception {
        Hollow h=spawn(0);
        assertTrue(h.required>=6000 && h.required<=12000);
        h.setEpc(h.limit+1);
        m.advance(h.required-1);
        assertEquals(1,m.all.size());
        h.setEpc(h.limit);
        assertEquals(0,h.above);
        h.setEpc(h.limit+7);
        m.advance(h.required-1);
        long expected=h.epc+(h.fraction+10)/20;
        m.advance(1);
        assertEquals(2,m.all.size());
        Hollow child=m.all.values().stream().filter(c->c!=h).findFirst().get();
        assertEquals(expected/5,child.epc);
        assertEquals(expected,h.epc+child.epc);
        assertEquals(h.variant,child.variant);
        assertEquals(0,h.above);
    }

    @Test public void overlapAndCollapse() throws Exception {
        Hollow a=spawn(0),b=spawn(40);
        assertTrue(m.anomalies.isEmpty());
        b.resize(21);
        m.changed();
        assertTrue(m.anomalies.get(a.id).contains(b.id));
        command.run(m,Vec3d.ZERO,0,"epc",a.id.toString(),"0");
        m.advance(300);
        assertEquals(10,a.radius,.001);
        assertTrue(m.anomalies.isEmpty());
        m.advance(300);
        assertFalse(m.all.containsKey(a.id));
    }

    @Test public void sync() throws Exception {
        spawn(0);
        spawn(10000);
        double[] view=HollowManager.visible(m,0,64,32);
        assertArrayEquals(new double[]{0,64,32,20},view,0);
        ByteBuf buffer=Unpooled.buffer();
        new PacketHollowSync(view).toBytes(buffer);
        PacketHollowSync decoded=new PacketHollowSync();
        decoded.fromBytes(buffer);
        assertArrayEquals(view,decoded.geometry,0);
        buffer.release();
        assertEquals(0,HollowManager.visible(m,5000,64,0).length);
    }
}
