package hollow;
import io.netty.buffer.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class EconomyTest {
 @Test public void sixMaximalRings(){
  Attributes.Rules rules=new Attributes.Rules(new java.io.InputStreamReader(getClass().getResourceAsStream("/ascension/attributes.json")));
  for(String primary:new String[]{"STR","AGI","VIT","END","INT","PER"}){
   Attributes a=new Attributes(rules);
   for(int i=0;i<6;i++)a.put(new Attributes.Mod("ring"+i,primary,Attributes.Source.EQUIPMENT,Attributes.Op.FLAT,1000,0));
   assertEquals(6010,a.get(primary),0);
   for(String key:rules.ids())assertTrue(Double.isFinite(a.get(key)));
   assertTrue(a.get("movement_speed")<=1.6&&a.dashTicks()>=20);
   assertTrue(a.get("armor")<=1000000&&a.get("health")<=1000000);
   for(boolean magic:new boolean[]{true,false}){
    double damage=Attributes.damage(100,magic,a,a,0);assertTrue(damage>0&&damage<=4000);
   }
  }
 }
 @Test public void bounds(){
  assertEquals(-1,Gold.change(Long.MAX_VALUE,1));
  assertEquals(-1,Gold.change(3,Long.MIN_VALUE));
  assertEquals(-1,Gold.change(3,-4));
  assertEquals(0,Gold.change(3,-3));
  assertEquals(Long.MAX_VALUE,Gold.change(Long.MAX_VALUE-5,5));
 }
 @Test public void wire(){
  for(int len=0;len<=12;len++)for(int slot:new int[]{-2,-1,0,35,36})
   for(int n:new int[]{-1,0,1,64,65}){
    ByteBuf b=Unpooled.buffer();
    b.writeLong(7).writeByte(slot).writeByte(n).writeShort(0).writerIndex(len);
    Shop m=new Shop();m.fromBytes(b);
    assertEquals(len==10&&slot>=0&&slot<36&&n>=1&&n<=64,m.slot!=-2);
    assertEquals(0,b.readableBytes());b.release();
   }
 }
}
