package hollow;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.network.datasync.*;
import net.minecraft.world.World;
import net.minecraft.nbt.NBTTagCompound;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;
import java.io.*;

public class Ethereal extends EntityMob {
    static final DataParameter<Integer> TYPE=EntityDataManager.createKey(Ethereal.class,DataSerializers.VARINT);
    static final DataParameter<String> ACTION=EntityDataManager.createKey(Ethereal.class,DataSerializers.STRING);
    public static final String[] IDS={"petra_humanoid","petra_quadruped","petra_hunter","petra_heavy","petra_avian","irradiant_humanoid","irradiant_quadruped","irradiant_hunter","irradiant_heavy","irradiant_avian"};
    int nextIdle,fading;
    private boolean deathRecorded;
    private float heading;
    Species species(){return Species.roster.get(id());}
    public void select(int i){dataManager.set(TYPE,i); stats();setHealth(getMaxHealth());}
    @Override public void setDead(){
        if(owner!=null && world instanceof WorldServer && dimension==0)
            HollowManager.get((WorldServer)world).population.release(this,false);
        super.setDead();
    }
    public void onUpdate(){
        super.onUpdate();
        if(!world.isRemote && owner!=null && dimension==0){
            HollowManager m=HollowManager.get((WorldServer)world);
            Hollow h=m.all.get(owner);
            if(isDead)m.population.release(this,false);
            else if(h==null||h.remaining>0){
                if(++fading>=15+Math.floorMod(getEntityId(),65)){m.population.release(this,false);setDead();}
            }
        }
        if(!world.isRemote && !action.equals("death"))species().sounds(this,ticksExisted-start);
    }
    public UUID owner;
    public int start;
    public String action="idle",previous="idle";
    public int oldTime;
    public Ethereal(World world) {
        super(world);
        setSize(.95f,2.35f);
        enablePersistence();
        stats();
    }
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TYPE,0);
        dataManager.register(ACTION,"idle:0");
    }
    public int type(){return dataManager.get(TYPE);}
    public String id(){return IDS[type()];}
    public void play(String name){dataManager.set(ACTION,name+":"+ticksExisted);}
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if(key.equals(TYPE))setSize(species().body[0],species().body[1]);
        if(key.equals(ACTION)){
            previous=action;
            oldTime=ticksExisted-start;
            start=ticksExisted;
            action=dataManager.get(ACTION).split(":")[0];
        }
    }
    public void writeEntityToNBT(NBTTagCompound n){
        super.writeEntityToNBT(n);
        n.setInteger("Species",type());
        if(owner!=null)n.setUniqueId("OwnerHollow",owner);
    }
    public void readEntityFromNBT(NBTTagCompound n){
        dataManager.set(TYPE,MathHelper.clamp(n.getInteger("Species"),0,IDS.length-1));
        stats();super.readEntityFromNBT(n);
        if(n.hasUniqueId("OwnerHollow"))owner=n.getUniqueId("OwnerHollow");
    }

    int nextRay,roar,debugUntil;
    boolean engaged;
    double desired;
    private static final Map<Integer,Skeleton> rigs=new HashMap<>();
    int role(){return type()%5;}
    int value(int[] values){return Matter.Kind.setting(values,type());}
    double speed(){return type()<HollowConfig.speed.length?MathHelper.clamp(HollowConfig.speed[type()],.1,24):5;}
    void stats(){
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(Math.max(1,value(HollowConfig.health)));
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(36);
    }
    protected void initEntityAI(){
        tasks.addTask(0,new EntityAISwimming(this));
        tasks.addTask(6,new EntityAIWanderAvoidWater(this,.6));
        targetTasks.addTask(1,new EntityAINearestAttackableTarget<>(this,EntityPlayer.class,true));
    }
    private Skeleton loadRig(int i){
        String root="/assets/projecthollow/ethereal_assets/"+IDS[i].replace('_','/')+"/";
        try(Reader r=new InputStreamReader(Ethereal.class.getResourceAsStream(root+"models/rig.json"));
            Reader m=new InputStreamReader(Ethereal.class.getResourceAsStream(root+"animations/motion.json"))){
            return new Skeleton(r,m);
        }catch(IOException ex){throw new IllegalStateException(ex);}
    }
    AxisAlignedBB core(){
        Skeleton rig=rigs.computeIfAbsent(type(),this::loadRig);
        float[][] pose=rig.sample(action,ticksExisted-start,0,0);
        float[] c=species().center,s=species().size;
        AxisAlignedBB box=null;
        for(int i=0;i<8;i++){
            Vec3d point=new Vec3d(c[0]+((i&1)==0?-.5:.5)*s[0],c[1]+((i&2)==0?-.5:.5)*s[1],c[2]+((i&4)==0?-.5:.5)*s[2]);
            Vec3d v=rig.transform(point,pose).rotateYaw((float)Math.toRadians(180-renderYawOffset)).add(getPositionVector());
            AxisAlignedBB b=new AxisAlignedBB(v.x,v.y,v.z,v.x,v.y,v.z);
            box=box==null?b:box.union(b);
        }
        return box;
    }
    public boolean attackEntityFrom(DamageSource source,float damage){
        Entity attacker=source.getImmediateSource();
        if(!world.isRemote && attacker!=null && !source.isExplosion() && !source.isUnblockable()){
            Vec3d a=attacker.getPositionEyes(1),dir=attacker.getLookVec();
            if(source.isProjectile()){
                dir=new Vec3d(attacker.motionX,attacker.motionY,attacker.motionZ).normalize();
                a=a.subtract(dir.scale(2));
            }
            double scale=role()==3?HollowConfig.armorScale:HollowConfig.bodyScale;
            if(core().calculateIntercept(a,a.add(dir.scale(getDistance(attacker)+4)))!=null)scale=HollowConfig.coreScale;
            damage*=MathHelper.clamp(scale,0,20);
        }
        boolean hit=super.attackEntityFrom(source,damage);
        if(hit&&!world.isRemote&&isEntityAlive()){
            if(species().clips.get(action).loop&&!action.equals("charge")&&!action.equals("flight"))play("hurt");
            else species().sound(this,"hurt");
        }
        return hit;
    }
    public void onDeath(DamageSource source){
        super.onDeath(source);
        if(!world.isRemote && getHealth()<=0 && !deathRecorded){
            deathRecorded=true;
            play("death");
            if(owner!=null&&dimension==0)HollowManager.get((WorldServer)world).population.release(this,!"outOfWorld".equals(source.damageType));
            species().sound(this,"death");
        }
    }
    protected void onDeathUpdate(){
        if(deathTime<species().clips.get("death").duration_ticks-1)deathTime++;
        else {deathTime=19;super.onDeathUpdate();}
    }
    public void fall(float distance,float multiplier){if(role()!=4)super.fall(distance,multiplier);}
    void change(String next){if(!action.equals(next))play(next);}
    void impact(EntityLivingBase target,double reach,boolean special){
        if(target==null || !target.isEntityAlive() || !canEntityBeSeen(target) || getDistance(target)>reach+target.width*.5)return;
        if(action.equals("rapid") && ticksExisted-start==11)target.hurtResistantTime=0;
        target.attackEntityFrom(DamageSource.causeMobDamage(this),action.equals("radiance")?HollowConfig.radianceDamage:
            value(special?HollowConfig.specialDamage:HollowConfig.basicDamage));
        if(special)target.knockBack(this,.8f,posX-target.posX,posZ-target.posZ);
    }
    void effects(){
        ((WorldServer)world).spawnParticle(EnumParticleTypes.CLOUD,posX,posY+.05,posZ,18,1,.12,1,.04);
        world.setEntityState(this,(byte)76);
    }
    @Override public void handleStatusUpdate(byte id){
        if(id==76)ProjectHollow.proxy.shake(this);
        else super.handleStatusUpdate(id);
    }
    @Override protected void updateAITasks(){
        super.updateAITasks();
        int age=ticksExisted-start,r=role();
        EntityLivingBase t=getAttackTarget();
        desired=0;
        if(debugUntil>ticksExisted)return;
        if(t!=null&&!t.isEntityAlive()){setAttackTarget(null);t=null;}
        double d=t==null?100:getDistance(t);
        double reach=r==3?3.6:r==2?3:2.15;
        if(t!=null){
            if(!engaged){
                species().sound(this,"detect");
                roar=ticksExisted+10;
                engaged=true;
            }
            if(ticksExisted==roar)species().sound(this,"aggression");
            float targetYaw=(float)Math.toDegrees(Math.atan2(t.posZ-posZ,t.posX-posX))-90;
            float turn=action.equals("charge")?2:22;
            rotationYaw+=MathHelper.clamp(MathHelper.wrapDegrees(targetYaw-rotationYaw),-turn,turn);
            // A vanilla wander path must never steer a committed charge.
            heading=rotationYaw;
            rotationYawHead=rotationYaw;
            if(canEntityBeSeen(t))getNavigator().clearPath();
        }else engaged=false;
        Species.Clip clip=species().clips.get(action);
        if(action.equals("radiance") && t!=null && age<=21){
            Vec3d a=getPositionEyes(1),diff=t.getPositionEyes(1).subtract(a);
            if(age==21){
                for(int j=0;j<30;j++){
                    Vec3d p=a.add(diff.scale(j/30.0));
                    ((WorldServer)world).spawnParticle(EnumParticleTypes.END_ROD,p.x,p.y,p.z,1,0d,0d,0d,0d);
                }
                impact(t,HollowConfig.radianceRange,true);
            }
        }
        for(int at:clip.impact_ticks)if(age==at){
            if(action.equals("slam")){
                effects();
                for(EntityPlayer p:world.getEntitiesWithinAABB(EntityPlayer.class,getEntityBoundingBox().grow(5)))impact(p,5,true);
            }else impact(t,reach+.7,!action.equals("attack")&&!action.equals("rapid"));
        }
        if(r==3){
            if(action.equals("walk_to_sprint"))desired=.23+.46*age/24;
            if(action.equals("sprint"))desired=.69;
            if(action.equals("sprint_to_charge"))desired=.69+.31*age/16;
            if(action.equals("charge_to_sprint"))desired=1-.31*age/16;
            if(action.equals("sprint_stop"))desired=.69*(1-age/24.);
            if(action.equals("charge")){
                desired=1;
                if(age>=28 || collidedHorizontally || d<3 || t==null){
                    impact(t,3.4,true);effects();play("charge_to_sprint");
                }
                return;
            }
            if(action.equals("sprint")){
                if(age>=18 || d<7 || t==null)play(d<5 || t==null?"sprint_stop":"sprint_to_charge");
                return;
            }
        }
        if(action.equals("lunge")&&age<=10 || action.equals("charge")&&age<=14)desired=1;
        if(!clip.loop){
            if(age<clip.duration_ticks)return;
            switch(action){
                case "walk_to_sprint":play("sprint");return;
                case "sprint_to_charge":play("charge");return;
                case "charge_to_sprint":play("sprint_stop");return;
                case "takeoff":play("flight");return;
                case "landing":setNoGravity(false);play("idle");return;
            }
        }
        if(t==null){
            if(hasNoGravity()){if(onGround)play("landing");else change("flight");}
            else change(getNavigator().noPath()?"idle":"walk");
            return;
        }
        if(r==4&&!hasNoGravity()&&d>3){setNoGravity(true);play("takeoff");return;}
        if(type()>=5 && d>4 && d<HollowConfig.radianceRange && ticksExisted>=nextRay && canEntityBeSeen(t)){
            play("radiance");nextRay=ticksExisted+Math.max(40,HollowConfig.radianceCooldown);return;
        }
        if(d<=reach && canEntityBeSeen(t)){
            int roll=rand.nextInt(5);
            play(r==3&&roll<2?"slam":r==2&&roll<3?"rapid":roll==4?"heavy_attack":"attack");return;
        }
        if(r==3 && d>10 && ticksExisted>roar+15){play("walk_to_sprint");return;}
        if(r==1 && d<7 && d>4){play("charge");return;}
        if(r==2 && d<6){play("lunge");return;}
        if(hasNoGravity()){change("flight");desired=.8;return;}
        if(!canEntityBeSeen(t)&&ticksExisted%12==0)getNavigator().tryMoveToEntityLiving(t,1);
        change(r==3?"walk":"run");
        desired=r==3?.23:r==0?.85:.95;
    }
    @Override public void travel(float side,float vertical,float forward){
        if(!world.isRemote && (getAttackTarget()!=null || desired>0 || hasNoGravity())){
            EntityLivingBase t=getAttackTarget();
            double step=MathHelper.clamp(desired,0,1)*speed()/20;
            if(t!=null && (canEntityBeSeen(t)||action.equals("charge")))rotationYaw=heading;
            double angle=Math.toRadians(rotationYaw);
            motionX=-Math.sin(angle)*step;motionZ=Math.cos(angle)*step;
            if(hasNoGravity()){
                double dy=t==null?-.16:t.posY+t.height*.7-posY+(action.equals("takeoff")?2:0);
                motionY=MathHelper.clamp(dy*.22,-.22,.22);
                if(collidedHorizontally && t!=null)motionY=.16;
            }else if(collidedHorizontally && onGround && desired>0)jump();
            if(!world.isAreaLoaded(getPosition(),3))motionX=motionZ=0;
            if(hasNoGravity()){
                double magnitude=Math.sqrt(motionX*motionX+motionY*motionY+motionZ*motionZ);
                double scale=magnitude==0?1:Math.min(1,speed()/20/magnitude);
                motionX*=scale;motionY*=scale;motionZ*=scale;
            }
            super.travel(0,0,0);
        }else super.travel(side,vertical,forward);
    }
}
