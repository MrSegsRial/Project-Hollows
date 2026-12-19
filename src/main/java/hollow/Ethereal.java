package hollow;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.network.datasync.*;
import net.minecraft.world.World;
import net.minecraft.nbt.NBTTagCompound;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;
import java.io.*;

public class Ethereal extends EntityMob implements Parry.Reaction {
    static final DataParameter<Integer> TYPE=EntityDataManager.createKey(Ethereal.class,DataSerializers.VARINT);
    static final DataParameter<Float> GAIT=EntityDataManager.createKey(Ethereal.class,DataSerializers.FLOAT);
    static final DataParameter<String> ACTION=EntityDataManager.createKey(Ethereal.class,DataSerializers.STRING);
    static final DataParameter<Integer> CUE=EntityDataManager.createKey(Ethereal.class,DataSerializers.VARINT);
    public static final String[] IDS={"petra_humanoid","petra_quadruped","petra_hunter","petra_heavy","petra_avian","irradiant_humanoid","irradiant_quadruped","irradiant_hunter","irradiant_heavy","irradiant_avian","inverto_humanoid","inverto_quadruped","inverto_hunter","inverto_heavy","inverto_avian","cacophony_humanoid","cacophony_quadruped","cacophony_hunter","cacophony_heavy","cacophony_avian","miasma_humanoid","miasma_quadruped","miasma_hunter","miasma_heavy","miasma_avian","nilak_humanoid","nilak_quadruped","nilak_hunter","nilak_heavy","nilak_avian"};
    final HeavyMotion heavy=new HeavyMotion();
    int nextIdle,fading;
    private boolean deathRecorded;
    private float heading;
    Species species(){return Species.roster.get(id());}
    public void select(int i){dataManager.set(TYPE,i); stats();setHealth(getMaxHealth());}
    private float lastPhase,phase;
    public float clipTime(float partial){
        if(Gait.reference(type(),action)==0)return ticksExisted-start+partial;
        return lastPhase+(phase-lastPhase)*partial;
    }
    public void onUpdate(){
        double x=posX,z=posZ;
        super.onUpdate();
        if(!world.isRemote)dataManager.set(CUE,warning());
        double reference=Gait.reference(type(),action);
        if(reference>0){
            lastPhase=phase;
            if(world.isRemote){
                phase=dataManager.get(GAIT);
                if(phase<lastPhase || phase-lastPhase>5)lastPhase=phase;
            }else{
                phase=debugUntil>ticksExisted?phase+1:Gait.advance(phase,Math.hypot(posX-x,posZ-z),reference);
                dataManager.set(GAIT,phase);
            }
        }
        if(!world.isRemote && owner!=null && dimension==0){
            HollowManager m=HollowManager.get((WorldServer)world);
            Hollow h=m.all.get(owner);
            if(isDead)m.population.release(this,false);
            else if(h==null||h.remaining>0){
                if(++fading>=15+Math.floorMod(getEntityId(),65)){m.population.release(this,false);setDead();}
            }
        }
        if(!world.isRemote && !action.equals("death"))species().sounds(this,ticksExisted-start,lastPhase,phase);
    }
    public UUID owner;
    public int start;
    public String action="idle",previous="idle";
    public float oldTime;
    public Ethereal(World world) {
        super(world);
        setSize(.95f,2.35f);
        enablePersistence();
        stats();
    }
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TYPE,0);
        dataManager.register(GAIT,0f);
        dataManager.register(ACTION,"idle:0");
        dataManager.register(CUE,0);
    }
    public int type(){return dataManager.get(TYPE);}
    public String id(){return IDS[type()];}
    public void play(String name){
        dataManager.set(ACTION,name+":"+ticksExisted);
        Species.Clip c=species().clips.get(name);
        if(!world.isRemote&&!c.loop)c.audio.forEach((cue,times)->{
            for(int tick:times)if(tick==0)species().sound(this,cue);
        });
    }
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if(key.equals(TYPE))setSize(species().body[0],species().body[1]);
        if(key.equals(ACTION)){
            if(!world.isRemote)heavy.resetApproach();
            previous=action;
            oldTime=clipTime(1);
            phase=lastPhase=0;
            if(!world.isRemote)dataManager.set(GAIT,0f);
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

    public boolean hidden(){
        Species.Clip c=species().clips.get(action);
        int t=Math.min(c.duration_ticks,ticksExisted-start);
        return c.hide_ticks!=null&&t>=c.hide_ticks[0]&&(t<=c.hide_ticks[1]||action.equals("death")||action.equals("disappear"));
    }
    final Signature moves=new Signature();
    int signature;
    int nextRay,roar,debugUntil;
    boolean engaged;
    double desired;
    private static final Map<Integer,Skeleton> rigs=new HashMap<>();
    int role(){return type()%5;}
    int value(int[] values){if(type()<10)return Matter.Kind.setting(values,type());
        return Matter.Kind.setting(values==HollowConfig.health?HollowConfig.ascHealth:
            values==HollowConfig.basicDamage?HollowConfig.ascBasic:HollowConfig.ascSpecial,type()-10);}
    double speed(){if(type()>=10)return HeavyMotion.configured(HollowConfig.ascSpeed,type()-10,5);return HeavyMotion.configured(HollowConfig.speed,type(),role()==3?(type()==3?9:8):5);}
    double walkSpeed(){return HeavyMotion.configured(HollowConfig.walkSpeed,type()<10?type():role(),1.5);}
    void stats(){
        // MoveHelper uses this only for navigating. travel() owns the actual horizontal displacement.
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(.23);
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
        float[][] pose=rig.sample(action,clipTime(1),0,0);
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
        if(action.equals("parry")&&!caught&&source.getImmediateSource() instanceof EntityPlayerMP&&"player".equals(source.getDamageType())){
            EntityPlayerMP p=(EntityPlayerMP)source.getImmediateSource();
            Species.Clip.Guard g=species().clips.get(action).parry;
            int age=ticksExisted-start;
            if(age>=g.contact&&age<=g.redirect&&Parry.armed(p)&&Parry.front(this,p)){
                caught=true;Parry.clash(p,this);return false;
            }
        }
        if(hidden()&&!source.isUnblockable())return false;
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
            if(species().clips.get(action).loop&&!HeavyMotion.burst(action)&&!action.equals("flight"))play(type()/5==2&&rand.nextInt(4)==0?"fragment":"hurt");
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

        }
    }
    protected void onDeathUpdate(){
        if(deathTime<species().clips.get("death").duration_ticks-1)deathTime++;
        else {deathTime=19;super.onDeathUpdate();}
    }
    public void fall(float distance,float multiplier){if(role()!=4)super.fall(distance,multiplier);}
    void change(String next){if(!action.equals(next))play(next);}
    boolean impact(EntityLivingBase target,double reach,boolean special){
        if(target==null || !target.isEntityAlive() || !canEntityBeSeen(target) || getDistance(target)>reach+target.width*.5)return false;
        int[] hits=species().clips.get(action).impact_ticks;
        int immunity=target.hurtResistantTime;
        if(hits.length>1&&ticksExisted-start>hits[0]&&target.getRevengeTarget()==this)target.hurtResistantTime=0;
        boolean landed=target.attackEntityFrom(DamageSource.causeMobDamage(this),action.equals("radiance")?HollowConfig.radianceDamage:
            value(special?HollowConfig.specialDamage:HollowConfig.basicDamage));
        if(!landed)target.hurtResistantTime=immunity;
        if(landed&&special&&hits.length<=1)target.knockBack(this,.8f,posX-target.posX,posZ-target.posZ);
        return landed;
    }
    public Parry.Cue cue(){
        if(Signature.area(action)||action.equals("slam")||action.equals("charge")&&role()==3)return Parry.Cue.RED;
        if(Signature.ranged(action)||action.equals("radiance"))return Parry.Cue.BLUE;
        return Parry.Cue.GOLD;
    }
    int stagger,guardReady;
    boolean caught;
    public void deflected(EntityPlayerMP by){
        int[] markers=species().clips.get(action).impact_ticks;
        if(markers.length>1&&ticksExisted-start<markers[markers.length-1])return;
        stagger=ticksExisted+7;
        play("parried");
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
        if(debugUntil>ticksExisted||ticksExisted<stagger)return;
        if(t!=null&&!t.isEntityAlive()){setAttackTarget(null);t=null;}
        double d=t==null?100:getDistance(t);
        double reach=r==3?3.6:r==2?3:2.15;
        if(t!=null){
            if(!engaged){
                species().sound(this,"detect");
                roar=ticksExisted+10;
                engaged=true;
            }
            if(ticksExisted==roar && r!=3)species().sound(this,"aggression");
            float targetYaw=(float)Math.toDegrees(Math.atan2(t.posZ-posZ,t.posX-posX))-90;
            float turn=r==3?HeavyMotion.turn(action):action.equals("charge")?2:22;
            rotationYaw+=MathHelper.clamp(MathHelper.wrapDegrees(targetYaw-rotationYaw),-turn,turn);
            // A vanilla wander path must never steer a committed charge.
            heading=rotationYaw;
            rotationYawHead=rotationYaw;
            if(canEntityBeSeen(t))getNavigator().clearPath();
        }else {engaged=false;heavy.resetApproach();}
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
        if(Signature.rush(action)&&type()>=15&&clip.impact_ticks.length>0&&age<=clip.impact_ticks[0]&&d>2)desired=1;
        if(t!=null&&action.endsWith("pounce")&&age==2&&onGround)motionY=.42;
        if(action.equals("teleport_attack")){
            if(age==clip.hide_ticks[0]&&d<=HollowConfig.signatureRange)Blink.behind(this,t);
            if(age>clip.hide_ticks[1]&&age<clip.impact_ticks[0]&&d>2)desired=.7;
        }
        for(int at:clip.impact_ticks)if(age==at){
            if(Signature.special(this)){Signature.hit(this,t);}
            else if(action.equals("slam")){
                effects();
                for(EntityPlayer p:world.getEntitiesWithinAABB(EntityPlayer.class,getEntityBoundingBox().grow(5)))impact(p,5,true);
            }else impact(t,reach+.7,!action.equals("attack")&&!action.equals("rapid"));
        }
        if(r==3 && heavy.tick(this,age,d,t!=null&&canEntityBeSeen(t)))return;
        if(action.equals("lunge")&&age<=10 || action.equals("charge")&&age<=14)desired=1;
        if(!clip.loop){
            if(age<clip.duration_ticks)return;
            if(moves.pending!=null){
                String next=moves.pending;moves.pending=null;
                if(t!=null){play(next);return;}
            }
            switch(action){
                case "fragment":play("reassemble");return;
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
        if(type()>=10&&ticksExisted>=signature&&d<=HollowConfig.signatureRange&&canEntityBeSeen(t)){
            signature=ticksExisted+HollowConfig.signatureCooldown;
            moves.begin(this,d);return;
        }
        if(type()/5==1 && d>4 && d<HollowConfig.radianceRange && ticksExisted>=nextRay && canEntityBeSeen(t)){
            play("radiance");nextRay=ticksExisted+Math.max(40,HollowConfig.radianceCooldown);return;
        }
        if(action.equals("parried")&&hasNoGravity()){change("flight");return;}
        if(d<=reach && canEntityBeSeen(t)){
            if(t instanceof EntityPlayer&&ticksExisted>=guardReady&&Parry.armed((EntityPlayer)t)&&rand.nextInt(100)<HollowConfig.guardChance){
                caught=false;guardReady=ticksExisted+HollowConfig.guardCooldown;play("parry");return;
            }
            if(action.equals("parry")&&caught){play("attack");return;}
            int roll=rand.nextInt(5);
            play(r==3&&roll<2?"slam":r==2&&roll<3?"rapid":roll==4?"heavy_attack":"attack");return;
        }
        if(r==3){
            change("walk");
            heavy.pursue(this,d,canEntityBeSeen(t));
            if(!canEntityBeSeen(t)&&ticksExisted%12==0)getNavigator().tryMoveToEntityLiving(t,1);
            return;
        }
        if(r==1 && d<7 && d>4){play("charge");return;}
        if(r==2 && d<6){play("lunge");return;}
        if(hasNoGravity()){change("flight");desired=.8;return;}
        if(!canEntityBeSeen(t)&&ticksExisted%12==0)getNavigator().tryMoveToEntityLiving(t,1);
        change("run");
        desired=r==0?.85:.95;
    }
    @Override public void travel(float side,float vertical,float forward){
        if(!world.isRemote && !isAIDisabled() && isEntityAlive()){
            EntityLivingBase t=getAttackTarget();
            // A path supplies direction and jump requests only. Never add vanilla forward acceleration.
            double bps=role()==3?heavy.speed(this,ticksExisted-start):
                action.equals("walk")?walkSpeed():MathHelper.clamp(desired,0,1)*speed();
            if(debugUntil>ticksExisted || (action.equals("walk")&&t==null&&getNavigator().noPath()))bps=0;
            double step=bps/20;
            if(t!=null && (canEntityBeSeen(t)||action.equals("charge")))rotationYaw=heading;
            else if(t==null && role()==3 && HeavyMotion.burst(action))rotationYaw=heading;
            double angle=Math.toRadians(rotationYaw);
            motionX=-Math.sin(angle)*step;motionZ=Math.cos(angle)*step;
            if(hasNoGravity()){
                double dy=t==null?-.16:t.posY+t.height*.7-posY+(action.equals("takeoff")?2:0);
                if(action.endsWith("dive")&&t!=null){
                    int hit=species().clips.get(action).impact_ticks[0];
                    dy=ticksExisted-start<hit/2?2:t.posY-posY;
                }
                motionY=MathHelper.clamp(dy*.22,-.22,.22);
                if(collidedHorizontally && t!=null)motionY=.16;
            }else if(collidedHorizontally && onGround && step>0 && !action.equals("charge"))jump();
            if(!world.isAreaLoaded(getPosition(),3))motionX=motionZ=0;
            if(hasNoGravity()){
                double magnitude=Math.sqrt(motionX*motionX+motionY*motionY+motionZ*motionZ);
                double scale=magnitude==0?1:Math.min(1,speed()/20/magnitude);
                motionX*=scale;motionY*=scale;motionZ*=scale;
            }
            super.travel(0,0,0);
        }else super.travel(side,vertical,forward);
    }
    static int countdown(int age,int[] hits){
        for(int hit:hits)if(hit>age&&hit-age<=8)return hit-age;
        return 0;
    }
    private int warning(){
        EntityLivingBase t=getAttackTarget();
        boolean slam=action.equals("slam")||Signature.area(action);
        if(!isEntityAlive()||(!slam&&(!(t instanceof EntityPlayer)||!canEntityBeSeen(t))))return 0;
        int age=ticksExisted-start;
        int left=species().clips.get(action).warning(age);
        if(action.equals("radiance"))left=countdown(age,new int[]{21});
        if(role()==3&&action.equals("charge")){
            double closing=(t.posX-posX)*-Math.sin(Math.toRadians(rotationYaw))
                +(t.posZ-posZ)*Math.cos(Math.toRadians(rotationYaw));
            if(closing<=0)return 0;
            left=1+(int)Math.ceil(Math.max(0,getDistance(t)-3)*20/speed());
            if(left+age>28)return 0;
        }
        if(left<1||left>8)return 0;
        return slam?-left:(t.getEntityId()<<4)|left;
    }
    public int dodgeCue(EntityPlayer viewer){
        int code=dataManager.get(CUE);
        if(code>=-8&&code<0)return getDistance(viewer)<=(action.equals("slam")?5.7:HollowConfig.waveRadius+.4)?-code:0;
        return (code>>4)==viewer.getEntityId()?code&15:0;
    }
}
