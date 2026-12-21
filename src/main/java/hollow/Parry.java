package hollow;

import java.util.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.Vec3d;
import net.minecraft.init.SoundEvents;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.simpleimpl.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Parry implements IMessage,IMessageHandler<Parry,IMessage>{
    public enum Cue { BLUE,GOLD,RED }
    public interface Weapon { boolean canParry(EntityPlayer player,ItemStack held); }
    public interface Reaction {
        Cue cue();
        void deflected(EntityPlayerMP by);
    }
    public static void request(){ProjectHollow.channel.sendToServer(new Parry());}
    public void fromBytes(ByteBuf b){}
    public void toBytes(ByteBuf b){}
    public IMessage onMessage(Parry packet,MessageContext ctx){
        EntityPlayerMP p=ctx.getServerHandler().player;
        p.getServerWorld().addScheduledTask(()->begin(p));
        return null;
    }
    static final Map<EntityPlayerMP,Parry> states=new WeakHashMap<>();
    long until,ready,counter;
    UUID attacker;
    static boolean armed(EntityPlayer p){
        ItemStack held=p.getHeldItemMainhand();
        Item item=held.getItem();
        return item instanceof ItemSword||item instanceof Weapon&&((Weapon)item).canParry(p,held);
    }
    static boolean guarding(EntityPlayerMP p){
        Parry s=states.get(p);
        return s!=null&&p.getServer().getTickCounter()<s.until;
    }
    static void begin(EntityPlayerMP p){
        Dash d=Dash.states.get(p);
        if(!Dash.valid(p)||!armed(p)||d!=null&&d.active)return;
        Parry s=states.computeIfAbsent(p,k->new Parry());
        long now=p.getServer().getTickCounter();
        if(now<s.ready)return;
        if(p.isActiveItemStackBlocking())p.stopActiveHand();
        s.until=now+HollowConfig.parryWindow;
        s.ready=s.until+HollowConfig.failedCooldown;
        PacketDefense.send(p,1,HollowConfig.parryWindow+HollowConfig.failedCooldown,HollowConfig.parryWindow);
        p.swingArm(EnumHand.MAIN_HAND);
    }
    static boolean facing(double dot,double arc){
        return dot+1e-7>=Math.cos(Math.toRadians(arc*.5));
    }
    @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.LOW)
    public static void incoming(LivingAttackEvent event){
        if(!(event.getEntityLiving() instanceof EntityPlayerMP)||event.getAmount()<=0)return;
        EntityPlayerMP p=(EntityPlayerMP)event.getEntityLiving();
        if(!guarding(p)||!Dash.valid(p)||!armed(p))return;
        DamageSource src=event.getSource();
        Entity a=src.getTrueSource();
        if(!(a instanceof EntityLivingBase)||a!=src.getImmediateSource()||!src.getDamageType().equals("mob"))return;
        if(a instanceof Annaza?!((Annaza)a).parryable():a instanceof Reaction&&((Reaction)a).cue()!=Cue.GOLD)return;
        Vec3d dir=new Vec3d(a.posX-p.posX,0,a.posZ-p.posZ).normalize();
        if(!facing(dir.dotProduct(Vec3d.fromPitchYaw(0,p.rotationYaw)),HollowConfig.parryArc))return;
        event.setCanceled(true);
        Parry s=states.get(p);
        long now=p.getServer().getTickCounter();
        s.until=now;s.ready=now+HollowConfig.successRecovery;
        PacketDefense.send(p,1,HollowConfig.successRecovery,0);
        s.attacker=a.getUniqueID();s.counter=now+10;
        if(a instanceof Reaction)((Reaction)a).deflected(p);
        else ((EntityLivingBase)a).knockBack(p,.6f,-dir.x,-dir.z);
        clash(p,a);
    }
    static boolean front(EntityLivingBase a,Entity b){
        return facing(Vec3d.fromPitchYaw(0,a.rotationYaw).dotProduct(new Vec3d(b.posX-a.posX,0,b.posZ-a.posZ).normalize()),120);
    }
    static void clash(EntityPlayerMP p,Entity a){
        Vec3d dir=new Vec3d(a.posX-p.posX,0,a.posZ-p.posZ).normalize();
        p.getServerWorld().spawnParticle(EnumParticleTypes.CRIT,p.posX+dir.x,p.posY+1.25,p.posZ+dir.z,24,.16,.15,.16,.23);
        p.world.playSound(null,p.posX,p.posY,p.posZ,SoundEvents.ITEM_SHIELD_BLOCK,SoundCategory.PLAYERS,.72f,1.55f);
        p.world.playSound(null,p.posX,p.posY,p.posZ,SoundEvents.BLOCK_ANVIL_LAND,SoundCategory.PLAYERS,.18f,1.9f);
    }
    @SubscribeEvent public static void riposte(LivingHurtEvent e){
        Entity a=e.getSource().getImmediateSource();
        if(!(a instanceof EntityPlayerMP)||a.world.isRemote)return;
        Parry s=states.get(a);
        if(s!=null&&e.getEntityLiving().getUniqueID().equals(s.attacker)&&a.getServer().getTickCounter()<s.counter){
            e.setAmount(e.getAmount()*1.35f);s.attacker=null;
        }
    }
}
