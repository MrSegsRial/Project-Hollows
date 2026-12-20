package hollow;

import io.netty.buffer.ByteBuf;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.simpleimpl.*;

/** Owner-only index requests. PlayerPersisted travels with the vanilla player save and respawn. */
public final class RingSlots implements IMessage,IMessageHandler<RingSlots,IMessage> {
    static final String KEY="AscensionRings";
    private static final Map<EntityPlayerMP,Long> last=new WeakHashMap<>();
    int slot=-1,hand;
    long revision;
    public static void request(int slot,int hotbarOrRemove,long revision){
        RingSlots m=new RingSlots();
        m.slot=slot;m.hand=hotbarOrRemove;m.revision=revision;
        ProjectHollow.channel.sendToServer(m);
    }
    public void toBytes(ByteBuf b){b.writeLong(revision).writeByte(slot).writeByte(hand);}
    public void fromBytes(ByteBuf b){
        slot=-1;
        if(b.readableBytes()!=10){b.skipBytes(b.readableBytes());return;}
        revision=b.readLong();
        int i=b.readByte();hand=b.readByte();
        if(i>=0&&i<10&&hand>=-1&&hand<9)slot=i;
    }
    public IMessage onMessage(RingSlots m,MessageContext ctx){
        if(m.slot<0)return null;
        EntityPlayerMP p=ctx.getServerHandler().player;
        synchronized(last){
            long now=System.nanoTime();
            Long old=last.get(p);
            if(old!=null&&now-old<80000000L)return null;
            last.put(p,now);
        }
        p.getServerWorld().addScheduledTask(()->move(p,m.slot,m.hand,m.revision));
        return null;
    }
    static boolean move(EntityPlayerMP p,int slot,int hand,long revision){
        if(slot<0||slot>=10||hand< -1||hand>=9||p.connection.player!=p||p.hasDisconnected()
            ||!p.isEntityAlive()||p.isSpectator()||p.openContainer!=p.inventoryContainer
            ||!p.inventory.getItemStack().isEmpty())return false;
        SystemProfile data=PlayerSystem.load(p);
        if(!data.awake||data.revision!=revision)return false;
        NBTTagCompound root=PlayerStats.persistent(p),bag=root.getCompoundTag(KEY);
        String k="slot"+slot;
        if(hand==-1){
            int free=p.inventory.getFirstEmptyStack();
            if(free<0||!bag.hasKey(k))return false;
            ItemStack out=new ItemStack(bag.getCompoundTag(k));
            if(!(out.getItem() instanceof Artifacts.Ring)||out.getCount()!=1)return false;
            bag.removeTag(k);
            p.inventory.setInventorySlotContents(free,out);
        }else{
            if(bag.hasKey(k)||p.inventory.currentItem!=hand||p.isHandActive())return false;
            ItemStack in=p.getHeldItemMainhand();
            if(!(in.getItem() instanceof Artifacts.Ring)||in.getCount()!=1)return false;
            Artifacts.Ring ring=(Artifacts.Ring)in.getItem();
            NBTTagCompound roll=Artifacts.read(in);
            if(roll==null)in.setTagInfo("AscensionArtifact",ring.def.roll(p.world.rand,false));
            else if(!ring.def.validRoll(roll))return false;
            NBTTagCompound saved=in.serializeNBT();
            p.inventory.setInventorySlotContents(hand,ItemStack.EMPTY);
            bag.setTag(k,saved);
        }
        root.setTag(KEY,bag);
        p.inventory.markDirty();
        p.inventoryContainer.detectAndSendChanges();
        data.revision++;
        PlayerSystem.publish(p,data,false);
        return true;
    }
    static void refresh(EntityPlayerMP p,Attributes a,NBTTagCompound view){
        NBTTagCompound bag=PlayerStats.persistent(p).getCompoundTag(KEY);
        for(int i=0;i<10;i++){
            String key="slot"+i,prefix="artifact:"+i+":";
            view.removeTag(key);
            if(bag.hasKey(key)){
                ItemStack s=new ItemStack(bag.getCompoundTag(key));
                NBTTagCompound n=Artifacts.read(s);
                if(s.getItem() instanceof Artifacts.Ring&&s.getCount()==1){
                    Artifacts.Definition d=((Artifacts.Ring)s.getItem()).def;
                    boolean valid=n!=null&&d.validRoll(n);
                    NBTTagCompound summary=new NBTTagCompound();
                    summary.setString("name",d.name);
                    summary.setString("rank",d.rank);
                    summary.setBoolean("valid",valid);
                    view.setTag(key,summary);
                    if(valid){
                        apply(a,prefix+"bonus",n.getString("bonus"),n.getInteger("value"));
                        if(n.getBoolean("flawless"))a.remove(prefix+"cost");
                        else apply(a,prefix+"cost",n.getString("cost"),-n.getInteger("penalty"));
                        summary.setString("effect","+"+n.getInteger("value")+" "+n.getString("bonus")+
                            (n.getBoolean("flawless")?"  Flawless":"  -"+n.getInteger("penalty")+" "+n.getString("cost")));
                        continue;
                    }
                }
            }
            a.remove(prefix+"bonus");a.remove(prefix+"cost");
        }
    }
    private static void apply(Attributes a,String key,String id,int value){
        a.put(new Attributes.Mod(key,id,Attributes.Source.EQUIPMENT,Attributes.Op.FLAT,value,0));
    }
}
