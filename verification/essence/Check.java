package hollow;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
public class Check {
 static void check(boolean b){if(!b)throw new AssertionError("Essence");}
 public static void init(EntityPlayerMP p){
    SystemProfile data=PlayerSystem.load(p);data.awaken();PlayerSystem.publish(p,data,false);
    check(Gold.credit(p,4000000000L)&&!Gold.credit(p,Long.MAX_VALUE)&&!Gold.spend(p,4000000001L));
    check(MonsterXP.completeGate(p,"F"));
    check(PlayerSystem.load(p).level==3);
    ItemStack s=Stones.roll("SSS+",true,"The Unyielding King",p.getRNG());
    check(!s.isEmpty()&&Stones.engraving(new ItemStack(s.serializeNBT())).equals("The Unyielding King"));
    s.setCount(12);p.inventory.setInventorySlotContents(0,s);
    p.inventory.setInventorySlotContents(1, new ItemStack(Stones.items[0],23));
    Shop.Quote q=new Shop.Quote();q.stacks[0]=s.copy();
    check(Shop.sell(p,q,0,13).startsWith("Stack"));
    q.stacks[0].setCount(3);check(Shop.sell(p,q,0,1).startsWith("Stack"));
    check(Gold.balance(p)==4000000000L&&s.getCount()==12);
    for(String id:EssenceAudio.ids())check(SoundEvent.REGISTRY.containsKey(new ResourceLocation("projecthollow","essence."+id)));
    check(EssenceAudio.play(p,"ashjaw_detect")&&!EssenceAudio.play(p,"ashjaw_detect"));
    System.out.println("ESSENCE PASS invalid sales, progression, boss NBT, registration and sound dispatch");
 }
 public static void persist(EntityPlayerMP p){
    check(Gold.balance(p)==4075000000L&&p.inventory.getStackInSlot(0).getCount()==6);
    p.getServer().getPlayerList().saveAllPlayerData();
    p.world.getSaveHandler().getPlayerNBTManager().readPlayerData(p);
    check(Gold.balance(p)==4075000000L);
    System.out.println("ESSENCE PASS sale, replay protection and disk reload");
    p.onKillCommand();
 }
}
