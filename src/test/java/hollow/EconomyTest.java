package hollow;
import io.netty.buffer.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class EconomyTest {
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
