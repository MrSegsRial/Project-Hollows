package hollow;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
@Mod.EventBusSubscriber(modid="projecthollow")
public class AgeProbe{
 static int t;
 static Dungeon.Run run;
 @SubscribeEvent public static void safe(net.minecraftforge.event.entity.living.LivingDamageEvent e){
    if(e.getEntityLiving() instanceof EntityPlayerMP)e.setCanceled(true);
 }
 @SubscribeEvent public static void tick(TickEvent.ServerTickEvent e){
    if(e.phase!=TickEvent.Phase.START)return;
    net.minecraft.server.MinecraftServer s=FMLCommonHandler.instance().getMinecraftServerInstance();
    List<EntityPlayerMP> ps=new ArrayList<>(s.getPlayerList().getPlayers());
    if(ps.size()!=2)return;
    int k=t++%650;
    if(t>1300)return;
    WorldServer w=s.getWorld(0);
    if(k==0){
        HollowManager m=Portal.manager(w);
        System.out.println("PROBE natural="+m.runs.size());
        run=m.runs.values().stream().filter(r->!r.built&&r.ash==(t>650)).findFirst().orElseGet(()->Portal.create(w,ps.get(0).getPosition().south(3),1,t>650));
        System.out.println("PROBE "+run);
        for(EntityPlayerMP p:ps){
            SystemProfile a=PlayerSystem.load(p);a.awaken();
            p.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG).setTag("HollowSystem",a.save());
            if(!p.getEntityData().hasKey(EntityPlayer.PERSISTED_NBT_TAG)){
                net.minecraft.nbt.NBTTagCompound n=new net.minecraft.nbt.NBTTagCompound();n.setTag("HollowSystem",a.save());p.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG,n);
            }
            BlockPos b=BlockPos.fromLong(run.gate);p.connection.setPlayerLocation(b.getX()+.5,b.getY(),b.getZ()-2.5,0,0);
        }
    }
    if(k==80||k==565)for(EntityPlayerMP p:ps){
        for(Portal g:p.world.getEntitiesWithinAABB(Portal.class,p.getEntityBoundingBox().grow(6)))if(g.id==run.id){
            g.processInitialInteract(p,EnumHand.MAIN_HAND);break;
        }
    }
    if(k==145||k==340||k==535)for(int i=0;i<2;i++)if(ps.get(i).dimension==88)ps.get(i).connection.setPlayerLocation(Dungeon.center(run.id)+i+.5,64,k==145?11:k==340?30:36,0,0);
    if(k%40==0)System.out.println("PROBE "+k+" "+run+" "+ps.get(0).dimension+" "+ps.get(1).dimension+" "+PlayerSystem.load(ps.get(0)).save()+" "+PlayerSystem.load(ps.get(1)).save());
    if(k==255||k==475){
        for(UUID id:new HashSet<>(run.active)){
            Raider r=(Raider)s.getWorld(88).getEntityFromUuid(id);
            if(r==null)continue;
            r.attackEntityFrom(DamageSource.causePlayerDamage(ps.get(0)),7);
            r.hurtResistantTime=0;
            r.attackEntityFrom(DamageSource.causePlayerDamage(ps.get(1)),10000);
        }
    }
    if(k==500)for(Entity a:s.getWorld(88).loadedEntityList)if(a instanceof net.minecraft.entity.item.EntityItem)System.out.println("PROBE loot "+a);
 }
}
