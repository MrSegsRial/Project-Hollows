package hollow;

import com.google.common.collect.Multimap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.*;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.util.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class MoltenFist extends Item {
    public static final String RANK="SS+", ID="molten_fist";
    private static final String KEY="AscensionFurnace";
    public static final MoltenFist ITEM=new MoltenFist();
    private static final Map<EntityPlayer,Cast> casts=new WeakHashMap<>();
    private MoltenFist(){
        setRegistryName("projecthollow",ID);
        setTranslationKey("projecthollow."+ID);
        setMaxStackSize(1);
        setCreativeTab(CreativeTabs.COMBAT);
    }
    @SubscribeEvent public static void register(RegistryEvent.Register<Item> e){e.getRegistry().register(ITEM);}
    @Override public Multimap<String,AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot,ItemStack stack){
        Multimap<String,AttributeModifier> m=super.getAttributeModifiers(slot,stack);
        if(slot==EntityEquipmentSlot.MAINHAND){
            m.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),new AttributeModifier(ATTACK_DAMAGE_MODIFIER,"Molten Fist",37,0));
            m.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),new AttributeModifier(ATTACK_SPEED_MODIFIER,"Molten Fist",-1.6,0));
        }
        return m;
    }
    @Override public boolean shouldCauseReequipAnimation(ItemStack a,ItemStack b,boolean changed){
        return changed||a.getItem()!=b.getItem();
    }
    public static int heat(ItemStack stack,long now){
        NBTTagCompound n=stack.getSubCompound(KEY);
        return n==null?0:FurnaceClock.heat(n.getInteger("Heat"),now-n.getLong("Time"));
    }
    private static void store(ItemStack stack,long now,int heat){
        NBTTagCompound n=stack.getOrCreateSubCompound(KEY);
        n.setInteger("Heat",Math.min(100,Math.max(0,heat)));n.setLong("Time",now);
    }
    private static void warm(EntityPlayer p,int gain){
        ItemStack s=p.getHeldItemMainhand();
        long now=p.world.getTotalWorldTime();
        int h=heat(s,now);
        store(s,now,h+gain);
        if(h<60&&h+gain>=60){
            p.playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH,.6f,1.6f);
            p.sendStatusMessage(new TextComponentString("§6Meteor Impact ready"),true);
        }
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void contact(LivingDamageEvent e){
        DamageSource d=e.getSource();
        if(!(d.getTrueSource() instanceof EntityPlayerMP)||d.getImmediateSource()!=d.getTrueSource()
                ||!"player".equals(d.getDamageType())||d.isProjectile()||e.getAmount()<=0)return;
        EntityPlayerMP p=(EntityPlayerMP)d.getTrueSource();
        if(p.getHeldItemMainhand().getItem()!=ITEM||e.getEntityLiving()==p||p.isOnSameTeam(e.getEntityLiving()))return;
        long now=p.world.getTotalWorldTime();
        NBTTagCompound tag=p.getHeldItemMainhand().getOrCreateSubCompound(KEY);
        if(tag.hasKey("Punch")&&now-tag.getLong("Punch")<5&&now>=tag.getLong("Punch"))return;
        tag.setLong("Punch",now);
        warm(p,15);
        sparks((WorldServer)p.world,e.getEntityLiving().getPositionVector().add(0,.9,0),8);
    }
    private static NBTTagCompound timers(EntityPlayer p){
        NBTTagCompound data=p.getEntityData();
        String key=EntityPlayer.PERSISTED_NBT_TAG;
        if(!data.hasKey(key))data.setTag(key,new NBTTagCompound());
        return data.getCompoundTag(key);
    }
    @Override public ActionResult<ItemStack> onItemRightClick(World w,EntityPlayer p,EnumHand hand){
        ItemStack s=p.getHeldItem(hand);
        if(hand!=EnumHand.MAIN_HAND||p.isSpectator())return new ActionResult<>(EnumActionResult.FAIL,s);
        if(!w.isRemote){
            boolean meteor=p.isSneaking();
            long now=w.getTotalWorldTime();
            int h=heat(s,now);
            NBTTagCompound n=timers(p);
            String key=KEY+(meteor?"Meteor":"Barrage");
            long remaining=n.getLong(key)-now;
            String error=casts.containsKey(p)?"Casting":remaining>0?"Cooling down  "+((remaining+19)/20)+"s":
                    meteor&&h<60?"Need 60 heat":null;
            Vec3d target=null;
            if(meteor&&error==null){
                Vec3d eye=p.getPositionEyes(1);
                RayTraceResult ray=w.rayTraceBlocks(eye,eye.add(p.getLookVec().scale(16)),false,true,false);
                if(ray==null||ray.sideHit!=EnumFacing.UP)error="Aim at the ground within 16 blocks";
                else target=ray.hitVec.add(0,.1,0);
            }
            if(error!=null){
                p.sendStatusMessage(new TextComponentString("§c"+error),true);
                return new ActionResult<>(EnumActionResult.FAIL,s);
            }
            if(meteor)store(s,now,0);
            n.setLong(key,now+(meteor?240:100));
            NBTTagCompound fx=s.getOrCreateSubCompound("MoltenCast");
            fx.setLong("Start",now);
            fx.setInteger("Owner",p.getEntityId());
            fx.setBoolean("Meteor",meteor);
            fx.setInteger("Power",h);
            if(meteor){
                fx.setDouble("X",target.x);fx.setDouble("Y",target.y);fx.setDouble("Z",target.z);
            }
            casts.put(p,new Cast(s,p.dimension,target,h));
            if(net.minecraftforge.fml.common.Loader.isModLoaded("epicfight"))MoltenEpic.cast(p,meteor);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS,s);
    }
    private static class Cast {
        final ItemStack stack;
        final int dimension,heat;
        final Vec3d mark;
        int age;
        Cast(ItemStack s,int d,Vec3d m,int h){stack=s;dimension=d;mark=m;heat=h;}
    }
    private static void end(EntityPlayer p,Cast c){
        casts.remove(p);
        c.stack.removeSubCompound("MoltenCast");
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        EntityPlayer p=e.player;
        if(p.world.isRemote||e.phase!=TickEvent.Phase.END)return;
        Cast c=casts.get(p);
        if(c==null)return;
        if(!p.isEntityAlive()||p.isSpectator()||p.dimension!=c.dimension||p.getHeldItemMainhand()!=c.stack||c.stack.isEmpty()){
            end(p,c);return;
        }
        int t=c.age++;
        WorldServer w=(WorldServer)p.world;
        if(c.mark==null){
            if(t>=3&&t<=28&&(t-3)%5==0){
                Vec3d aim=p.getLookVec(),eye=p.getPositionEyes(1);
                Vec3d side=new Vec3d(aim.z,0,-aim.x).scale((t-3)%10==0?.34:-.34);
                p.swingArm(EnumHand.MAIN_HAND);
                sound(w,eye,SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,1.5f-t*.025f);
                for(int i=4;i<=12;i+=2){
                    Vec3d q=eye.add(aim.scale(i*.32)).add(side.scale(Math.sin(i*.26)));
                    if(w.rayTraceBlocks(eye,q)!=null)break;
                    sparks(w,q,1);
                }
                if((t-3)%10==0&&strike(p,p.getPositionVector(),4.1,14+c.heat*.12f,false))warm(p,10);
            }
            if(t>=31)end(p,c);
        }else{
            Vec3d q=c.mark;
            if(p.getDistanceSq(q.x,q.y,q.z)>400||!w.isBlockLoaded(new BlockPos(q))||
                    w.rayTraceBlocks(p.getPositionEyes(1),q)!=null){end(p,c);return;}
            if(t==0)sound(w,q,SoundEvents.ENTITY_BLAZE_SHOOT,.5f);
            double radius=3+c.heat*.02;
            if(t<20){

                sparks(w,q.add(0,9*(1-t*t/400.),0),12);
            }else{
                if(t==20){
                    p.swingArm(EnumHand.MAIN_HAND);
                    sound(w,q,SoundEvents.ENTITY_GENERIC_EXPLODE,.68f);
                    strike(p,q,radius,42+c.heat*.84f,true);
                    sparks(w,q,65);
                }

                if(t>=26)end(p,c);
            }
        }
    }
    private static boolean strike(EntityPlayer p,Vec3d center,double radius,float damage,boolean meteor){
        int hits=0;
        Vec3d eye=meteor?center.add(0,.4,0):p.getPositionEyes(1);
        for(EntityLivingBase mob:p.world.getEntitiesWithinAABB(EntityLivingBase.class,new AxisAlignedBB(
                center.x-radius,center.y-radius,center.z-radius,center.x+radius,center.y+radius,center.z+radius))){
            if(!(mob instanceof net.minecraft.entity.monster.IMob)||!mob.isEntityAlive()||p.isOnSameTeam(mob))continue;
            Vec3d point=mob.getPositionVector().add(0,mob.height*.5,0);
            Vec3d delta=point.subtract(eye);
            if(delta.length()>radius||!meteor&&delta.normalize().dotProduct(p.getLookVec())<.62||
                    p.world.rayTraceBlocks(eye,point)!=null)continue;
            if(mob.attackEntityFrom(new EntityDamageSource("molten",p),damage)){
                if(meteor)mob.setFire(5);
                sparks((WorldServer)p.world,point,8);
                if(++hits==12)break;
            }
        }
        return hits>0;
    }
    private static void sparks(WorldServer w,Vec3d q,int count){
        w.spawnParticle(EnumParticleTypes.FLAME,q.x,q.y,q.z,count,.11,.13,.11,count>20?.18:.035);
    }
    private static void sound(World w,Vec3d q,SoundEvent s,float pitch){
        w.playSound(null,q.x,q.y,q.z,s,SoundCategory.PLAYERS,.8f,pitch);
    }
}
