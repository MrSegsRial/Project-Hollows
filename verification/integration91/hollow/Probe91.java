package hollow;
import java.util.*;
import net.minecraft.entity.player.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod.EventBusSubscriber(modid="projecthollow")
public class Probe91 {
 static int t,age,step;
 static boolean reloaded;
 static Raider archer,king;
 static Dungeon.Run r;
 static void log(String s){System.out.println("CHECK91 "+s);}
 static int count(EntityPlayerMP p){return PlayerStats.persistent(p).getCompoundTag(RingSlots.KEY).getSize();}
 @SubscribeEvent public static void damage(net.minecraftforge.event.entity.living.LivingDamageEvent e){
    if(e.getEntityLiving() instanceof EntityPlayerMP&&e.getSource().getTrueSource() instanceof Raider){
        Raider a=(Raider)e.getSource().getTrueSource();
        log("hit "+a.spec.id+" "+a.action()+" "+a.age()+" d="+a.getDistance(e.getEntityLiving())+" hp="+e.getAmount());
    }
 }
 @SubscribeEvent public static void shot(net.minecraftforge.event.entity.EntityJoinWorldEvent e){
    if(!e.getWorld().isRemote&&e.getEntity() instanceof net.minecraft.entity.projectile.EntityArrow&&archer!=null)log("arrow "+archer.action()+" "+archer.age());
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
    if(e.phase!=TickEvent.Phase.START)return;
    net.minecraft.server.MinecraftServer s=FMLCommonHandler.instance().getMinecraftServerInstance();
    List<EntityPlayerMP> ps=new ArrayList<>(s.getPlayerList().getPlayers());
    if(ps.size()!=2||t>1600)return;
    ps.sort(Comparator.comparing(EntityPlayerMP::getName));
    WorldServer w=s.getWorld(0);t++;
    if(t==1&&count(ps.get(0))>0){
        for(EntityPlayerMP p:ps){
            int intact=0;
            for(int i=0;i<36;i++)if(p.inventory.getStackInSlot(i).getItem()==Items.STICK&&p.inventory.getStackInSlot(i).getCount()==i+1)intact++;
            log("restart "+p.getName()+" rings="+count(p)+" intact="+intact+" "+PlayerSystem.load(p).save());
        }
        WorldServer dw=s.getWorld(88);
        for(Dungeon.Run saved:Portal.manager(w).runs.values())if(saved.stage==4){
            saved.resume();
            log("reloaded "+saved.id+" paid="+saved.paid);
            Loot.complete(saved,dw);
            for(Layout.Node node:saved.layout.nodes)if(node.rewarded){
                BlockPos q=saved.at(node.x,node.z).up(node.y).add(3,0,2);
                dw.getChunk(q);
                net.minecraft.tileentity.TileEntityChest chest=(net.minecraft.tileentity.TileEntityChest)dw.getTileEntity(q);
                log("reloaded "+q+" empty="+chest.getStackInSlot(0).isEmpty()+" "+chest.getStackInSlot(1)+" "+chest.getStackInSlot(2));
            }
        }
        reloaded=true;
        for(EntityPlayerMP p:ps)Portal.travel(p,Portal.current(p),true);
        return;
    }
    if(reloaded){
        if(t==5)for(EntityPlayerMP p:ps)p.connection.setPlayerLocation(100.5,4,100.5,0,0);
        if(t==10)r=Portal.create(w,new BlockPos(100,4,103),0,true);
        if(t<11)return;
        for(EntityPlayerMP p:ps)p.setHealth(p.getMaxHealth());
        if(!r.built){for(EntityPlayerMP p:ps)Portal.travel(p,r.id,false);return;}
        WorldServer dw=s.getWorld(88);
        Layout.Node n=r.layout.nodes.get(1);
        BlockPos pos=r.at(n.x,n.z).up(n.y);
        if(age==5)for(EntityPlayerMP p:ps)p.connection.setPlayerLocation(pos.getX()+.5,pos.getY(),pos.getZ()-4,0,0);
        if(age==50)for(EntityPlayerMP p:ps)p.connection.setPlayerLocation(pos.getX()+.5,64,.5,0,0);
        if(age%50==0&&age<=450)for(UUID id:r.active){
            Raider mob=(Raider)dw.getEntityFromUuid(id);
            if(mob!=null)log("pursuit "+age+" "+mob.spec.id+" z="+mob.posZ+" "+mob.mode+" "+mob.getHealth()+" "+id);
        }
        if(++age==451){log("CROSS DONE");t=2000;}
        return;
    }
    if(t==95&&(count(ps.get(0))<6||count(ps.get(1))<6)){t--;return;}
    if(t==1){
        w.getGameRules().setOrCreateGameRule("keepInventory","true");
        w.getGameRules().setOrCreateGameRule("doMobSpawning","false");
        w.setWorldTime(6000);
        for(EntityPlayerMP p:ps){
            SystemProfile a=PlayerSystem.load(p);a.awaken();PlayerSystem.publish(p,a,false);
            for(int i=0;i<6;i++)p.inventory.setInventorySlotContents(i,Artifacts.create("artifact_bloodthirst",w.rand,true));
        }
    }
    for(EntityPlayerMP p:ps){
        if(t==95)for(int i=0;i<36;i++)if(p.inventory.getStackInSlot(i).isEmpty())p.inventory.setInventorySlotContents(i,new ItemStack(Items.STICK,i+1));
        if(t==105||t==165)p.setGameType(GameType.CREATIVE);
        if(t==135||t==195)p.setGameType(GameType.SURVIVAL);
        if(t==230)p.onKillCommand();
        if(t%30==0&&t<320){
            int ok=0;
            for(int i=0;i<36;i++)if(p.inventory.getStackInSlot(i).getItem()==Items.STICK&&p.inventory.getStackInSlot(i).getCount()==i+1)ok++;
            log(t+" "+p.getName()+" "+count(p)+" rings "+ok+" intact "+p.inventoryContainer.inventorySlots.size()+" vanilla "+p.openContainer.getClass().getSimpleName());
        }
        if(p.isEntityAlive()&&t>260){p.setHealth(p.getMaxHealth());p.setAbsorptionAmount(0);}
    }
    if(t<300)return;
    if(t==300){
        for(int i=0;i<2;i++)ps.get(i).connection.setPlayerLocation(100.5+i*40,4,100.5,0,0);
        return;
    }
    if(t==325){
        archer=Roster.find("skeleton_archer").create(w);king=Roster.find("goblin_king").create(w);
        archer.setPosition(100.5,4,114.5);king.setPosition(140.5,4,132.5);
        w.spawnEntity(archer);w.spawnEntity(king);
        log("resistance "+king.getEntityAttribute(net.minecraft.entity.SharedMonsterAttributes.KNOCKBACK_RESISTANCE).getAttributeValue());
    }
    if(t>325&&t%10==0&&t<640)log(t+" "+king.mode+" "+king.action()+" "+king.age()+" dist="+king.getDistance(ps.get(1))+" bow="+archer.action()+" "+archer.age());
    if(t==490){
        double before=king.motionX;
        int resisted=0;
        for(int i=0;i<100;i++){
            king.motionX=king.motionZ=king.motionY=0;
            king.knockBack(ps.get(1),.5f,1,0);
            if(king.motionX==0)resisted++;
        }
        king.motionX=before;king.motionY=king.motionZ=0;
        log("resisted "+resisted+"/100");
    }
    if(t==530)ps.get(1).connection.setPlayerLocation(king.posX,4,king.posZ,0,0);
    if(t<640)return;
    if(t==640){
        king.setDead();archer.setDead();r=Portal.create(w,new BlockPos(100,4,103),0,false);
        for(EntityPlayerMP p:ps)p.connection.setPlayerLocation(100.5,4,100.5,0,0);
        return;
    }
    if(!r.built){for(EntityPlayerMP p:ps)Portal.travel(p,r.id,false);return;}
    WorldServer dw=s.getWorld(88);
    Layout.Node n=r.layout.nodes.get(step);
    BlockPos pos=r.at(n.x,n.z).up(n.y);
    if(age==0)for(EntityPlayerMP p:ps)p.connection.setPlayerLocation(pos.getX()+.5,pos.getY(),pos.getZ()-3,0,0);
    if(age>=45&&age%10==5)for(UUID id:new HashSet<>(r.active)){
        Raider m=(Raider)dw.getEntityFromUuid(id);if(m==null)continue;
        m.hurtResistantTime=0;m.attackEntityFrom(DamageSource.causePlayerDamage(ps.get(0)),4);
        m.hurtResistantTime=0;m.attackEntityFrom(DamageSource.causePlayerDamage(ps.get(1)),10000);
    }
    if(++age>=75&&(n.cleared||n.enemies.isEmpty())){
        if(n.rewarded){
            BlockPos q=pos.add(3,0,2);
            net.minecraft.tileentity.TileEntityChest c=(net.minecraft.tileentity.TileEntityChest)dw.getTileEntity(q);
            log("chest "+q+" "+c.getStackInSlot(0)+" "+c.getStackInSlot(1)+" "+c.getStackInSlot(2)+" "+Stones.engraving(c.getStackInSlot(2)));
            c.removeStackFromSlot(0);c.markDirty();Loot.reward(r,n,dw,pos);log("empty "+c.getStackInSlot(0).isEmpty());
        }
        if(step==r.layout.end){
            for(EntityPlayerMP p:ps)log("paid "+r.paid+" "+p.getName()+" "+PlayerSystem.load(p).save());
            Loot.complete(r,dw);log("DONE "+r);t=2000;
        }else{step++;age=0;}
    }
 }
}
