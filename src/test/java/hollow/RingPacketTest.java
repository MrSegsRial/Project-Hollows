package hollow;
import org.junit.Test;
import static org.junit.Assert.*;
import io.netty.buffer.*;
public class RingPacketTest {
    @Test public void strictWire(){
        for(int size=0;size<=12;size++)for(int slot:new int[]{-1,0,5,6,9,10,127})
            for(int hand:new int[]{-2,-1,0,8,9,127}){
                ByteBuf buf=Unpooled.buffer();
                buf.writeLong(62).writeByte(slot).writeByte(hand).writeShort(0).writerIndex(size);
                RingSlots packet=new RingSlots();
                packet.fromBytes(buf);
                assertEquals(size==10&&slot>=0&&slot<6&&hand>=-1&&hand<9,packet.slot>=0);
                assertEquals(0,buf.readableBytes());
                buf.release();
            }
    }
}
