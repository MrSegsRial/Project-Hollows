package hollow;

import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.attributes.*;
import net.minecraft.entity.player.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import static hollow.HollowConfig.*;
import static hollow.JudgeRig.*;

public final class Annaza extends HighEthereal {
    static final DataParameter<Integer> BIND=EntityDataManager.createKey(Annaza.class,DataSerializers.VARINT);
    public static final String CHANGE=AnnazaContract.JUDGEMENT, FINAL="final_verdict";
    public static final List<String> DAMAGE=Arrays.asList("right_draw","left_return","overhead","needle","flank_left",
        "flank_right","low_reap","alternating_pair","rejection_counter","deaths_embrace","false_judgement",
        "crimson_pursuit","phase_two_rend",FINAL);
    public UUID owner;
    public BlockPos anchor;
    private int wait,guardLock,verdictLock,mode;
    private float facing;
    private boolean deflected;
    private double velocity;
    private String last="";
    private Hit contact;
    private Vec3d before;
    // Keep the vanilla 1024 HP cap intact for every other entity.
    private static final IAttribute VITALITY=new RangedAttribute(null,"projecthollow.judgeHealth",1200,1,100000).setShouldWatch(true);
    @Override protected void applyEntityAttributes(){
        super.applyEntityAttributes();
        getAttributeMap().registerAttribute(VITALITY);
    }
    @Override public IAttributeInstance getEntityAttribute(IAttribute key){
        if(key==SharedMonsterAttributes.MAX_HEALTH){
            IAttributeInstance hp=super.getEntityAttribute(VITALITY);
            if(hp!=null)return hp;
        }
        return super.getEntityAttribute(key);
    }
    public Annaza(World w){
        super(w,true);
        setSize(.91f,3.08f);enablePersistence();stepHeight=1;
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(judgeHealth);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(96);
        setHealth(getMaxHealth());
        plan.phases.set(0,new CombatPlan.Phase(1-0.,1-judgeDefense,1,1,1,false));
        plan.phases.add(new CombatPlan.Phase(.5,1-judgeDefense*judgeRageDefense,judgeRageAttack,judgeRageSpeed,1.5,true));
        for(Map.Entry<String,Clip> entry:clips.entrySet()){
            String k=entry.getKey();Clip c=entry.getValue();
            int[] ticks=Arrays.stream(c.strikes).mapToInt(h->h.impact).toArray();
            int index=DAMAGE.indexOf(k);
            plan.attacks.put(k,new CombatPlan.Strike(k,c.duration,ticks,Parry.Cue.BLUE,
                index<0?0:Matter.Kind.setting(judgeDamage,index),3,180,judgeResistance,false,null));
        }
        plan.begin("idle");
    }
    protected void entityInit(){super.entityInit();dataManager.register(BIND,0);}
    public String getName(){return "Annaza, The Death Judge";}
    public boolean second(){return plan.phase>0&&(!plan.action.equals(CHANGE)||plan.age>=42);}
    public Clip clip(){return clips.get(plan.action);}
    public String pose(){
        int b=dataManager.get(BIND);
        return b>0&&plan.action.equals(FINAL)&&plan.age>=b&&plan.age<=b+6?"verdict_bind_"+bind(b):plan.action;
    }
    public int poseAge(){return pose().equals(plan.action)?plan.age:plan.age-dataManager.get(BIND);}
    public boolean parryable(){return contact!=null&&contact.parryable&&!contact.fatal;}
    public Parry.Cue cue(){return parryable()?Parry.Cue.GOLD:Parry.Cue.RED;}
    public boolean hidden(){return clip()!=null&&clip().hidden(plan.age);}
    private void sync(){
        if(owner!=null){
            HollowManager m=HollowManager.get((WorldServer)world);Sanctuary s=m.palaces.get(owner);
            if(s!=null&&s.rage!=second()){s.rage=second();m.markDirty();}
        }
        bar.setName(getDisplayName());bar.setPercent(getHealth()/getMaxHealth());
        dataManager.set(STATE,plan.phase+":"+plan.age+":"+plan.action);
        rotationYaw=rotationYawHead=renderYawOffset=facing;
    }
    private boolean gait(){return Arrays.asList("idle","combat_idle","walk","pursuit","sprint","phase_two_idle","phase_two_advance","phase_two_sprint").contains(plan.action);}
    public void play(String name){
        plan.begin(name);dataManager.set(BIND,0);velocity=0;
        if(clip().strikes.length>0)last=name;
        sounds(0);
    }
    private boolean preview;
    void demonstrate(String id){
        play(id);
        preview=getAttackTarget()==null;
    }
    public void escalate(){
        if(plan.phase!=0)return;
        preview=false;plan.phase=1;play(CHANGE);sync();
    }
    private void sounds(int age){
        if(clip()==null||clip().sound_cues==null||isSilent())return;
        clip().sound_cues.forEach((key,times)->{
            if(key.equals("clash")||key.startsWith("cut_")&&deflected)return;
            for(double t:times)if(Math.round(t)==age){
                SoundEvent snd=SoundEvent.REGISTRY.getObject(new ResourceLocation("projecthollow","black_death_annaza."+key));
                if(snd!=null)world.playSound(null,posX,posY+1.6,posZ,snd,SoundCategory.HOSTILE,levels.getOrDefault(key,.6f),.98f+rand.nextFloat()*.04f);
            }
        });
    }
    private boolean inside(Entity e){return anchor==null||e.getDistanceSqToCenter(anchor)<judgeLeash*judgeLeash;}
    protected boolean eligible(EntityLivingBase e){
        return e instanceof EntityPlayer&&super.eligible(e)&&inside(e)&&getDistance(e)<=judgeLeash;
    }
    protected String choose(EntityLivingBase t,CombatPlan.Phase phase){
        double d=getDistance(t);
        if(second()&&verdictLock<=0&&d>=6&&d<=11){verdictLock=240;return FINAL;}
        if(d>5)return rand.nextBoolean()?"execution":"crimson_pursuit";
        if(guardLock<=0&&rand.nextInt(5)==0){
            guardLock=90;return rand.nextBoolean()?"rejection":second()?"phase_two_parry":"parry";
        }
        if(d>3.3)return "twin_crimson";
        String k;
        do{
            int i=rand.nextInt(second()?13:12);
            k=i==8?"execution":i==11?"deaths_embrace":DAMAGE.get(i);
        }while(k.equals(last));
        return k;
    }
    protected boolean interruptible(CombatPlan.Strike a){return false;}
    private void aim(Vec3d point){
        facing=(float)Math.toDegrees(Math.atan2(point.z-posZ,point.x-posX))-90;
    }
    private void moveState(String state,double speed){
        if(!plan.action.equals(state)||plan.age>=clip().duration)play(state);
        else {plan.age++;sounds(plan.age);}
        velocity=speed*plan.current().speed;
    }
    protected void updateAITasks(){
        if(anchor==null)anchor=getPosition();
        if(getHealth()<=getMaxHealth()*.5&&plan.phase==0)escalate();
        wait--;guardLock--;verdictLock--;velocity=0;
        EntityLivingBase t=getAttackTarget();
        if(preview){
            if(plan.age<clip().duration){sounds(++plan.age);sync();return;}
            preview=false;play("idle");
        }
        if(t!=null&&!eligible(t)){setAttackTarget(null);t=null;}
        if(t==null){
            for(EntityPlayer p:world.playerEntities)if(eligible(p)&&getDistance(p)<=judgeDetect&&canEntityBeSeen(p)
                    &&(t==null||getDistance(p)<getDistance(t)))t=p;
            setAttackTarget(t);
        }
        if(!gait()&&!plan.action.equals(CHANGE)&&!plan.action.equals("spawn")&&(t==null||!inside(this)))play("idle");
        if(!gait()){
            if(plan.age<clip().duration)frame(plan.attacks.get(plan.action),++plan.age,t);
            else finish(t);
        }else if(t==null||!inside(this)){
            if(getDistanceSqToCenter(anchor)>2){aim(new Vec3d(anchor).add(.5,0,.5));moveState("walk",judgeWalk);}
            else moveState(second()?"phase_two_idle":"idle",0);
        }else{
            aim(t.getPositionVector());
            double d=getDistance(t);
            if(wait>0)moveState(second()?"phase_two_idle":"combat_idle",0);
            else if(d>10||!canEntityBeSeen(t)){
                boolean fast=d>17;
                moveState(fast?(second()?"phase_two_sprint":"sprint"):(second()?"phase_two_advance":"pursuit"),fast?judgeSprint:judgePursuit);
            }else play(choose(t,plan.current()));
        }
        sync();
    }
    void finish(EntityLivingBase t){
        switch(plan.action){
            case "rejection":play("rejection_hold");break;
            case "rejection_hold":play("rejection_exit");break;
            case "deflect_left":case "deflect_right":play("rejection_counter");break;
            default:
                if(wait<=0&&second()&&t!=null&&getDistance(t)<=10&&canEntityBeSeen(t)){
                    aim(t.getPositionVector());play(choose(t,plan.current()));
                }else{play("combat_idle");wait=Math.max(wait,second()?2:10);}
        }
    }
    public void travel(float strafe,float up,float forward){
        if(!world.isRemote){
            double a=Math.toRadians(facing);
            motionX=-Math.sin(a)*velocity/20;motionZ=Math.cos(a)*velocity/20;
            if(!world.isAreaLoaded(getPosition(),3))motionX=motionZ=0;
        }
        super.travel(0,0,0);
    }
    public static Vec3d rotate(Vec3d p,float yaw){
        double a=Math.toRadians(yaw);
        return new Vec3d(-p.x*Math.cos(a)+p.z*Math.sin(a),p.y,-p.x*Math.sin(a)-p.z*Math.cos(a));
    }
    protected void frame(CombatPlan.Strike move,int age,EntityLivingBase t){
        Clip c=clip();deflected=false;
        before=getPositionVector();
        if(c.hide_ticks!=null&&age==c.hide_ticks[1]+1){
            if(!Blink.behind(this,t)){play("recovery");return;}
            aim(t.getPositionVector());before=getPositionVector();
        }else if(!hidden()&&c.root_curve!=null){
            Vec3d delta=rotate(new Vec3d(c.offset(age,1)-c.offset(age-1,1),0,c.offset(age,2)-c.offset(age-1,2)),facing);
            if(world.isAreaLoaded(getPosition(),4))move(MoverType.SELF,delta.x,0,delta.z);
        }
        if(!hidden()&&t!=null&&plan.action.equals(FINAL)&&age>=27&&age<=68&&c.next(age)==null&&c.at(age)==null)
            aim(t.getPositionVector());
        contact=c.at(age);
        if(contact!=null){
            for(EntityPlayer p:new ArrayList<>(world.playerEntities)){
                if(eligible(p)&&canEntityBeSeen(p)&&connects(p,move.id,age,contact)){
                    int immune=p.hurtResistantTime;
                    p.hurtResistantTime=0;
                    if(!p.attackEntityFrom(contact.fatal?new EntityDamageSource("mob",this){ public Vec3d getDamageLocation(){return null;} }:DamageSource.causeMobDamage(this),contact.fatal?1000000f:(float)(move.damage*plan.current().attack)))
                        p.hurtResistantTime=immune;
                    if(!plan.action.equals(move.id))break;
                }
            }
            contact=null;
        }
        if(plan.action.equals(move.id)&&!deflected)sounds(age);
    }
    static boolean segment(AxisAlignedBB box,Vec3d a,Vec3d b){
        return box.contains(a)||box.contains(b)||box.calculateIntercept(a,b)!=null;
    }
    boolean connects(EntityLivingBase t,String name,int age,Hit hit){
        double[][][][] track=tracks.get(name);
        AxisAlignedBB box=t.getEntityBoundingBox().grow(.061);
        boolean sweep=name.equals("deaths_embrace")||name.equals(FINAL)&&age==90;
        int first=sweep?(age==90?83:18)*2:age*2-2,end=sweep?(age==90?98:34)*2:age*2;
        for(int side=0;side<2;side++)if(hit.blades.contains(side==0?"L":"R")){
            Vec3d[] old=null;
            for(int sample=first;sample<=end;sample++){
                Vec3d[] now=new Vec3d[3];
                double u=sweep?1:(sample-first)/2.;
                Vec3d origin=before.add(getPositionVector().subtract(before).scale(u));
                for(int k=0;k<3;k++){
                    now[k]=origin.add(rotate(point(track[sample][side][k]),facing));
                    if(k>0&&segment(box,now[k-1],now[k])||old!=null&&segment(box,old[k],now[k]))return true;
                }
                old=now;
            }
        }
        return false;
    }
    public Vec3d attachment(String bone,int age){
        if(clip()==null)return getPositionVector();
        for(Skeleton.Bone b:base.bones)if(b.name.equals(bone))
            return getPositionVector().add(rotate(base.transformBone(new Vec3d(b.pivot[0],b.pivot[1],b.pivot[2]),
                base.sample(pose(),age,0,0),bone),facing));
        return getPositionVector();
    }
    protected boolean coreExposed(DamageSource src){
        Entity e=src.getImmediateSource();
        if(e==null)return false;
        Vec3d core=attachment("nucleus",poseAge()),p=e.getPositionEyes(1);
        return segment(new AxisAlignedBB(core,core).grow(.2),p,p.add(e.getLookVec().scale(getDistance(e)+3)));
    }
    public boolean attackEntityFrom(DamageSource src,float damage){
        if(!world.isRemote&&!src.isUnblockable()){
            if(hidden())return false;
            Entity e=src.getImmediateSource();
            int open=plan.action.equals("parry")?5:plan.action.equals("phase_two_parry")?3:-10;
            if(e instanceof EntityPlayerMP&&Parry.armed((EntityPlayerMP)e)&&Parry.front(this,e)
                &&(plan.action.equals("rejection_hold")||plan.age>=open&&plan.age<=open+3)){
                Parry.clash((EntityPlayerMP)e,this);
                play(rand.nextBoolean()?"deflect_left":"deflect_right");return false;
            }
        }
        return super.attackEntityFrom(src,damage);
    }
    protected void onDeflect(CombatPlan.Strike move,EntityPlayerMP p){
        deflected=true;
        if(plan.action.equals(FINAL)){
            if(bind(plan.age)>0)dataManager.set(BIND,plan.age);
            return;
        }
        if(move.hits.length>1&&plan.age<move.hits[move.hits.length-1])return;
        boolean left=contact.blades.equals("L");
        play((second()?"phase_two_":"")+"parried"+(left?"_left":""));
        if(rand.nextDouble()>judgeResistance)wait=22;
    }
    public void writeEntityToNBT(NBTTagCompound n){
        super.writeEntityToNBT(n);
        if(anchor!=null)n.setLong("Throne",anchor.toLong());
        if(owner!=null)n.setUniqueId("Sanctuary",owner);
        n.setFloat("Facing",facing);n.setInteger("Bind",dataManager.get(BIND));
        n.setInteger("Verdict",verdictLock);n.setInteger("GuardLock",guardLock);n.setInteger("Wait",wait);
    }
    public void readEntityFromNBT(NBTTagCompound n){
        super.readEntityFromNBT(n);
        if(n.hasKey("Throne"))anchor=BlockPos.fromLong(n.getLong("Throne"));
        if(n.hasUniqueId("Sanctuary"))owner=n.getUniqueId("Sanctuary");
        facing=n.getFloat("Facing");dataManager.set(BIND,n.getInteger("Bind"));
        verdictLock=n.getInteger("Verdict");guardLock=n.getInteger("GuardLock");wait=n.getInteger("Wait");
        if(clip()==null)plan.begin("idle");
    }
    public void onDeath(DamageSource src){super.onDeath(src);if(!world.isRemote){play("death");if(owner!=null){HollowManager m=HollowManager.get((WorldServer)world);Sanctuary s=m.palaces.get(owner);if(s!=null){s.defeated=true;m.markDirty();}}}}
    protected void onDeathUpdate(){
        if(!world.isRemote){plan.age++;sounds(plan.age);sync();}
        if(plan.age>=clips.get("death").duration){deathTime=19;super.onDeathUpdate();}
    }
}
