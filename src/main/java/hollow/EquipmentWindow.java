package hollow;
import net.minecraft.entity.player.*;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import net.minecraftforge.fml.common.network.simpleimpl.*;
import io.netty.buffer.ByteBuf;

/** Keep vanilla window zero at 46 slots in every game mode. */
public final class EquipmentWindow extends ContainerPlayer {
    public EquipmentWindow(EntityPlayer p){
        super(p.inventory,!p.world.isRemote,p);
        RingSlots.attach(p,this);
    }
    public boolean canInteractWith(EntityPlayer p){
        return p.isEntityAlive()&&!p.capabilities.isCreativeMode&&!p.isSpectator();
    }
    public static class Handler implements IGuiHandler {
        public Object getServerGuiElement(int id,EntityPlayer p,World w,int x,int y,int z){
            return id==1?new EquipmentWindow(p):null;
        }
        public Object getClientGuiElement(int id,EntityPlayer p,World w,int x,int y,int z){
            return id==1?ProjectHollow.proxy.equipment(p):null;
        }
    }
    public static class Open implements IMessage,IMessageHandler<Open,IMessage>{
        public void toBytes(ByteBuf b){}
        public void fromBytes(ByteBuf b){}
        public static void request(){ProjectHollow.channel.sendToServer(new Open());}
        public IMessage onMessage(Open message,MessageContext ctx){
            EntityPlayerMP p=ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(()->{
                if(p.connection.player==p&&!p.hasDisconnected()&&p.isEntityAlive()&&!p.isSpectator()
                    &&!p.capabilities.isCreativeMode&&p.openContainer==p.inventoryContainer&&p.inventory.getItemStack().isEmpty())
                    p.openGui(ProjectHollow.instance,1,p.world,0,0,0);
            });
            return null;
        }
    }
}
