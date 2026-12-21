package hollow;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.DamageSource;
import net.minecraft.item.ItemStack;
@Mod.EventBusSubscriber(modid="projecthollow")
public class LocalServer {
 static int stage,wait;
 static void kill(EntityPlayerMP p,EntityPlayerMP helper){
    EntityZombie z=new EntityZombie(p.world);z.setPosition(p.posX+2,p.posY,p.posZ);
    p.world.spawnEntity(z);
    if(helper!=null){z.attackEntityFrom(DamageSource.causePlayerDamage(helper),6);z.hurtResistantTime=0;}
    z.attackEntityFrom(DamageSource.causePlayerDamage(p),300);
 }
 @SubscribeEvent public static void run(TickEvent.ServerTickEvent e){
  if(!Boolean.getBoolean("probe")||e.phase!=TickEvent.Phase.END||stage>=3)return;
  net.minecraft.server.MinecraftServer s=FMLCommonHandler.instance().getMinecraftServerInstance();
  EntityPlayerMP a=s.getPlayerList().getPlayerByUsername("Alice"),b=s.getPlayerList().getPlayerByUsername("Bob");
  if(a==null||b==null||++wait<40)return;
  if(stage==0){
   if(Gold.balance(a)>0){
     System.out.println("LOCAL restart "+Gold.balance(a)+" "+Gold.balance(b));stage=3;return;
   }
   for(EntityPlayerMP p:new EntityPlayerMP[]{a,b}){
    SystemProfile d=PlayerSystem.load(p);d.awaken();PlayerSystem.publish(p,d,false);
    p.inventory.setInventorySlotContents(0,new ItemStack(Stones.items[0],5));
    Gold.credit(p,p==a?100:200);
   }
   kill(a,null);
   System.out.println("LOCAL solo "+PlayerSystem.load(a).level+" bystander "+PlayerSystem.load(b).level);
   stage=1;wait=0;
  }else if(stage==1){
   kill(a,b);
   System.out.println("LOCAL split "+PlayerSystem.load(a).xp+" "+PlayerSystem.load(b).xp);
   stage=2;wait=0;
  }else if(wait>=120){
   System.out.println("LOCAL balance "+Gold.balance(a)+" "+Gold.balance(b)+" stacks "+a.inventory.getStackInSlot(0).getCount()+" "+b.inventory.getStackInSlot(0).getCount());
   stage=3;
  }
 }
}
