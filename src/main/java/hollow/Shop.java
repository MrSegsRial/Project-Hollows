package hollow;

import io.netty.buffer.ByteBuf;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.simpleimpl.*;

/** Open or sell from a single-use server snapshot. No client prices or item data. */
public final class Shop implements IMessage,IMessageHandler<Shop,IMessage> {
    private static final Map<EntityPlayerMP,Quote> quotes=new WeakHashMap<>();
    private static final Map<EntityPlayerMP,Long> last=new WeakHashMap<>();
    private static long serial;
    static final class Quote {
        final long token=++serial;
        final ItemStack[] stacks=new ItemStack[36];
    }
    long token;
    int slot=-2,count;
    public static void request(long token,int slot,int count){
        Shop m=new Shop();m.token=token;m.slot=slot;m.count=count;
        ProjectHollow.channel.sendToServer(m);
    }
    public void toBytes(ByteBuf b){b.writeLong(token).writeByte(slot).writeByte(count);}
    public void fromBytes(ByteBuf b){
        slot=-2;
        if(b.readableBytes()!=10){b.skipBytes(b.readableBytes());return;}
        token=b.readLong();int index=b.readByte();count=b.readByte();
        if(token==0&&index==-1&&count==0||token!=0&&index>=0&&index<36&&count>0&&count<=64)slot=index;
    }
    public IMessage onMessage(Shop m,MessageContext ctx){
        if(m.slot< -1)return null;
        EntityPlayerMP p=ctx.getServerHandler().player;
        synchronized(last){
            long now=System.nanoTime();
            if(last.containsKey(p)&&now-last.get(p)<75000000L)return null;
            last.put(p,now);
        }
        p.getServerWorld().addScheduledTask(()->handle(p,m));
        return null;
    }
    static void handle(EntityPlayerMP p,Shop m){
        if(p.connection.player!=p||p.hasDisconnected()||!p.isEntityAlive())return;
        SystemProfile data=PlayerSystem.load(p);
        if(!data.awake)return;
        Quote old=quotes.get(p);
        String result="";
        if(m.slot>=0){
            if(old==null||old.token!=m.token)return;
            quotes.remove(p);
            result=sell(p,old,m.slot,m.count);
        }
        Quote q=new Quote();
        NBTTagCompound listing=new NBTTagCompound();
        listing.setLong("token",q.token);
        listing.setString("result",result);
        int n=0;
        for(int i=0;i<36;i++){
            ItemStack s=p.inventory.getStackInSlot(i);
            if(!(s.getItem() instanceof Stones)||s.getCount()>64)continue;
            Stones stone=(Stones)s.getItem();
            q.stacks[i]=s.copy();
            NBTTagCompound row=new NBTTagCompound();
            row.setInteger("index",stone.index);row.setInteger("slot",i);
            row.setInteger("price",stone.price);row.setInteger("count",s.getCount());
            String mark=Stones.engraving(s);
            row.setString("mark",mark.substring(0,Math.min(96,mark.length())));
            listing.setTag("s"+n++,row);
        }
        listing.setInteger("size",n);
        quotes.put(p,q);
        data.view.setTag("shop",listing);
        PlayerSystem.publish(p,data,false);
    }
    static String sell(EntityPlayerMP p,Quote q,int slot,int count){
        if(p.isCreative()||p.isSpectator())return "Sales require Survival or Adventure";
        if(p.openContainer!=p.inventoryContainer||!p.inventory.getItemStack().isEmpty())return "Close inventory first";
        ItemStack s=p.inventory.getStackInSlot(slot);
        if(!(s.getItem() instanceof Stones)||count<1||count>s.getCount()||s.getCount()>64||
           q.stacks[slot]==null||!ItemStack.areItemStacksEqual(s,q.stacks[slot]))return "Stack changed - review again";
        long total=(long)count*((Stones)s.getItem()).price;
        long next=Gold.change(Gold.balance(p),total);
        if(next<0)return "Gold limit reached";
        s.shrink(count);
        Gold.store(p,next);
        p.inventory.markDirty();
        p.inventoryContainer.detectAndSendChanges();
        return "Sold "+count+"   +"+total+" G";
    }
}
