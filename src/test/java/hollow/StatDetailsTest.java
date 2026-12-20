package hollow;
import static org.junit.Assert.*;
import org.junit.Test;
import java.io.InputStreamReader;
import net.minecraft.nbt.NBTTagCompound;

public class StatDetailsTest {
    @Test public void sourceSeparationAndExpiry(){
        Attributes.Rules r=new Attributes.Rules(new InputStreamReader(getClass().getResourceAsStream("/ascension/attributes.json")));
        Attributes a=new Attributes(r);
        NBTTagCompound v=new NBTTagCompound();
        int i=0;
        for(String id:r.ids())v.setString("id"+i++,id);
        v.setInteger("size",i);
        a.allocations(new int[]{0,3,0,0,0,0});
        for(int slot=0;slot<6;slot++){
            String key="artifact:"+slot+":";
            a.put(new Attributes.Mod(key+"bonus","AGI",Attributes.Source.EQUIPMENT,Attributes.Op.FLAT,2,0));
            a.put(new Attributes.Mod(key+"cost","VIT",Attributes.Source.EQUIPMENT,Attributes.Op.FLAT,-1,0));
        }
        a.put(new Attributes.Mod("slow","AGI",Attributes.Source.DEBUFF,Attributes.Op.PERCENT,-.25,20));
        a.put(new Attributes.Mod("sprint","AGI",Attributes.Source.BUFF,Attributes.Op.MULTIPLY,2,30));
        StatDetails.write(a,v);
        assertEquals(13,a.value("AGI").base,0);
        assertEquals(37.5,a.get("AGI"),0);
        assertEquals(8,a.get("health"),0);
        assertEquals(-12,a.contributions("health").get("VIT"),0);
        assertTrue(v.getString("up1").contains("+12 flat"));
        assertTrue(v.getString("down1").contains("-25%"));
        assertTrue(v.getString("down2").contains("-6 flat"));
        assertEquals(9,v.getTagList("detail1",10).tagCount());
        assertEquals(2,v.getTagList("effects",10).tagCount());
        assertEquals(1,v.getInteger("buffs"));assertEquals(1,v.getInteger("debuffs"));
        assertEquals(a.dashTicks(),v.getInteger("dashTicks"));
        a.expire(20);StatDetails.write(a,v);
        assertEquals(0,v.getInteger("debuffs"));
        assertEquals(50,a.get("AGI"),0);
        a.expire(30);StatDetails.write(a,v);
        assertEquals(0,v.getInteger("buffs"));
        assertEquals(25,a.get("AGI"),0);
        for(int slot=0;slot<6;slot++){
            a.remove("artifact:"+slot+":bonus");a.remove("artifact:"+slot+":cost");
        }
        assertEquals(13,a.get("AGI"),0);
        assertEquals(20,a.get("health"),0);
    }
}
