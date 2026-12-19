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
    static void begin(EntityPlayerMP p,int f,int s){
        if(Math.abs(f)>1||Math.abs(s)>1||!valid(p))return;
        Dash d=states.computeIfAbsent(p,k->new Dash());
        if(d.cooldown>0||d.active)return;
        double a=angle(p.rotationYaw,f,s),dist=HollowConfig.dashDistance;
        d.x=-Math.sin(a)*dist; d.z=Math.cos(a)*dist;
        d.duration=Math.max(1,(int)Math.round(20*dist/HollowConfig.dashSpeed));
        d.age=0; d.dimension=p.dimension; d.active=true; d.moved=d.perfect=false;
        d.cooldown=HollowConfig.dashCooldown;
        p.world.playSound(null,p.posX,p.posY,p.posZ,net.minecraft.init.SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,SoundCategory.PLAYERS,.4f,1.5f);
    }
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent event){
        if(event.phase!=TickEvent.Phase.START||!(event.player instanceof EntityPlayerMP))return;
        EntityPlayerMP p=(EntityPlayerMP)event.player;
        Dash d=states.get(p);
        if(d==null)return;
        if(d.cooldown>0)d.cooldown--;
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
        try{p.stepHeight=0;p.move(MoverType.SELF,dx,0,dz);}
        finally{p.stepHeight=step;}
        if(Math.hypot(p.posX-x,p.posZ-z)<.001){d.active=false;return;}
        d.moved=true;
        p.connection.setPlayerLocation(p.posX,p.posY,p.posZ,p.rotationYaw,p.rotationPitch);
        w.spawnParticle(EnumParticleTypes.CLOUD,x,p.posY+.45,z,6,.18,.25,.18,.015);
    }
}
