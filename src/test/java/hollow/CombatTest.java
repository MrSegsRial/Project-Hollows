package hollow;
import org.junit.Test;
import static org.junit.Assert.*;
import net.minecraft.nbt.NBTTagCompound;
public class CombatTest {
    @Test public void phaseAndChain(){
        CombatPlan p=new CombatPlan();
        AnnazaContract.install(p);
        assertFalse(p.transition(.51));
        assertTrue(p.transition(.5));
        assertFalse(p.transition(.25));
        assertEquals(.85,p.current().damageTaken,0);
        assertEquals(2,p.current().attack,0);
        assertEquals(1.5,p.current().speed,0);
        p.attacks.put("combo",new CombatPlan.Strike("combo",30,new int[]{5,11},Parry.Cue.GOLD,4,3,120,.5,false,null));
        p.begin("combo");p.age=5;p.chain="combo";
        NBTTagCompound n=new NBTTagCompound();p.save(n);
        CombatPlan q=new CombatPlan();AnnazaContract.install(q);q.attacks.putAll(p.attacks);q.load(n);
        assertTrue(q.current().redCore);assertFalse(q.transition(.9));assertEquals(5,q.age);
        assertEquals("combo",q.chain);assertEquals(6,q.attacks.get(q.action).warning(q.age));
        assertFalse(q.attacks.get(q.action).connects(6));
        assertTrue(q.attacks.get(q.action).connects(11));
        assertFalse(new CombatPlan.Strike("feint",20,new int[0],Parry.Cue.BLUE,1,1,90,0,false,null).connects(10));
    }
    @Test public void arcAndTeleport(){
        assertTrue(Parry.facing(.5,120));assertFalse(Parry.facing(.49,120));
        assertTrue(JudgeRig.clips.get("execution").hidden(22));assertFalse(JudgeRig.clips.get("execution").hidden(23));
    }
}
