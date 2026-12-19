package hollow;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class PacketHollowSync implements IMessage, IMessageHandler<PacketHollowSync,IMessage> {
    double[] geometry;
    public PacketHollowSync() {}
    PacketHollowSync(double[] values) { geometry=values; }
    public void toBytes(ByteBuf out) {
        for (double d:geometry) out.writeDouble(d);
    }
    public void fromBytes(ByteBuf in) {
        if (in.readableBytes()%32!=0) throw new IllegalArgumentException("Incomplete sphere");
        geometry=new double[in.readableBytes()/8];
        for (int i=0;i<geometry.length;i++) geometry[i]=in.readDouble();
    }
    public IMessage onMessage(PacketHollowSync packet,MessageContext ctx) {
        ProjectHollow.proxy.receive(packet.geometry);
        return null;
    }
}
