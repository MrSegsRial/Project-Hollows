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
    static final DataParameter<Integer> CLOCK=EntityDataManager.createKey(Annaza.class,DataSerializers.VARINT);
    static final DataParameter<Integer> SERIAL=EntityDataManager.createKey(Annaza.class,DataSerializers.VARINT);
    static final DataParameter<NBTTagCompound> FIELD=EntityDataManager.createKey(Annaza.class,DataSerializers.COMPOUND_TAG);
    public final CrimsonField field=new CrimsonField();
    public int sequence(){return dataManager.get(SERIAL);}
    public float heading(){return facing;}
    public void notifyDataManagerChange(DataParameter<?> key){
        super.notifyDataManagerChange(key);
        if(world.isRemote && key.equals(FIELD))field.restore(dataManager.get(FIELD));
    }
    private final Map<String,Integer> cooldown=new HashMap<>();
    private Vec3d landing;
    private String previousBearing="";
    private boolean caught;
    static int damage(String name){
        switch(name){
            case "right_draw":case "needle":case "left_descending":case "right_rising":return 18;
            case "left_return":case "alternating_pair":case "advancing_cuts":case "retreating_cuts":return 16;
            case "overhead":return 36;
            case "flank_left":case "flank_right":case "phase_two_rend":case "backstep_counter":return 20;
            case "low_reap":case "false_judgement":case "reverse_turn":return 24;
            case "rejection_counter":case "deaths_embrace":return 34;
            case "crimson_pursuit":case "phase_two_finish":return 22;
            case "paired_finish":case "delayed_edge":case FINAL:return 32;
            case "phase_two_barrage":case "ashen_dance":case "rejection_counter_ii":return 14;
            case "crimson_crescent":case "crimson_crescent_left":case "crimson_crescent_rising":
            case "crimson_crescent_diagonal":case "crimson_crescent_ii":return 17;
            default:return 0;
        }
    }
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

            plan.attacks.put(k,new CombatPlan.Strike(k,c.duration,ticks,Parry.Cue.BLUE,
                damage(k),3,180,judgeResistance,false,null));
        }
        plan.begin("idle");
    }
    protected void entityInit(){super.entityInit();dataManager.register(BIND,0);dataManager.register(CLOCK,0);dataManager.register(SERIAL,0);dataManager.register(FIELD,new NBTTagCompound());}
    public String getName(){return "Annaza, The Death Judge";}
    public boolean second(){return plan.phase>0&&(!plan.action.equals(CHANGE)||plan.age>=42);}
    public Clip clip(){return clips.get(plan.action);}
    public String pose(){
        int b=dataManager.get(BIND);
        return b>0&&plan.action.equals(FINAL)&&plan.age>=b&&bind(b)>0&&plan.age<clips.get("verdict_bind_"+bind(b)).parry.rejoin?"verdict_bind_"+bind(b):plan.action;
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
        field.cancelWarnings(sequence());
        dataManager.set(SERIAL,sequence()+1);
        landing=null;caught=false;deflected=false;
        if(name.equals("death")||name.equals(CHANGE))field.clear();
        field.publish(this);
        plan.begin(name);dataManager.set(BIND,0);velocity=0;
        if(clip().selection!=null){
            last=name;
            cooldown.put(name,ticksExisted+clip().duration+(name.equals(FINAL)?240:clip().pillars.length>0?140:25));
        }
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
            if(deflected && (key.startsWith("cut_")||key.startsWith("beat_")))return;
            for(double t:times)if(Math.round(t)==age){
                SoundEvent snd=SoundEvent.REGISTRY.getObject(new ResourceLocation("projecthollow","black_death_annaza."+key));
                if(snd!=null)world.playSound(null,posX,posY+1.6,posZ,snd,SoundCategory.HOSTILE,levels.getOrDefault(key,.6f),pitch.get(key)[0]+rand.nextFloat()*(pitch.get(key)[1]-pitch.get(key)[0]));
            }
        });
    }
    private boolean inside(Entity e){return anchor==null||e.getDistanceSqToCenter(anchor)<judgeLeash*judgeLeash;}
    protected boolean eligible(EntityLivingBase e){
        return e instanceof EntityPlayer&&super.eligible(e)&&inside(e)&&getDistance(e)<=judgeLeash;
    }
    protected String choose(EntityLivingBase t,CombatPlan.Phase phase){
        double d=getDistance(t);
        if(gait() && d<4 && guardLock<=0 && rand.nextInt(5)==0){
            guardLock=90;
            return rand.nextBoolean()?(second()?"rejection_ii":"rejection"):(second()?"phase_two_parry":"parry");
        }
        String pick=null;
        int count=0;
        for(Clip c:clips.values()){
            String id=c.id;
            if(c.selection==null || id.contains("counter") && id.startsWith("rejection") || id.equals(last)
                    || !c.available(second()) || cooldown.getOrDefault(id,0)>ticksExisted)continue;
            if(!gait() && !Arrays.asList(clip().allowed_next).contains(id))continue;
            if(c.landing!=null){
                if(d>12 || previousBearing.equals(id.replace("_ii","")) || Blink.reserve(this,t,c.landing)==null)continue;
                if(id.equals(FINAL)){if(d>=5)return id;continue;}
            }else if(id.equals("crimson_pursuit")){
                if(d<6||d>25)continue;
            }else if(id.equals("ashen_dance")){
                if(d<5.6||d>7||!clearPath(c))continue;
            }else if(c.pillars.length>0){
                if(d>10 || (world.getEntitiesWithinAABB(EntityPlayer.class,t.getEntityBoundingBox().grow(4)).size()<2 &&
                    t.getPositionVector().squareDistanceTo(new Vec3d(t.prevPosX,t.prevPosY,t.prevPosZ))>.01))continue;
            }else if(c.projectiles.length>0){
                if(d>c.projectiles[0].range_blocks || d<3)continue;
            }else if(d>3.2+Math.max(0,-c.offset(c.strikes[0].impact,2)))continue;
            if(rand.nextInt(++count)==0)pick=gait()&&id.equals("reverse_turn")?"reverse_grip":id;
        }
        return pick;
    }
    private boolean clearPath(Clip c){
        for(double[] row:c.root_curve){
            Vec3d d=rotate(new Vec3d(row[1],0,row[2]),facing);
            if(!world.getCollisionBoxes(this,getEntityBoundingBox().offset(d.x,0,d.z)).isEmpty())return false;
        }
        return true;
    }
    protected boolean interruptible(CombatPlan.Strike a){return false;}
    void aim(Vec3d point){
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
        field.tick(this);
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
            String next=wait<=0 && canEntityBeSeen(t)?choose(t,plan.current()):null;
            if(next!=null)play(next);
            else if(wait>0)moveState(second()?"phase_two_idle":"combat_idle",0);
            else {
                boolean fast=d>17;
                moveState(fast?(second()?"phase_two_sprint":"sprint"):(second()?"phase_two_advance":"pursuit"),fast?judgeSprint:judgePursuit);
            }
        }
        sync();
    }
    void finish(EntityLivingBase t){
        switch(plan.action){
            case "rejection":play("rejection_hold");break;
            case "rejection_hold":play("rejection_exit");break;
            case "deflect_left":case "deflect_right":play("rejection_counter");break;
            case "rejection_ii":play("phase_two_idle");break;
            case "redirection_ii":play("rejection_counter_ii");break;
            case "parry":case "phase_two_parry":play(caught?(second()?"rejection_counter_ii":"rejection_counter"):(second()?"phase_two_idle":"combat_idle"));break;
            case "reverse_grip":play("reverse_turn");break;
            case CHANGE:play("burning_judgement");break;
            default:
                String next=null;
                if(wait<=0 && t!=null && canEntityBeSeen(t) && clip().allowed_next!=null){
                    aim(t.getPositionVector());next=choose(t,plan.current());
                }
                play(next!=null?next:second()?"phase_two_idle":"combat_idle");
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
        if(c.landing!=null && age==c.hide_ticks[0]-1){
            landing=Blink.reserve(this,t,c.landing);
            if(landing==null){play("recovery");return;}
        }
        if(c.hide_ticks!=null && age==c.hide_ticks[1]+1){
            if(landing==null || !safe(landing) || t==null ||
                world.rayTraceBlocks(landing.add(0,1,0),t.getPositionEyes(1))!=null){play("recovery");return;}
            previousBearing=move.id.replace("_ii","");
            setPositionAndUpdate(landing.x,landing.y,landing.z);
            fallDistance=0;aim(t.getPositionVector());before=getPositionVector();
        }else if(!hidden()&&c.root_curve!=null){
            Vec3d delta=rotate(new Vec3d(c.offset(age,1)-c.offset(age-1,1),0,c.offset(age,2)-c.offset(age-1,2)),facing);
            double length=delta.length();
            if(length>0 && t!=null && !move.id.equals("ashen_dance") && delta.dotProduct(t.getPositionVector().subtract(before))>0){
                double gap=Math.max(0,Math.hypot(t.posX-posX,t.posZ-posZ)-1.65);
                if(gap<length)delta=delta.scale(gap/length);
            }
            if(delta.length()>0){
                if(!safe(before.add(delta))){play("recovery");return;}
                move(MoverType.SELF,delta.x,0,delta.z);
                if(getPositionVector().squareDistanceTo(before.add(delta))>.04){play("recovery");return;}
            }
        }
        if(t!=null&&move.id.equals(FINAL)&&(age==13||age==19||age==25||age==31))aim(t.getPositionVector());
        field.emit(this,c,age);
        contact=c.at(age);
        if(contact!=null){
            for(EntityPlayer p:new ArrayList<>(world.playerEntities)){
                if(eligible(p)&&canEntityBeSeen(p)&&connects(p,move.id,age,contact)){
                    field.blade(p);field.blockOverlap(sequence(),age,p);
                    int immune=p.hurtResistantTime;
                    p.hurtResistantTime=0;
                    if(!p.attackEntityFrom(contact.fatal?new EntityDamageSource("mob",this){ public Vec3d getDamageLocation(){return null;} }:DamageSource.causeMobDamage(this),contact.fatal?1000000f:(float)(move.damage*plan.current().attack)))
                        p.hurtResistantTime=immune;
                    if(!plan.action.equals(move.id))break;
                }
            }
            contact=null;
        }
        if(plan.action.equals(move.id))sounds(age);
        field.publish(this);
    }
    private boolean safe(Vec3d p){
        BlockPos b=new BlockPos(p);
        AxisAlignedBB box=getEntityBoundingBox().offset(p.x-posX,p.y-posY,p.z-posZ);
        return world.isAreaLoaded(b,2)&&world.getWorldBorder().contains(b)&&
            (anchor==null||b.distanceSq(anchor)<judgeLeash*judgeLeash)&&
            world.getBlockState(b.down()).isTopSolid()&&!world.containsAnyLiquid(box)&&
            world.getCollisionBoxes(this,box).isEmpty()&&world.checkNoEntityCollision(box,this);
    }
    static boolean segment(AxisAlignedBB box,Vec3d a,Vec3d b){
        return box.contains(a)||box.contains(b)||box.calculateIntercept(a,b)!=null;
    }
    boolean connects(EntityLivingBase t,String name,int age,Hit hit){
        double[][][][] track=tracks.get(name);
        AxisAlignedBB box=t.getEntityBoundingBox().grow(.061);
        int first=hit.sample_interval[0]*2,end=hit.sample_interval[1]*2;
        boolean sweep=end-first>2;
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
        return segment(new AxisAlignedBB(core.x,core.y,core.z,core.x,core.y,core.z).grow(.2),p,p.add(e.getLookVec().scale(getDistance(e)+3)));
    }
    public boolean attackEntityFrom(DamageSource src,float damage){
        if(!world.isRemote&&!src.isUnblockable()){
            if(hidden())return false;
            Entity e=src.getImmediateSource();
            if(e instanceof EntityPlayerMP && Parry.armed((EntityPlayerMP)e) && Parry.front(this,e)
                    && clip()!=null && clip().catches(plan.age) && !caught){
                if(plan.action.equals("rejection_hold"))play(rand.nextBoolean()?"deflect_left":"deflect_right");
                else if(plan.action.equals("rejection_ii"))play("redirection_ii");
                else caught=true;
                return false;
            }
        }
        return super.attackEntityFrom(src,damage);
    }
    protected void onDeflect(CombatPlan.Strike move,EntityPlayerMP p){
        if(deflected||contact==null)return;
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
        facing=n.getFloat("Facing");dataManager.set(BIND,0);
        verdictLock=n.getInteger("Verdict");guardLock=n.getInteger("GuardLock");wait=n.getInteger("Wait");
        if(!"death".equals(plan.action))plan.begin(plan.phase>0?"phase_two_idle":"idle");
    }
    @Override public void setDead(){
        field.clear();
        super.setDead();
    }
    public void onDeath(DamageSource src){super.onDeath(src);if(!world.isRemote){play("death");if(owner!=null){HollowManager m=HollowManager.get((WorldServer)world);Sanctuary s=m.palaces.get(owner);if(s!=null){s.defeated=true;m.markDirty();}}}}
    protected void onDeathUpdate(){
        if(!world.isRemote){plan.age++;sounds(plan.age);sync();}
        if(!world.isRemote&&plan.age>=clips.get("death").duration){deathTime=19;super.onDeathUpdate();}
    }
}
