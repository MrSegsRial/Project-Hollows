package hollow;
import net.minecraft.entity.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.*;
import net.minecraft.network.datasync.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.nbt.NBTTagCompound;
import hollow.CombatPlan.*;

/** Unregistered base for independent encounters. Subclasses own their rigs, stats and tactics. */
public abstract class HighEthereal extends EntityMob implements Parry.Reaction {
    protected static final DataParameter<String> STATE=EntityDataManager.createKey(HighEthereal.class,DataSerializers.STRING);
    protected final CombatPlan plan=new CombatPlan();
    protected final BossInfoServer bar;
    protected HighEthereal(World w,boolean boss){
        super(w);
        bar=boss?new BossInfoServer(getDisplayName(),BossInfo.Color.RED,BossInfo.Overlay.PROGRESS):null;
    }
    protected void entityInit(){super.entityInit();dataManager.register(STATE,"");}
    public boolean isNonBoss(){return bar==null;}
    public void addTrackingPlayer(EntityPlayerMP p){super.addTrackingPlayer(p);if(bar!=null)bar.addPlayer(p);}
    public void removeTrackingPlayer(EntityPlayerMP p){super.removeTrackingPlayer(p);if(bar!=null)bar.removePlayer(p);}
    public void writeEntityToNBT(NBTTagCompound n){super.writeEntityToNBT(n);plan.save(n);}
    public void readEntityFromNBT(NBTTagCompound n){super.readEntityFromNBT(n);plan.load(n);}
    public Parry.Cue cue(){Strike a=plan.attacks.get(plan.action);return a==null?Parry.Cue.BLUE:a.cue;}
    public int warning(){Strike a=plan.attacks.get(plan.action);return a==null?0:a.warning(plan.age);}
    public void notifyDataManagerChange(DataParameter<?> key){
        super.notifyDataManagerChange(key);
        if(world.isRemote&&key.equals(STATE)){
            String[] s=dataManager.get(STATE).split(":",3);
            if(s.length==3){plan.phase=Integer.parseInt(s[0]);plan.age=Integer.parseInt(s[1]);plan.action=s[2];}
        }
    }
    public final String currentAction(){return plan.action;}
    public final int localTick(){return plan.age;}
    public final Phase currentPhase(){return plan.current();}
    protected abstract String choose(EntityLivingBase target,Phase phase);
    protected abstract Vec3d attachment(String socket,int age);
    protected abstract void frame(Strike move,int age,EntityLivingBase target);
    protected boolean coreExposed(DamageSource src){return false;}
    protected boolean interruptible(Strike move){return move.hits.length>0&&plan.age<move.hits[0];}
    protected String counter(DamageSource src){return "";}
    protected void onPhase(Phase p){}
    protected void onDeflect(Strike a,EntityPlayerMP p){
        if(rand.nextDouble()>=a.resistance){plan.chain="";plan.stop(6);}
    }
    public void deflected(EntityPlayerMP p){
        Strike a=plan.attacks.get(plan.action);
        if(a!=null)onDeflect(a,p);
    }
    public boolean attackEntityFrom(DamageSource src,float amount){
        if(world.isRemote)return false;
        boolean guard=plan.guarding;
        Strike move=plan.attacks.get(plan.action);
        float scale=(float)(plan.current().damageTaken*(coreExposed(src)?2:guard?.2:1));
        boolean hit=super.attackEntityFrom(src,amount*scale);
        if(hit&&isEntityAlive()){
            if(guard){
                String reply=counter(src);
                if(plan.attacks.containsKey(reply))plan.begin(reply);
            }else if(move!=null&&interruptible(move)&&rand.nextDouble()>=move.resistance){
                plan.chain="";plan.stop(5);
            }
        }
        return hit;
    }
    protected boolean huntNormals(){return false;}
    protected double priority(EntityLivingBase e){return -getDistanceSq(e);}
    protected boolean eligible(EntityLivingBase e){
        return e.isEntityAlive()&&(e instanceof EntityPlayer&&!((EntityPlayer)e).capabilities.disableDamage
            &&!((EntityPlayer)e).isSpectator()||huntNormals()&&e instanceof Ethereal);
    }
    protected void awaken(EntityLivingBase victim){}
    protected void acquire(){
        EntityLivingBase best=null;
        double score=-Double.MAX_VALUE;
        for(EntityLivingBase e:world.getEntitiesWithinAABB(EntityLivingBase.class,getEntityBoundingBox().grow(HollowConfig.huntRange))){
            if(eligible(e)&&canEntityBeSeen(e)&&priority(e)>score){score=priority(e);best=e;}
        }
        if(best!=null&&best!=getAttackTarget()){
            if(getAttackTarget()==null)awaken(best);
            setAttackTarget(best);
        }
    }
    protected String followUp(Strike a,EntityLivingBase target){
        if(plan.current().tempo>1&&target!=null&&eligible(target))return choose(target,plan.current());
        return "";
    }
    protected boolean accelerate(Strike a){return true;}
    protected void strike(Strike a,EntityLivingBase t){
        if(t==null||!eligible(t)||!canEntityBeSeen(t))return;
        Vec3d delta=t.getPositionVector().subtract(getPositionVector());
        if(!Parry.facing(Vec3d.fromPitchYaw(0,rotationYaw).dotProduct(new Vec3d(delta.x,0,delta.z).normalize()),a.arc))return;
        if(a.socket==null){
            if(getDistance(t)>a.reach+t.width/2)return;
        }else{
            Vec3d tip=attachment(a.socket,plan.age);
            if(tip==null||!t.getEntityBoundingBox().grow(a.reach).contains(tip))return;
        }
        int old=t.hurtResistantTime;
        if(a.fatal||plan.age>a.hits[0]&&t.getRevengeTarget()==this)t.hurtResistantTime=0;
        if(!t.attackEntityFrom(DamageSource.causeMobDamage(this),a.fatal?1000000f:(float)(a.damage*plan.current().attack)))
            t.hurtResistantTime=old;
    }
    protected void updateAITasks(){
        super.updateAITasks();
        if(bar!=null){bar.setName(getDisplayName());bar.setPercent(getHealth()/getMaxHealth());}
        if(plan.transition(getHealth()/getMaxHealth()))onPhase(plan.current());
        EntityLivingBase t=getAttackTarget();
        if(t!=null&&!eligible(t))setAttackTarget(null);
        if(ticksExisted%Math.max(1,(int)(HollowConfig.huntInterval/plan.current().tempo))==0&&plan.action.isEmpty())acquire();
        t=getAttackTarget();
        Phase phase=plan.current();
        if(plan.recovery>0)plan.recovery--;
        else if(plan.action.isEmpty()&&t!=null){
            String choice=plan.chain.isEmpty()?choose(t,phase):plan.chain;
            if(plan.attacks.containsKey(choice)){getNavigator().clearPath();plan.begin(choice);}
            else getNavigator().tryMoveToEntityLiving(t,phase.speed);
        }
        Strike a=plan.attacks.get(plan.action);
        if(a!=null){
            int steps=accelerate(a)&&phase.tempo>1&&ticksExisted%2==0&&a.hits.length>0&&plan.age+2<a.hits[0]?2:1;
            while(steps-->0&&plan.action.equals(a.id)){
                frame(a,++plan.age,t);
                if(plan.action.equals(a.id)&&a.connects(plan.age))strike(a,t);
                if(plan.action.equals(a.id)&&plan.age>=a.duration){
                    if(plan.chain.isEmpty()){
                        String next=followUp(a,t);
                        if(plan.attacks.containsKey(next))plan.chain=next;
                    }
                    plan.stop(plan.chain.isEmpty()?(int)(10/phase.tempo):0);
                }
            }
        }
        dataManager.set(STATE,plan.phase+":"+plan.age+":"+plan.action);
    }
}
