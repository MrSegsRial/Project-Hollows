package hollow;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class PacketFissures implements IMessage,IMessageHandler<PacketFissures,IMessage> {
    long[] positions;
    public PacketFissures() {}
    PacketFissures(long[] data) { positions=data; }
    public void toBytes(ByteBuf out) {
        for(long p:positions) out.writeLong(p);
    }
    public void fromBytes(ByteBuf in) {
        positions=new long[in.readableBytes()/8];
        for(int i=0;i<positions.length;i++) positions[i]=in.readLong();
    }
    public IMessage onMessage(PacketFissures packet,MessageContext ctx) {
        ProjectHollow.proxy.fractures(packet.positions);
        return null;
    }
}
