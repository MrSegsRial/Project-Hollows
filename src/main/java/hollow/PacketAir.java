package hollow;

import java.util.*;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class PacketAir implements IMessage,IMessageHandler<PacketAir,IMessage> {
    int air;
    public PacketAir() {}
    PacketAir(int air) { this.air=air; }

    static int state(HollowManager m,Set<UUID> ids) {
        int count=0,variant=0;
        int palace=0;
        for(UUID id:ids) {
            Hollow h=m.all.get(id);
            if(h!=null && h.remaining==0) {
                count++;
                Sanctuary site=m.palaces.get(id);
                if(site!=null)palace=Math.max(palace,site.rage?128:64);
                variant=Math.max(variant,h.variant.ordinal());
            }
        }
        return Math.min(2,count)*16+variant+palace;
    }

    public void toBytes(ByteBuf b) { b.writeByte(air); }
    public void fromBytes(ByteBuf b) { air=b.readUnsignedByte(); }
    public IMessage onMessage(PacketAir p,MessageContext ctx) {
        ProjectHollow.proxy.air(p.air);
        return null;
    }
}
