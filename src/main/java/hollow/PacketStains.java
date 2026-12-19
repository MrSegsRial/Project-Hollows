package hollow;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class PacketStains implements IMessage,IMessageHandler<PacketStains,IMessage> {
    long[] positions;
    public PacketStains() {}
    PacketStains(long[] data) { positions=data; }
    public void toBytes(ByteBuf out) {
        for(long p:positions) out.writeLong(p);
    }
    public void fromBytes(ByteBuf in) {
        positions=new long[in.readableBytes()/8];
        for(int i=0;i<positions.length;i++) positions[i]=in.readLong();
    }
    public IMessage onMessage(PacketStains packet,MessageContext ctx) {
        ProjectHollow.proxy.stains(packet.positions);
        return null;
    }
}
