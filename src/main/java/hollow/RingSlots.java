package hollow;

import net.minecraft.inventory.*;
import net.minecraft.entity.player.EntityPlayer;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;


/** Six ordinary window-zero slots. PlayerPersisted travels with the vanilla player save and respawn. */
public final class RingSlots {
    public static final int PER_HAND=3, COUNT=2*PER_HAND;
    static final String KEY="AscensionRingsV2",LEGACY="AscensionRings";
    // Move only retained stacks. The legacy compound doubles as an inactive return queue.
    static void migrate(NBTTagCompound root){
        if(!root.hasKey(LEGACY)||root.hasKey(KEY))return;
        NBTTagCompound old=root.getCompoundTag(LEGACY),bag=new NBTTagCompound();
        for(int i=0;i<COUNT;i++){
            String k="slot"+(i<PER_HAND?i:i+2);
            if(old.hasKey(k)){
                bag.setTag("slot"+i,old.getCompoundTag(k));
                old.removeTag(k);
            }
        }
        root.setTag(KEY,bag);
        if(old.isEmpty())root.removeTag(LEGACY);
    }
    static boolean returnOverflow(EntityPlayerMP p){
        NBTTagCompound root=PlayerStats.persistent(p);
        if(!root.hasKey(LEGACY)||p.openContainer!=p.inventoryContainer||p.isSpectator())return false;
        migrate(root);
        NBTTagCompound old=root.getCompoundTag(LEGACY);
        boolean changed=false;
        for(int i=0;i<10;i++){
            String k="slot"+i;
            if(!old.hasKey(k))continue;
            int free=p.inventory.getFirstEmptyStack();
            if(free<0)break;
            ItemStack s=new ItemStack(old.getCompoundTag(k));
            if(!(s.getItem() instanceof Artifacts.Ring)||s.getCount()!=1)continue;
            old.removeTag(k);
            p.inventory.setInventorySlotContents(free,s);
            changed=true;
        }
        if(old.isEmpty())root.removeTag(LEGACY);
        if(changed){
            p.inventory.markDirty();
            p.inventoryContainer.detectAndSendChanges();
        }
        return changed;
    }
    public static final class Socket extends Slot {
        public final int index;
        private final EntityPlayer owner;
        Socket(InventoryBasic bag,int index,EntityPlayer player){
            super(bag,index,184+22*(index/PER_HAND),37+22*(index%PER_HAND));
            this.index=index;owner=player;
        }
        public int getSlotStackLimit(){return 1;}
        public boolean isItemValid(ItemStack s){
            if(!(s.getItem() instanceof Artifacts.Ring)||s.getCount()!=1)return false;
            if(!(owner instanceof EntityPlayerMP))return true;
            EntityPlayerMP p=(EntityPlayerMP)owner;
            if(!p.isEntityAlive()||p.isSpectator()||!PlayerSystem.load(p).awake)return false;
            NBTTagCompound tag=Artifacts.read(s);
            return tag==null||((Artifacts.Ring)s.getItem()).def.validRoll(tag);
        }
    }
    public static void attach(EntityPlayer player){
        Container c=player.inventoryContainer;
        for(Slot slot:c.inventorySlots)if(slot instanceof Socket)return;
        InventoryBasic bag=new InventoryBasic("Artifacts",true,COUNT);
        if(player instanceof EntityPlayerMP){
            EntityPlayerMP p=(EntityPlayerMP)player;
            NBTTagCompound root=PlayerStats.persistent(p);
            migrate(root);
            NBTTagCompound tags=root.getCompoundTag(KEY);
            for(int i=0;i<COUNT;i++)if(tags.hasKey("slot"+i))
                bag.setInventorySlotContents(i,new ItemStack(tags.getCompoundTag("slot"+i)));
            bag.addInventoryChangeListener(inv->{
                NBTTagCompound saved=new NBTTagCompound();
                for(int i=0;i<COUNT;i++){
                    ItemStack stack=inv.getStackInSlot(i);
                    if(stack.isEmpty())continue;
                    if(Artifacts.read(stack)==null&&stack.getItem() instanceof Artifacts.Ring)
                        stack.setTagInfo("AscensionArtifact",((Artifacts.Ring)stack.getItem()).def.roll(p.world.rand,false));
                    saved.setTag("slot"+i,stack.serializeNBT());
                }
                NBTTagCompound live=PlayerStats.persistent(p);
                if(saved.equals(live.getCompoundTag(KEY)))return;
                live.setTag(KEY,saved);
                SystemProfile profile=PlayerSystem.load(p);
                profile.revision++;
                PlayerSystem.publish(p,profile,false);
            });
        }
        for(int i=0;i<COUNT;i++){
            Socket s=new Socket(bag,i,player);
            s.slotNumber=c.inventorySlots.size();
            c.inventorySlots.add(s);c.inventoryItemStacks.add(ItemStack.EMPTY);
        }
    }
    static void refresh(EntityPlayerMP p,Attributes a,NBTTagCompound view){
        NBTTagCompound root=PlayerStats.persistent(p);
        migrate(root);
        view.setInteger("waiting",root.getCompoundTag(LEGACY).getSize());
        NBTTagCompound bag=root.getCompoundTag(KEY);
        for(int i=0;i<COUNT;i++){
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
