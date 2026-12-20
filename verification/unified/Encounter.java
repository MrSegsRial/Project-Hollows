package hollow;
import java.util.*;
import net.minecraft.entity.player.*;
import net.minecraft.world.*;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.event.entity.living.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public class Encounter {
 static Annaza boss,other;
 static EntityPlayerMP a,b;
 static int tick;
 static void move(EntityPlayerMP p,double x,double z){
    p.connection.setPlayerLocation(x,4,z,0,0);
 }
 static Annaza spawn(double x){
    Annaza m=new Annaza(a.world);
    m.setPosition(x,4,10);m.anchor=m.getPosition();m.setAttackTarget(b);
    a.world.spawnEntity(m);return m;
 }
 static void cue(Annaza m,double x,String id){
    m.setPositionAndUpdate(x,4,10);
    m.setAttackTarget(b);
    m.play(id);
 }
 @SubscribeEvent public static void log(LivingDamageEvent e){
    if(e.getEntityLiving() instanceof EntityPlayerMP && e.getSource().getTrueSource() instanceof Annaza){
        System.out.println("CONTACT "+e.getSource().getTrueSource().getEntityId()+" "+tick+" "+e.getEntityLiving().getName()+" "+e.getAmount());
        e.setCanceled(true);
    }
 }
 @SubscribeEvent public static void run(TickEvent.ServerTickEvent e){
    if(e.phase!=TickEvent.Phase.START)return;
    List<EntityPlayerMP> list=FMLCommonHandler.instance().getMinecraftServerInstance().getPlayerList().getPlayers();
    if(list.size()!=2)return;
    tick++;
    if(tick==20)for(EntityPlayerMP p:list)p.onKillCommand();
    if(tick==100){
        a=list.get(0);b=list.get(1);
        a.world.getGameRules().setOrCreateGameRule("doMobSpawning","false");
        a.getServerWorld().setWorldTime(16000);
        a.connection.setPlayerLocation(13,4,0,29,0);move(b,10,4);
    }
    if(tick==150){boss=spawn(8);b.setHeldItem(EnumHand.MAIN_HAND,new ItemStack(Items.DIAMOND_SWORD));}
    if(tick<=150)return;
    if(tick%10==0||tick>=372&&tick<=395||tick>=440&&tick<=450)System.out.println("CAST "+tick+" "+boss.currentAction()+" "+boss.localTick()+" "+boss.pose()+" "+boss.field.sites.size());
    switch(tick){
     case 155:cue(boss,8,"crimson_crescent");break;
     case 180:cue(boss,8,"hellfire_dominion");break;
     case 240:cue(boss,8,"twin_crimson");break;
     case 275:move(b,8,4);boss.setPositionAndUpdate(8,4,10);boss.escalate();break;
     case 342:cue(boss,8,"burning_judgement");break;
     case 355:cue(boss,8,"final_verdict");break;
     case 455:cue(boss,8,"hellfire_dominion");break;
     case 510:cue(boss,8,"phase_two_barrage");break;
     case 560:cue(boss,8,"crimson_crescent_ii");break;
     case 600:cue(boss,8,"hellfire_dominion");break;
     case 655:other=spawn(10);other.escalate();break;
     case 720:case 780:
        cue(boss,6,"hellfire_dominion");cue(other,10,"hellfire_dominion");break;
     case 840:other.setDead();cue(boss,8,"final_verdict");break;
     case 850:boss.play("recovery");break;
     case 860:cue(boss,8,"combat_idle");boss.attackEntityFrom(DamageSource.causePlayerDamage(a),100);break;
     case 865:boss.hurtResistantTime=0;boss.attackEntityFrom(DamageSource.causePlayerDamage(b),100);break;
     case 880:boss.play("recovery");boss.hurtResistantTime=0;boss.attackEntityFrom(DamageSource.causePlayerDamage(a),5000);break;
     case 900:
        MonsterXP.died(new LivingDropsEvent(boss,DamageSource.GENERIC,new ArrayList<>(),0,true));
        System.out.println("PAYOUT "+PlayerSystem.load(a).save()+" "+PlayerSystem.load(b).save());break;
    }
    if(tick>=370&&tick<395&&JudgeRig.bind(boss.localTick()+1)>0){
        Parry.states.remove(b);Parry.begin(b);
    }
 }
}
