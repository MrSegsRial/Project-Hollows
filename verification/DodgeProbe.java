package hollow;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.*;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.init.Blocks;
import java.util.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public class DodgeProbe {
 static WorldServer w;
 static int age;
 static long time,start,cost;
 static EntityCow source;
 static List<Entity> test=new ArrayList<>();
 static void spawn(Entity e,int i){
    e.setLocationAndAngles(6*i,4,0,0,0);w.spawnEntity(e);test.add(e);
 }
 public static void run(WorldServer world){
   w=world;
   w.getGameRules().setOrCreateGameRule("doMobSpawning","false");
   for(int x=-3;x<10;x++)for(int z=-3;z<5;z++)w.getChunk(x,z);
   for(int x=-3;x<70;x++)for(int z=-2;z<40;z++){
     w.setBlockState(new BlockPos(x,3,z),Blocks.GRASS.getDefaultState(),18);
     for(int y=4;y<10;y++)w.setBlockState(new BlockPos(x,y,z),Blocks.AIR.getDefaultState(),18);
   }
   source=new EntityCow(w);source.setNoAI(true);source.setPosition(0,4,32);w.spawnEntity(source);
   for(int i=0;i<10;i++){
     Ethereal m=new Ethereal(w);m.select(i);spawn(m,i);
     m.setAttackTarget(source);m.nextRay=999;
     if(i%5==3)m.play("charge");
     if(i%5==4){m.setNoGravity(true);m.play("flight");}
   }
   EntityTippedArrow arrow=new EntityTippedArrow(w);
   spawn(arrow,10);arrow.setPosition(60,8,0);arrow.motionZ=1;
   EntityCow other=new EntityCow(w);other.setNoAI(true);spawn(other,20);
   time=w.getTotalWorldTime();
   Dilation.Gate gate=new Dilation.Gate();
   for(int j=0;j<2;j++){
     net.minecraftforge.common.util.FakePlayer p=new net.minecraftforge.common.util.FakePlayer(w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"Probe"+j));
     gate.hold(p);
     if(p.updateBlocked||Dilation.category(p)!=0)throw new AssertionError("player slowed");
     Dash d=new Dash();
     Dash.states.put(p,d);
     d.active=d.moved=true;d.age=2;
     for(net.minecraft.util.DamageSource damage:new net.minecraft.util.DamageSource[]{net.minecraft.util.DamageSource.STARVE,net.minecraft.util.DamageSource.MAGIC,net.minecraft.util.DamageSource.FALL}){
       net.minecraftforge.event.entity.living.LivingAttackEvent attack=new net.minecraftforge.event.entity.living.LivingAttackEvent(p,damage,2);
       Dash.attack(attack);
       if(attack.isCanceled())throw new AssertionError("persistent immunity");
     }
     System.out.println("EXEMPT "+j+" pass");
   }
   Dilation.activate(source,100,20,.15,7,Dilation.Stack.STRONGEST);
   Dilation.activate(source,100,20,.5,7,Dilation.Stack.STRONGEST);
 }
 @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.HIGHEST)
 public static void before(TickEvent.WorldTickEvent t){
   if(t.world==w&&t.phase==TickEvent.Phase.START)start=System.nanoTime();
 }
 @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
 public static void end(TickEvent.WorldTickEvent t){
   if(t.world!=w)return;
   if(t.phase==TickEvent.Phase.START){cost+=System.nanoTime()-start;return;}
   age++;
   if(age==20||age==21){
     System.out.println("FIELD "+age+" world "+(w.getTotalWorldTime()-time)+" source "+source.ticksExisted+" startNs "+cost);
     for(Entity e:test)System.out.println("OBS "+(e instanceof Ethereal?((Ethereal)e).id()+" "+((Ethereal)e).action:e.getName())+" "+e.ticksExisted+" "+e.posZ+" "+e.updateBlocked);
   }
 }
}
