package hollow;
import static org.junit.Assert.*;
import org.junit.Test;
import java.util.*;
import net.minecraft.nbt.*;
public class ArtifactTest {
 @Test public void catalog()throws Exception{
  Set<String> ids=new HashSet<>();
  Random rng=new Random(25);
  for(Artifacts.Definition d:Artifacts.defaults()){
   d.validate();assertTrue(ids.add(d.id));
   assertTrue(d.roll(rng,true).getBoolean("flawless"));
   for(int i=0;i<32;i++){
    NBTTagCompound n=d.roll(rng,false);
    assertTrue(n.getInteger("value")>=d.positive[0]&&n.getInteger("value")<=d.positive[1]);
    assertEquals(n.getBoolean("flawless"),!n.hasKey("penalty"));
    assertNotEquals(n.getString("bonus"),n.getString("cost"));
    assertTrue(d.validRoll(n));
    NBTTagCompound bad=n.copy();bad.setInteger("penalty",-1);assertFalse(d.validRoll(bad));
    java.io.ByteArrayOutputStream b=new java.io.ByteArrayOutputStream();
    CompressedStreamTools.writeCompressed(n,b);
    assertEquals(n,CompressedStreamTools.readCompressed(new java.io.ByteArrayInputStream(b.toByteArray())));
   }
  }
  assertEquals(142,ids.size());
 }
}
