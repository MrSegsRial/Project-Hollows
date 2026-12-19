package hollow;

import io.netty.buffer.ByteBuf;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.*;
import net.minecraft.world.*;
import net.minecraft.util.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.simpleimpl.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Dilation implements IMessage,IMessageHandler<Dilation,IMessage>{
    public static final int MOB=1,ETHEREAL=2,PROJECTILE=4;
    public enum Stack { STRONGEST, FIRST }
    static final Map<World,Controller> worlds=new IdentityHashMap<>();
    public static final class Field {
        final Entity source;
        final double radius,rate;
        final int mask;
        final Stack stack;
        int ticks;
        Field(Entity e,double r,int duration,double speed,int categories,Stack mode){
            source=e;radius=r;rate=speed;ticks=duration;mask=categories;stack=mode;
        }
        public void expire(){ticks=0;}
    }
    public static Field activate(Entity source,double radius,int ticks,double rate,int mask,Stack mode){
        if(source.world.isRemote||!(radius>0&&radius<=256&&rate>0&&rate<=1)||ticks<1)throw new IllegalArgumentException();
        Field f=new Field(source,radius,ticks,rate,mask,mode);
        worlds.computeIfAbsent(source.world,w->new Controller()).fields.add(f);
        return f;
    }
    static int category(Entity e){
        if(e instanceof EntityPlayer||e.isRiding()||e.isBeingRidden()||e.isDead)return 0;
        if(e instanceof Ethereal||e instanceof HighEthereal)return ETHEREAL;
        if(e instanceof EntityLiving)return MOB;
        return e instanceof IProjectile||e instanceof EntityFireball||e instanceof EntityShulkerBullet?PROJECTILE:0;
    }

    // Forge skips onUpdate but increments entity age regardless. Undo only our blocked tick.
    public static final class Gate {
        final Map<Entity,Integer> held=new IdentityHashMap<>();
        public void hold(Entity e){
            if(e!=null&&!e.updateBlocked&&category(e)!=0){
                held.put(e,e.ticksExisted);
                e.updateBlocked=true;
            }
        }
        public void release(){
            held.forEach((e,t)->{
                e.updateBlocked=false;
                if(e.ticksExisted==t+1)e.ticksExisted=t;
            });
            held.clear();
        }
    }
    static final class Controller {
        final List<Field> fields=new ArrayList<>();
        final Map<Entity,Double> phase=new IdentityHashMap<>();
        final Gate gate=new Gate();
        void start(World w){
            gate.release();
            fields.removeIf(f->f.ticks<=0||f.source.world!=w||!f.source.isEntityAlive()
                ||f.source instanceof EntityPlayer&&!w.playerEntities.contains(f.source));
            Map<Entity,Double> rates=new IdentityHashMap<>();
            for(Field f:fields){
                // World queries use the loaded chunk provider. Never request missing terrain.
                for(Entity e:w.getEntitiesWithinAABBExcludingEntity(f.source,f.source.getEntityBoundingBox().grow(f.radius))){
                    if((category(e)&f.mask)==0||e.getDistanceSq(f.source)>f.radius*f.radius)continue;
                    if(f.stack==Stack.FIRST)rates.putIfAbsent(e,f.rate);
                    else rates.merge(e,f.rate,Math::min);
                }
            }
            phase.keySet().retainAll(rates.keySet());
            rates.forEach((e,rate)->{
                double n=phase.getOrDefault(e,0d)+rate;
                if(n<1-1e-9)gate.hold(e);
                else n-=1;
                phase.put(e,n);
            });
            int[] ids=gate.held.keySet().stream().mapToInt(Entity::getEntityId).toArray();
            for(EntityPlayer p:w.playerEntities)if(p instanceof EntityPlayerMP){
                int tint=0;
                for(Field f:fields)if(f.source==p)tint=Math.max(tint,f.ticks);
                ProjectHollow.channel.sendTo(new Dilation(ids,tint),(EntityPlayerMP)p);
            }
            for(Field f:fields)if(--f.ticks==0){
                Entity e=f.source;
                w.playSound(null,e.posX,e.posY,e.posZ,net.minecraft.init.SoundEvents.BLOCK_NOTE_CHIME,SoundCategory.PLAYERS,.32f,.7f);
                ((WorldServer)w).spawnParticle(EnumParticleTypes.SPELL_INSTANT,e.posX,e.posY+1,e.posZ,10,.4,.6,.4,.01);
            }
        }
    }
    @SubscribeEvent public static void tick(TickEvent.WorldTickEvent t){
        if(t.world.isRemote)return;
        Controller c=worlds.get(t.world);
        if(c==null)return;
        if(t.phase==TickEvent.Phase.START)c.start(t.world);
        else{
            c.gate.release();
            if(c.fields.isEmpty())worlds.remove(t.world);
        }
    }
    @SubscribeEvent public static void unload(net.minecraftforge.event.world.WorldEvent.Unload e){
        if(e.getWorld().isRemote)return;
        Controller c=worlds.remove(e.getWorld());
        if(c!=null)c.gate.release();
    }
    int[] ids;
    int tint;
    public Dilation(){}
    Dilation(int[] ids,int tint){this.ids=ids;this.tint=tint;}
    public void toBytes(ByteBuf b){b.writeInt(tint);for(int id:ids)b.writeInt(id);}
    public void fromBytes(ByteBuf b){
        tint=b.readInt();ids=new int[b.readableBytes()/4];
        for(int i=0;i<ids.length;i++)ids[i]=b.readInt();
    }
    public IMessage onMessage(Dilation msg,MessageContext ctx){
        ProjectHollow.proxy.slowed(msg.ids,msg.tint);
        return null;
    }
}
