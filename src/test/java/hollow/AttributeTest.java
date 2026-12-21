package hollow;
import java.io.*;
import net.minecraft.nbt.NBTTagCompound;
import io.netty.buffer.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static hollow.Attributes.*;

public class AttributeTest {
    final Rules rules=new Rules(new InputStreamReader(getClass().getResourceAsStream("/ascension/attributes.json")));
    @Test public void batchMigrationAndReplay(){
        SystemProfile p=new SystemProfile();
        int[] a={1,0,0,1,1,2};
        assertFalse(p.allocate(a,0,rules));
        p.awaken();p.grant(100);
        long r=p.revision;
        assertFalse(p.allocate(new int[]{2,1,1,1,1,1},r,rules));
        assertFalse(p.allocate(new int[]{1,1,-1,0,0,0},r,rules));
        assertFalse(p.allocate(new int[]{Integer.MAX_VALUE,Integer.MAX_VALUE,2,0,0,0},r,rules));
        assertEquals(6,p.points);
        assertTrue(p.allocate(a,r,rules));
        assertFalse(p.allocate(a,r,rules));
        assertArrayEquals(a,SystemProfile.restore(p.save()).stats);
        NBTTagCompound old=p.save();old.setIntArray("stats",new int[]{1,2,3,4,5});
        assertArrayEquals(new int[]{1,2,3,0,4,5},SystemProfile.restore(old).stats);
    }
    @Test public void codec(){
        for(int len:new int[]{0,1,9,31,33,128}){
            PlayerSystem.Allocate m=new PlayerSystem.Allocate();
            m.fromBytes(Unpooled.wrappedBuffer(new byte[len]));
            assertNull(m.batch);
        }
        PlayerSystem.Allocate a=new PlayerSystem.Allocate(),b=new PlayerSystem.Allocate();
        a.revision=723;a.batch=new int[]{1,2,3,4,5,6};
        ByteBuf buf=Unpooled.buffer();a.toBytes(buf);b.fromBytes(buf);
        assertArrayEquals(a.batch,b.batch);assertEquals(723,b.revision);
        a.batch[3]=-1;a.toBytes(buf);b.fromBytes(buf);assertNull(b.batch);
    }
    @Test public void snapshots(){
        for(int n:new int[]{8,20}){
            PlayerSystem.Snapshot s=new PlayerSystem.Snapshot(),client=new PlayerSystem.Snapshot();
            s.data=new SystemProfile();s.data.awaken();s.data.points=n;
            s.data.view.setDouble("armor",n*2);
            ByteBuf wire=Unpooled.buffer();s.toBytes(wire);client.fromBytes(wire);
            assertEquals(n,client.data.points);assertEquals(n*2,client.data.view.getDouble("armor"),0);
        }
    }
    @Test public void gearAndCombat(){
        Attributes a=new Attributes(rules),b=new Attributes(rules);
        Value hp=b.value("health");
        b.put(new Mod("chest","armor",Source.EQUIPMENT,Op.FLAT,50,0));
        b.put(new Mod("chest","armor",Source.EQUIPMENT,Op.FLAT,50,0));
        assertSame(hp,b.value("health"));
        assertEquals(50,damage(100,false,a,b,.8),.00001);
        assertEquals(100,damage(100,true,a,b,.8),.00001);
        a.put(new Mod("sharp","penetration",Source.SKILL,Op.FLAT,60,0));
        assertEquals(100,damage(100,false,a,b,.8),.00001);
        a.put(new Mod("crit","critical_chance",Source.BUFF,Op.FLAT,1,100));
        assertEquals(150,damage(100,false,a,b,.1),.00001);
        a.expire(100);b.remove("chest");
        assertEquals(0,b.get("armor"),0);
        b.allocations(new int[]{0,999990,999990,999990,0,0});
        assertEquals(20,b.dashTicks());assertEquals(1000000,b.get("health"),0);
        assertTrue(damage(100,false,a,b,.1)>=5);
        assertTrue(stagger(100,a,b)<100);
    }
}
