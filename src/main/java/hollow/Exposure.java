package hollow;

import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.passive.*;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

@Mod.EventBusSubscriber(modid="projecthollow")
final public class Exposure {
    static int role(EntityLivingBase e){
        if(!(e instanceof EntityLiving)||e instanceof Ethereal||!e.isNonBoss()||e.hasCustomName()
            ||e.isRiding()||e.isBeingRidden()||e instanceof EntityTameable&&((EntityTameable)e).isTamed()
            ||e instanceof AbstractHorse&&((AbstractHorse)e).isTame())return -1;
        String id=String.valueOf(EntityList.getKey(e));
        if(Arrays.asList(HollowConfig.protectedEntities).contains(id))return -1;
        for(String rule:HollowConfig.mappings)if(rule.startsWith(id+"=")&&rule.length()==id.length()+2){
            int k=rule.charAt(id.length()+1)-'0';
            if(k>=0&&k<=4)return k;
        }
        return -1;
    }
    static NBTTagCompound data(EntityLivingBase e){
        NBTTagCompound tag=e.getEntityData();
        if(e instanceof EntityPlayer){
            if(!tag.hasKey(EntityPlayer.PERSISTED_NBT_TAG))tag.setTag(EntityPlayer.PERSISTED_NBT_TAG,new NBTTagCompound());
            tag=tag.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        }
        if(!tag.hasKey("HollowBiology")){
            NBTTagCompound b=new NBTTagCompound();
            int min=MathHelper.clamp(HollowConfig.toleranceMin,1,1000000);
            b.setInteger("tolerance",min+e.getRNG().nextInt(1+MathHelper.clamp(HollowConfig.toleranceMax,min,1000000)-min));
            tag.setTag("HollowBiology",b);
        }
        return tag.getCompoundTag("HollowBiology");
    }
    @SubscribeEvent public static void living(LivingEvent.LivingUpdateEvent event){
        EntityLivingBase e=event.getEntityLiving();
        if(e.world.isRemote||e.dimension!=0||!e.isEntityAlive()||e.ticksExisted%20!=0)return;
        boolean player=e instanceof EntityPlayer;
        if(player&&((EntityPlayer)e).isSpectator()||!player&&role(e)<0)return;
        NBTTagCompound b=data(e);
        HollowManager m=HollowManager.get((net.minecraft.world.WorldServer)e.world);
        Hollow h=Corruption.owner(m.sorted,e.getPosition());
        if(h==null)return;
        double concentration=.5+Math.min(2,(double)h.epc/h.limit)+Math.min(1,h.rate/100000.);
        int tolerance=b.getInteger("tolerance");
        double amount=Math.min(tolerance,b.getDouble("dose")+Math.max(0,HollowConfig.exposure)*concentration*120/tolerance);
        b.setDouble("dose",amount);
        if(player){
            if(amount>=tolerance*HollowConfig.playerThreshold&&HollowConfig.effectTicks>0){
                e.addPotionEffect(new PotionEffect(MobEffects.WEAKNESS,HollowConfig.effectTicks));
                if(amount>=tolerance)e.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS,HollowConfig.effectTicks));
            }
        }else if(amount>=tolerance && m.population.convert(h,e,role(e)))e.setDead();
    }
}
