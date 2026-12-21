package hollow;
import java.util.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod.EventBusSubscriber(modid="projecthollow")
public class DepthProbe {
 static Dungeon.Run r;
 static boolean restored;
 static int t,step,age,round;
 static int rings(EntityPlayerMP p){return PlayerStats.persistent(p).getCompoundTag(RingSlots.KEY).getSize();}
 static void log(String s){System.out.println("DEPTH "+s);}
 @SubscribeEvent public static void safe(net.minecraftforge.event.entity.living.LivingDamageEvent e){
    if(e.getEntityLiving() instanceof EntityPlayerMP&&e.getSource()!=DamageSource.OUT_OF_WORLD)e.setCanceled(true);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
    if(e.phase!=TickEvent.Phase.START)return;
    net.minecraft.server.MinecraftServer s=FMLCommonHandler.instance().getMinecraftServerInstance();
    List<EntityPlayerMP> ps=new ArrayList<>(s.getPlayerList().getPlayers());
    if(ps.size()!=2||round>=2)return;
    WorldServer w=s.getWorld(0);
    if(t==0){
        w.getGameRules().setOrCreateGameRule("doDaylightCycle","false");w.setWorldTime(6000);
        restored=rings(ps.get(0))==6;
        for(EntityPlayerMP p:ps){
            if(restored){
                log("RESTORE "+p.getName()+" "+rings(p)+" STR="+PlayerStats.of(p).get("STR")+" slots="+p.inventoryContainer.inventorySlots.size());
                continue;
            }
            SystemProfile profile=PlayerSystem.load(p);profile.awaken();PlayerSystem.publish(p,profile,false);
            Random rng=new Random(84);
            for(int i=0;i<6;i++)p.inventory.setInventorySlotContents(i,Artifacts.create(new ArrayList<>(Artifacts.all()).get(i*12).def.id,rng,i==5));
            p.inventoryContainer.detectAndSendChanges();
        }
    }
    if(restored&&t==0)t=205;
    t++;
    if(t<=225){
        if(t%10==0)for(EntityPlayerMP p:ps)log(t+" "+p.getName()+" rings="+rings(p)+" STR="+PlayerStats.of(p).get("STR")+" rev="+PlayerSystem.load(p).revision);
        if(t==180)ps.get(0).onKillCommand();
        return;
    }
    if(r==null){
        r=Portal.create(w,new BlockPos((restored?280:100)+round*60,4,110),2,round==0);
        for(int i=0;i<2;i++)ps.get(i).connection.setPlayerLocation((restored?280.5:100.5)+round*60+i,4,107.5,0,0);
        log("created "+r);return;
    }
    if(!r.built){
        for(EntityPlayerMP p:ps)if(p.dimension==0)Portal.travel(p,r.id,false);
        if(t%40==0)log("build "+r.cursor+" "+r);
        return;
    }
    if(step>=r.layout.nodes.size()){
        if(++age==25){
            for(EntityPlayerMP p:ps){
                log("exit from "+p.dimension+" rings="+rings(p));
                Portal.travel(p,r.id,true);
                log("return "+p.dimension+" "+p.getPosition()+" rings="+rings(p));
            }
            round++;r=null;step=age=0;
            if(round==2)log("DONE");
        }
        return;
    }
    int index=step<r.layout.end?step:step==r.layout.nodes.size()-1?r.layout.end:step+1;
    Layout.Node n=r.layout.nodes.get(index);
    WorldServer dungeon=s.getWorld(88);
    BlockPos center=r.at(n.x,n.z).up(n.y);
    if(age==0){
        for(int i=0;i<2;i++){
            EntityPlayerMP p=ps.get(i);
            p.connection.setPlayerLocation(center.getX()+i*2-1.5,center.getY(),center.getZ()-(n.role==Layout.Role.BOSS?7.5:3.5),i==0?-17:13,6);
            log("visit "+step+" "+n.style+" "+p.dimension+" rings="+rings(p));
        }
    }
    if(age==1)for(EntityPlayerMP p:ps)p.sendMessage(new TextComponentString("SHOT room"+round+"-"+step+"-"+n.style));
    if(age>=60&&age%15==0){
        for(UUID id:new HashSet<>(r.active)){
            Raider mob=(Raider)dungeon.getEntityFromUuid(id);
            if(mob==null)continue;
            mob.attackEntityFrom(DamageSource.causePlayerDamage(ps.get(0)),6);
            mob.hurtResistantTime=0;mob.attackEntityFrom(DamageSource.causePlayerDamage(ps.get(1)),10000);
        }
        log("fight "+r);
    }
    if(age==69&&n.role==Layout.Role.BOSS){
        for(EntityItem item:dungeon.getEntitiesWithinAABB(EntityItem.class,new AxisAlignedBB(center).grow(16))){
            log("drop "+item.getItem());item.setNoPickupDelay();item.onCollideWithPlayer(ps.get(0));log("pickup "+item.isDead);
        }
    }
    if(++age>78&&(n.cleared||n.enemies.isEmpty())){age=0;step++;}
 }
}
