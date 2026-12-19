package hollow;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public final class PacketDefense implements IMessage,IMessageHandler<PacketDefense,IMessage>{
    int kind,ticks,window;
    public PacketDefense(){}
    static void send(EntityPlayerMP p,int kind,int ticks,int window){
        if(p.connection==null||p instanceof net.minecraftforge.common.util.FakePlayer)return;
        PacketDefense msg=new PacketDefense();
        msg.kind=kind;msg.ticks=ticks;msg.window=window;
        ProjectHollow.channel.sendTo(msg,p);
    }
    public void toBytes(ByteBuf b){b.writeByte(kind);b.writeShort(ticks);b.writeShort(window);}
    public void fromBytes(ByteBuf b){kind=b.readUnsignedByte();ticks=b.readUnsignedShort();window=b.readUnsignedShort();}
    public IMessage onMessage(PacketDefense m,MessageContext ctx){
        ProjectHollow.proxy.defense(m.kind,m.ticks,m.window);return null;
    }
}
