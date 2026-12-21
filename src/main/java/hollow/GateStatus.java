package hollow;
import java.util.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.*;

public class GateStatus implements IMessage,IMessageHandler<GateStatus,IMessage>{
    public String label;
    public float progress;
    public int dimension;
    public GateStatus(){}
    public void toBytes(ByteBuf b){b.writeInt(dimension).writeFloat(progress);ByteBufUtils.writeUTF8String(b,label);}
    public void fromBytes(ByteBuf b){dimension=b.readInt();progress=b.readFloat();label=ByteBufUtils.readUTF8String(b);}
    public IMessage onMessage(GateStatus m,MessageContext ctx){ProjectHollow.proxy.gate(m);return null;}
    static void update(WorldServer world,HollowManager data){
        boolean inside=world.provider.getDimension()!=0;
        long now=world.getTotalWorldTime();
        for(EntityPlayer player:world.playerEntities){
            Dungeon.Run r=null;
            if(inside)r=data.runs.get(Portal.current(player));
            else{
                int radius=HollowConfig.gateHudRadius;double best=radius*radius;
                for(Portal gate:world.getEntitiesWithinAABB(Portal.class,player.getEntityBoundingBox().grow(radius))){
                    double distance=player.getDistanceSq(gate);
                    if(distance<best){best=distance;r=data.runs.get(gate.id);}
                }
            }
            if(r==null)continue;
            if(inside&&r.lastClock!=now){
                r.lastClock=now;
                if(r.stage!=4)r.elapsed++;
                data.depths.touch(r,data);
                data.markDirty();
            }
            GateStatus packet=new GateStatus();
            packet.dimension=player.dimension;
            BlockPos p=BlockPos.fromLong(r.gate);
            String state=r.stage==4?"CLEAR":!r.built&&r.layout!=null?"BUILD":r.ash?"ASHJAW":"LEGION";
            packet.label=String.format(Locale.ROOT,"%s  %s   %d / %d / %d   %02d:%02d",Dungeon.RANK[r.rank],state,p.getX(),p.getY(),p.getZ(),r.elapsed/60,r.elapsed%60);
            int total=1,done=r.stage==4?1:0;
            if(r.layout!=null)for(Layout.Node n:r.layout.nodes)if(n.role==Layout.Role.FIGHT){total++;if(n.cleared)done++;}
            packet.progress=done/(float)total;
            ProjectHollow.channel.sendTo(packet,(EntityPlayerMP)player);
        }
    }
}
