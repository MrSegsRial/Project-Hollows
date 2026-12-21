package hollow;
import net.minecraft.entity.*;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.*;
import net.minecraft.world.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.item.ItemStack;
import net.minecraft.init.*;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import java.util.*;

public class AscProbe {
 static void ok(boolean flag,String id){if(!flag)throw new AssertionError(id);}
 static boolean blocked(EntityPlayerMP p,EntityLivingBase m){
    LivingAttackEvent a=new LivingAttackEvent(p,DamageSource.causeMobDamage(m),1000000);
    net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(a);
    return a.isCanceled();
 }
 static class Duelist extends HighEthereal{
    Duelist(World w){super(w,false);AnnazaContract.install(plan);}
    protected String choose(EntityLivingBase t,CombatPlan.Phase phase){return "";}
    protected Vec3d attachment(String socket,int age){return getPositionVector();}
    protected void frame(CombatPlan.Strike move,int age,EntityLivingBase t){}
    public Parry.Cue cue(){return Parry.Cue.RED;}
 }
 public static void run(WorldServer w){
    w.getGameRules().setOrCreateGameRule("doMobSpawning","false");
    HollowManager m=HollowManager.get(w);m.random.setSeed(51);
    for(int x=-5;x<=10;x++)for(int z=-5;z<=6;z++)w.getChunk(x,z);
    for(int x=-10;x<=120;x++)for(int z=-6;z<=52;z++){
        w.setBlockState(new BlockPos(x,3,z),Blocks.GRASS.getDefaultState(),18);
        for(int y=4;y<9;y++)w.setBlockState(new BlockPos(x,y,z),Blocks.AIR.getDefaultState(),18);
    }
    for(EtherVariant v:EtherVariant.values()){
        if(v==EtherVariant.BLACK_DEATH)continue;
        int x=m.all.size()*20;
        Hollow h=new Hollow(v,x,4,45,100000,m.random);h.radius=9;m.all.put(h.id,h);m.changed();
        EntityCow c=new EntityCow(w);c.setPosition(x+.5,4,45.5);w.spawnEntity(c);
        Exposure.data(c).setDouble("dose",999999);
        Exposure.living(new net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent(c));
        ok(c.isDead&&m.population.group(h).live.size()==1,"convert "+v);
        m.population.group(h).next=0;
    }
    for(int i=0;i<8;i++)m.population.tick();
    for(Hollow h:m.sorted){
        int live=m.population.group(h).live.size();
        System.out.println("PROBE "+h.variant+" converted and population "+live);ok(live>1,"natural");
    }
    Ethereal[] mobs=new Ethereal[30];
    EntityCow target=new EntityCow(w);target.setPosition(0,4,15);target.setNoAI(true);
    for(int i=0;i<30;i++){
        Ethereal e=new Ethereal(w);e.select(i);mobs[i]=e;
        e.setPosition(i*3,4,0);e.onGround=true;e.nextRay=5000;
        ok(w.spawnEntity(e),e.id());ok(e.core()!=null,e.id());
        e.setAttackTarget(target);
        if(i%5==3)e.play("charge");
        else if(i%5==4){e.setNoGravity(true);e.play("flight");}
        else if(i>=10)e.moves.begin(e,10);
    }
    EntityTippedArrow arrow=new EntityTippedArrow(w);arrow.setPosition(-3,7,0);arrow.motionZ=1;w.spawnEntity(arrow);
    Dilation.activate(target,100,20,.15,7,Dilation.Stack.STRONGEST);
    Dilation.activate(target,100,20,.5,7,Dilation.Stack.STRONGEST);
    Dilation.Controller controller=Dilation.worlds.get(w);
    long start=System.nanoTime();
    for(int i=0;i<20;i++){
        controller.start(w);
        for(Ethereal e:mobs)w.updateEntityWithOptionalForce(e,true);
        w.updateEntityWithOptionalForce(arrow,true);controller.gate.release();
    }
    System.out.println("PROBE mixed 20 passes ns "+(System.nanoTime()-start));
    for(Ethereal e:mobs)ok(e.ticksExisted==3,e.id()+" clock "+e.ticksExisted);
    ok(arrow.ticksExisted==3,"arrow");
    controller.start(w);
    for(Ethereal e:mobs){
        w.updateEntityWithOptionalForce(e,true);ok(e.ticksExisted==4,e.id()+" resume");
        if(e.role()==3){
            double x=e.posX,z=e.posZ;w.updateEntityWithOptionalForce(e,true);
            ok(Math.abs(Math.hypot(e.posX-x,e.posZ-z)*20-e.speed())<.001,e.id()+" speed");
        }
    }
    System.out.println("PROBE all cores, overlapping clocks, charge speeds, resume pass");
    for(int i:new int[]{15,16,17,18,19,20,21,22,23,24,25,26,27,28,29}){
        Ethereal actor=mobs[i];
        EntityCow victim=new EntityCow(w);
        victim.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(500);
        victim.setHealth(500);
        actor.setPosition(3*i,4,0);actor.rotationYaw=0;
        victim.setPosition(3*i,4,2);actor.setAttackTarget(victim);
        String[][] choices=i<20?Signature.sonic:i<25?Signature.organic:Signature.ice;
        List<String> clips=new ArrayList<>(Arrays.asList(choices[i%5]));
        clips.add(i<20?"sustained":i<25?"discharge":"glacial_discharge");
        for(String clip:clips){
            actor.play(clip);victim.hurtResistantTime=0;
            int hits=0;
            for(int at:actor.species().clips.get(clip).impact_ticks){
                actor.start=actor.ticksExisted-at;
                float hp=victim.getHealth();actor.updateAITasks();
                ok(hp>victim.getHealth(),actor.id()+" "+clip+" "+at);
                hits++;
            }
            System.out.println("CONTACT "+actor.id()+" "+clip+" "+hits);
        }
    }
    target.setPosition(0,4,20);
    ok(Blink.behind(mobs[10],target),"blink");
    for(int x=-4;x<=4;x++)for(int z=16;z<=24;z++)for(int y=4;y<=9;y++)
        w.setBlockState(new BlockPos(x,y,z),Blocks.STONE.getDefaultState(),18);
    ok(!Blink.behind(mobs[10],target),"wall");
    System.out.println("PROBE clear and blocked blink pass");
    FakePlayer p=new FakePlayer(w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"Tester"));
    p.setLocationAndAngles(0,4,-2,0,0);p.setHeldItem(EnumHand.MAIN_HAND,new ItemStack(Items.IRON_SWORD));
    Parry.begin(p);Parry state=Parry.states.get(p);
    Ethereal e=mobs[27];e.setPosition(0,4,0);e.play("edge_flurry");e.start=e.ticksExisted-10;
    ok(blocked(p,e)&&e.action.equals("edge_flurry"),"parry");
    ok(!blocked(p,e),"repeat");Parry.begin(p);ok(!Parry.guarding(p),"recovery");
    state.ready=0;Parry.begin(p);ok(blocked(p,e),"second");
    state.ready=0;Parry.begin(p);p.rotationYaw=180;ok(!blocked(p,e),"rear");p.rotationYaw=0;
    Duelist boss=new Duelist(w);boss.setPosition(0,4,0);ok(!blocked(p,boss),"red");
    Dash d=new Dash();d.age=4;d.moved=d.active=true;d.lock=50;Dash.states.put(p,d);
    ok(blocked(p,boss)&&d.lock==50,"fatal dodge");
    d.age=5;ok(!blocked(p,boss),"late dodge");
    System.out.println("PROBE sequential, rear, red, fatal evasion and cooldown pass");
 }
}
