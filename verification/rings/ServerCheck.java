package hollow;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
public class ServerCheck {
    static NBTTagCompound expected;
    static double strength,vitality;
    static void require(boolean ok){if(!ok)throw new AssertionError("Ring check");}
    public static void fill(EntityPlayerMP p){
        SystemProfile data=PlayerSystem.load(p);
        data.awaken();PlayerSystem.publish(p,data,false);
        p.inventory.clear();
        int hand=p.inventory.currentItem;
        java.util.Random rng=new java.util.Random(52);
        Attributes a=PlayerStats.of(p);
        strength=a.get("STR");vitality=a.get("VIT");
        ItemStack first=Artifacts.create("artifact_bloodthirst",rng,false);
        p.inventory.setInventorySlotContents(hand,first);
        first.setCount(2);
        require(!RingSlots.move(p,0,hand,data.revision));
        first.setCount(1);
        for(int i=0;i<6;i++){
            ItemStack s=i<2?first.copy():Artifacts.create(new java.util.ArrayList<>(Artifacts.all()).get(110+i*3).def.id,rng,i==5);
            p.inventory.setInventorySlotContents(hand,s);
            NBTTagCompound n=Artifacts.read(s);
            strength+=delta(n,"STR");vitality+=delta(n,"VIT");
            long rev=PlayerSystem.load(p).revision;
            require(RingSlots.move(p,i,hand,rev));
            require(p.getHeldItemMainhand().isEmpty()&&!RingSlots.move(p,i,-1,rev));
            require(a.get("STR")==strength&&a.get("VIT")==vitality);
        }
        expected=PlayerStats.persistent(p).getCompoundTag(RingSlots.KEY).copy();
        for(int i=0;i<36;i++)p.inventory.setInventorySlotContents(i,first.copy());
        require(!RingSlots.move(p,0,-1,PlayerSystem.load(p).revision));
        NBTTagCompound root=PlayerStats.persistent(p),old=new NBTTagCompound();
        for(int i=0;i<6;i++)old.setTag("slot"+(i<3?i:i+2),expected.getCompoundTag("slot"+i).copy());
        for(int i:new int[]{3,4,8,9})old.setTag("slot"+i,first.serializeNBT());
        root.removeTag(RingSlots.KEY);root.setTag(RingSlots.LEGACY,old);
        require(!RingSlots.returnOverflow(p)&&old.getSize()==4);
        require(expected.equals(root.getCompoundTag(RingSlots.KEY)));
        p.inventory.setInventorySlotContents(0,ItemStack.EMPTY);
        require(RingSlots.returnOverflow(p)&&old.getSize()==3);
        p.inventory.clear();
        require(RingSlots.returnOverflow(p)&&!RingSlots.returnOverflow(p));
        require(!root.hasKey(RingSlots.LEGACY)&&p.inventory.getFirstEmptyStack()==3);
        System.out.println("RINGS PASS ten to six migration and partial returns");
        p.inventory.clear();p.inventoryContainer.detectAndSendChanges();
        p.getServer().getPlayerList().saveAllPlayerData();
        NBTTagCompound disk=p.world.getSaveHandler().getPlayerNBTManager().readPlayerData(p);
        require(disk.getCompoundTag("ForgeData").getCompoundTag("PlayerPersisted").getCompoundTag(RingSlots.KEY).equals(expected));
        System.out.println("RINGS PASS equip, stacking, full, replay, save and reload");
    }
    static int delta(NBTTagCompound n,String id){
        return id.equals(n.getString("bonus"))?n.getInteger("value"):id.equals(n.getString("cost"))?-n.getInteger("penalty"):0;
    }
    public static void respawn(EntityPlayerMP p){
        require(expected!=null&&PlayerStats.persistent(p).getCompoundTag(RingSlots.KEY).equals(expected));
        require(PlayerStats.of(p).get("STR")==strength&&PlayerStats.of(p).get("VIT")==vitality);
        System.out.println("RINGS PASS death");
    }
    public static void removed(EntityPlayerMP p){
        require(p.inventory.getStackInSlot(0).serializeNBT().equals(expected.getCompoundTag("slot0")));
        require(!RingSlots.move(p,0,-1,PlayerSystem.load(p).revision));
        require(p.inventory.getStackInSlot(1).isEmpty());
        System.out.println("RINGS PASS unequip, exact stack, no duplicate");
    }
}
