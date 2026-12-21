package hollow;

import java.util.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.simpleimpl.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public class Dash implements IMessage,IMessageHandler<Dash,IMessage> {
    int f,s;
    public Dash(){}
    public static void request(int forward,int right){
        Dash d=new Dash();
        d.f=forward; d.s=right;
        ProjectHollow.channel.sendToServer(d);
    }
    public void toBytes(ByteBuf b){b.writeByte(f);b.writeByte(s);}
    public void fromBytes(ByteBuf b){f=b.readByte();s=b.readByte();}
    public IMessage onMessage(Dash d,MessageContext ctx){
        EntityPlayerMP p=ctx.getServerHandler().player;
        p.getServerWorld().addScheduledTask(()->begin(p,d.f,d.s));
        return null;
    }

    static final Map<EntityPlayerMP,Dash> states=new WeakHashMap<>();
    int cooldown,age,duration,dimension;
    double x,z;
    boolean active,moved,perfect;
    static boolean valid(EntityPlayerMP p){
        return p.isEntityAlive()&&!p.isSpectator()&&!p.isRiding()&&!p.isPlayerSleeping()
            &&!p.isElytraFlying()&&p.openContainer==p.inventoryContainer;
    }
    static double angle(float yaw,int f,int s){
        return Math.toRadians(yaw)+Math.atan2(s,f);
    }
    static double progress(int t,int n){
        double u=(double)t/n;
        return u*u*(3-2*u);
    }
    static int remaining(EntityPlayerMP p){
        long end=PlayerStats.persistent(p).getLong("AscensionDashUntil");
        return (int)Math.min(60000,Math.max(0,end-p.world.getTotalWorldTime()));
    }
    static void begin(EntityPlayerMP p,int f,int s){
        if(Math.abs(f)>1||Math.abs(s)>1||!valid(p))return;
        Dash d=states.computeIfAbsent(p,k->new Dash());
        if(remaining(p)>0||d.active||Parry.guarding(p))return;
        if(p.isActiveItemStackBlocking())p.stopActiveHand();
        double a=angle(p.rotationYaw,f,s),dist=HollowConfig.dashDistance;
        d.x=-Math.sin(a)*dist; d.z=Math.cos(a)*dist;
        d.duration=Math.max(1,(int)Math.round(20*dist/HollowConfig.dashSpeed));
        d.age=0; d.dimension=p.dimension; d.active=true; d.moved=d.perfect=false;
        d.cooldown=PlayerStats.of(p).dashTicks();
        PlayerStats.persistent(p).setLong("AscensionDashUntil",p.world.getTotalWorldTime()+d.cooldown);
        PacketDefense.send(p,0,d.cooldown,Math.min(d.duration,HollowConfig.dashProtection));
        p.world.playSound(null,p.posX,p.posY,p.posZ,net.minecraft.init.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,SoundCategory.PLAYERS,.4f,1.5f);
    }
    // PlayerTick runs inside NetHandlerPlayServer's position save/restore.
    // Move once per world step, outside that temporary position scope.
    @SubscribeEvent public static void tick(TickEvent.WorldTickEvent event){
        if(event.phase!=TickEvent.Phase.START||event.world.isRemote)return;
        for(EntityPlayer p:event.world.playerEntities)
            if(p instanceof EntityPlayerMP)step((EntityPlayerMP)p);
    }
    static void step(EntityPlayerMP p){
        Dash d=states.get(p);
        if(d==null)return;
        if(d.cooldown>0)d.cooldown--;
        if(d.lock>0)d.lock--;
        if(!d.active)return;
        if(!valid(p)||p.dimension!=d.dimension||d.age>=d.duration){d.active=false;return;}
        double fraction=progress(d.age+1,d.duration)-progress(d.age,d.duration);
        d.age++;
        double x=p.posX,z=p.posZ,dx=d.x*fraction,dz=d.z*fraction;
        AxisAlignedBB swept=p.getEntityBoundingBox().expand(dx,0,dz);
        WorldServer w=p.getServerWorld();
        if(!w.isAreaLoaded(new BlockPos(swept.minX,0,swept.minZ),new BlockPos(swept.maxX,0,swept.maxZ))
            || !w.getWorldBorder().contains(new BlockPos(x+dx,p.posY,z+dz))){d.active=false;return;}
        float step=p.stepHeight;
        try{p.stepHeight=0;int steps=(int)Math.ceil(Math.hypot(dx,dz)/.25);
            for(int i=0;i<steps;i++)p.move(MoverType.SELF,dx/steps,0,dz/steps);}
        finally{p.stepHeight=step;}
        if(Math.hypot(p.posX-x,p.posZ-z)<.001){d.active=false;return;}
        d.moved=true;
        p.connection.setPlayerLocation(p.posX,p.posY,p.posZ,p.rotationYaw,p.rotationPitch);
        w.spawnParticle(EnumParticleTypes.CLOUD,x,p.posY+.45,z,6,.18,.25,.18,.015);
    }
    int lock;
    boolean protectedNow(){
        return active&&moved&&age>0&&age<=HollowConfig.dashProtection;
    }
    @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
    public static void attack(net.minecraftforge.event.entity.living.LivingAttackEvent e){
        if(!(e.getEntityLiving() instanceof EntityPlayerMP)||e.getAmount()<=0)return;
        EntityPlayerMP p=(EntityPlayerMP)e.getEntityLiving();
        Dash d=states.get(p);
        if(d==null||!d.protectedNow()||!valid(p)||d.dimension!=p.dimension||p.capabilities.disableDamage)return;
        DamageSource src=e.getSource();
        Entity attacker=src.getTrueSource(),direct=src.getImmediateSource();
        if(!(attacker instanceof EntityLivingBase)||attacker==p||direct==null||src.isExplosion()
                ||src.isFireDamage()||src.isMagicDamage()||src.isUnblockable())return;
        boolean projectile=src.isProjectile()&&direct!=attacker;
        if(!projectile&&(attacker!=direct||!("mob".equals(src.getDamageType())||"player".equals(src.getDamageType()))))return;
        e.setCanceled(true);
        boolean hostile=attacker instanceof net.minecraft.entity.monster.IMob
            ||attacker instanceof EntityLiving&&((EntityLiving)attacker).getAttackTarget()==p;
        if(!hostile||d.perfect||d.lock>0||p.hurtResistantTime>p.maxHurtResistantTime/2)return;
        if(projectile){
            if(direct.motionX*direct.motionX+direct.motionY*direct.motionY+direct.motionZ*direct.motionZ<.0001
                ||direct.getEntityData().getBoolean("projecthollowDodged"))return;
            direct.getEntityData().setBoolean("projecthollowDodged",true);
        }
        d.perfect=true;
        Dilation.activate(p,HollowConfig.dilationRadius,HollowConfig.dilationTicks,HollowConfig.dilationRate,7,Dilation.Stack.STRONGEST);
        d.lock=HollowConfig.dilationCooldown;
        p.getServerWorld().spawnParticle(EnumParticleTypes.END_ROD,p.posX,p.posY+1,p.posZ,18,.45,.5,.45,.08);
        p.world.playSound(null,p.posX,p.posY,p.posZ,net.minecraft.init.SoundEvents.BLOCK_NOTE_CHIME,SoundCategory.PLAYERS,.65f,1.6f);
    }
}
