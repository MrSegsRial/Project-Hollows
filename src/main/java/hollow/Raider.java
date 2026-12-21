package hollow;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.*;
import net.minecraft.entity.projectile.EntityTippedArrow;
import net.minecraft.network.datasync.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraft.nbt.NBTTagCompound;
import software.bernie.geckolib3.core.*;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.manager.*;

public class Raider extends EntityMob implements IAnimatable,Parry.Reaction {
    private static final DataParameter<String> ACTION=EntityDataManager.createKey(Raider.class,DataSerializers.STRING);
    private static final DataParameter<Integer> AGE=EntityDataManager.createKey(Raider.class,DataSerializers.VARINT);
    private static final DataParameter<Boolean> SECOND=EntityDataManager.createKey(Raider.class,DataSerializers.BOOLEAN);
    private static final DataParameter<BlockPos> TARGET=EntityDataManager.createKey(Raider.class,DataSerializers.BLOCK_POS);
    private final AnimationFactory factory=new AnimationFactory(this);
    public final Roster spec;
    enum Mode { IDLE,PURSUIT,POSITION,WINDUP,EXECUTION,RECOVERY }
    Mode mode=Mode.IDLE;
    private EntityPlayer prey;
    private String planned;
    private int nextPath,nextScan,nextVoice;
    private float committedYaw;
    private boolean sounded;
    private int cooldown,stagger;
    private final Set<UUID> struck=new HashSet<>();
    public long instance;
    public int room;
    public Raider(World w,String id){
        super(w);spec=Roster.find(id);
        setSize(Math.min(1.6f,spec.height*.4f),spec.height);
        getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(spec.health);
        getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(spec.speed);
        getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(spec.armor);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(spec.resistance);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48);
        setHealth(spec.health);enablePersistence();
    }
    protected void entityInit(){
        super.entityInit();dataManager.register(ACTION,"spawn");dataManager.register(AGE,0);
        dataManager.register(SECOND,false);dataManager.register(TARGET,BlockPos.ORIGIN);
    }
    public boolean isNonBoss(){return spec==null||!spec.boss;}
    public String action(){return dataManager.get(ACTION);}
    public int age(){return dataManager.get(AGE);}
    public boolean second(){return dataManager.get(SECOND);}
    public BlockPos target(){return dataManager.get(TARGET);}
    public Roster.Clip clip(){return spec.clips.get(action());}
    void play(String name){
        dataManager.set(ACTION,name);dataManager.set(AGE,0);struck.clear();sounded=false;
        if(!world.isRemote&&!clip().loop){
            committedYaw=rotationYaw;
            if(name.equals("death"))cue("death");
            else if(name.contains("stagger"))cue("hurt");
            else if(clip().tracks!=null)cue("attack");
        }
        getNavigator().clearPath();
    }
    public void writeEntityToNBT(NBTTagCompound n){
        super.writeEntityToNBT(n);n.setBoolean("Hunting",hunting);n.setLong("Instance",instance);n.setInteger("Room",room);n.setBoolean("Second",second());
    }
    public void readEntityFromNBT(NBTTagCompound n){
        super.readEntityFromNBT(n);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(spec.resistance);
        getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(48);
        instance=n.getLong("Instance");hunting=n.getBoolean("Hunting");room=n.getInteger("Room");dataManager.set(SECOND,n.getBoolean("Second"));play("idle");
    }
    public AnimationFactory getFactory(){return factory;}
    public void registerControllers(AnimationData data){
        Map<String,AnimationBuilder> map=new HashMap<>();
        spec.clips.forEach((k,c)->map.put(k,new AnimationBuilder().addAnimation("animation."+spec.id+"."+k,c.loop)));
        data.addAnimationController(new AnimationController<Raider>(this,"body",2,event->{
            event.getController().setAnimation(map.get(action()));return PlayState.CONTINUE;
        }){
            protected double adjustTick(double tick){
                double local=super.adjustTick(tick);
                if(clip().loop||getAnimationState()!=AnimationState.Running)return local;
                return Math.min(clip().ticks-2.001,Math.max(0,age()-2)+local%1);
            }
        });
    }
    public Parry.Cue cue(){return Parry.Cue.GOLD;}
    public void deflected(EntityPlayerMP p){play("stagger");stagger=40;}
    public boolean attackEntityFrom(DamageSource src,float amount){
        if(world.isRemote)return false;
        Roster.Clip c=clip();
        int start=Math.max(c.event("guard"),c.event("parry"));
        if(start>=0 && age()>=start && age()<c.events.getOrDefault("release",c.ticks)&&src.getTrueSource() instanceof EntityPlayer && Parry.front(this,src.getTrueSource())){
            if(action().equals("parry"))play(spec.clips.containsKey("riposte")?"riposte":"counter");
            return false;
        }
        boolean hit=super.attackEntityFrom(src,amount);
        if(hit&&isEntityAlive()&&stagger<=0&&!action().equals("phase_transition")&&(!spec.boss||amount>spec.health*.08)){
            play(amount>spec.health*.2&&spec.clips.containsKey("heavy_stagger")?"heavy_stagger":"stagger");stagger=40;
        }
        if(hit&&isEntityAlive()&&!action().contains("stagger"))cue("hurt");
        return hit;
    }
    public void onDeath(DamageSource s){super.onDeath(s);if(!world.isRemote)play("death");}
    protected void onDeathUpdate(){
        if(!world.isRemote){
            dataManager.set(AGE,age()+1);
            if(age()>=clip().ticks){deathTime=19;super.onDeathUpdate();}
        }
    }
    private boolean hunting;
    private void cue(String action){EssenceAudio.play(this,(spec.ash?"ashjaw_":"hollowborn_")+action);}
    protected void playStepSound(BlockPos p,net.minecraft.block.Block block){
        if(!world.isRemote){if(spec.boss)EssenceAudio.play(this,spec.id+"_stomp");else cue("step");}
    }
    public void onUpdate(){
        // Vanilla EntityMob deletes itself on Peaceful, orphaning a live encounter UUID.
        if(instance!=0&&world.getDifficulty()==net.minecraft.world.EnumDifficulty.PEACEFUL&&isEntityAlive())return;
        super.onUpdate();
    }
    protected void updateAITasks(){
        Dungeon.Run run=null;
        if(instance!=0){
            run=Portal.manager((net.minecraft.world.WorldServer)world).runs.get(instance);
            if(run==null)return;
            run.resume();
            if(run.stage==4||run.layout!=null&&run.layout.nodes.get(room).cleared){setDead();return;}
        }
        cooldown--;stagger--;
        if(!clip().loop){
            rotationYaw=rotationYawHead=renderYawOffset=committedYaw;
            dataManager.set(AGE,age()+1);
            Roster.Clip c=clip();
            int first=c.physical.length>0?c.physical[0]:c.events.getOrDefault("release",c.ticks/2);
            int last=c.physical.length>0?c.physical[c.physical.length-1]:first;
            mode=age()<first?Mode.WINDUP:age()<=last+2?Mode.EXECUTION:Mode.RECOVERY;
            step();
            if(age()>=clip().ticks){play("idle");cooldown=7;}
            return;
        }
        if(!second()&&spec.phase2!=null&&getHealth()<=getMaxHealth()*.5){planned=null;play("phase_transition");return;}
        if(prey==null||ticksExisted>=nextScan||!prey.isEntityAlive()||prey.world!=world){
            if(prey==null&&ticksExisted<nextScan)return;
            nextScan=ticksExisted+10;
            EntityPlayer best=null;
            double limit=instance!=0&&hunting?Double.MAX_VALUE:64*64;
            for(EntityPlayer p:world.playerEntities){
                if(!p.isEntityAlive()||p.isSpectator()||p.capabilities.disableDamage||instance!=0&&Portal.current(p)!=instance)continue;
                double dist=getDistanceSq(p);
                if(dist<limit){limit=dist;best=p;}
            }
            if(best!=null&&prey==null){
                hunting=true;
                if(spec.boss)EssenceAudio.play(this,spec.id+"_cry");else cue("detect");
            }
            prey=best;
        }
        if(prey==null){
            mode=Mode.IDLE;
            if(!action().equals("idle"))play("idle");
            if(ticksExisted>=nextVoice){
                nextVoice=ticksExisted+100+rand.nextInt(141);
                cue(spec.ash?(rand.nextBoolean()?"mutter":"breath"):(rand.nextBoolean()?"groan":"rattle"));
            }
            return;
        }
        double dist=getDistance(prey);
        float facing=(float)Math.toDegrees(Math.atan2(posX-prey.posX,prey.posZ-posZ));
        rotationYaw=rotationYawHead=renderYawOffset=facing;
        boolean bow=spec.id.contains("archer");
        boolean ranged=bow||spec.id.contains("mage")||spec.id.endsWith("shaman");
        if(planned==null)planned=bow?(spec.ash?"attack":"shoot"):choose();
        if(planned==null)return;
        Roster.Clip c=spec.clips.get(planned);
        double[] point=contact(c);
        double reach=ranged?19:point==null?2+width:Math.max(width*.5+.7,Math.hypot(point[0],point[2])+.32);
        boolean visible=dist<=reach+2&&canEntityBeSeen(prey);
        if(dist>reach||!visible){
            mode=Mode.PURSUIT;
            if(!action().equals("run"))play("run");
            if(ticksExisted>=nextPath){
                nextPath=ticksExisted+10+rand.nextInt(6);
                BlockPos goal=run!=null&&run.layout!=null&&dist>19?route(run):prey.getPosition();
                if(!getNavigator().tryMoveToXYZ(goal.getX()+.5,goal.getY(),goal.getZ()+.5,1.12)&&ranged)
                    getNavigator().tryMoveToXYZ(posX+rand.nextInt(7)-3,posY,posZ+rand.nextInt(7)-3,1);
            }
            return;
        }
        if(mode!=Mode.POSITION)getNavigator().clearPath();
        if(!action().equals("idle"))play("idle");
        if(cooldown>0){mode=Mode.RECOVERY;return;}
        if((ranged&&dist<6||spec.boss&&dist<reach*.55)&&mode!=Mode.POSITION){
            mode=Mode.POSITION;
            Vec3d back=Vec3d.fromPitchYaw(0,facing).scale(ranged?-4:-1.5);
            getNavigator().tryMoveToXYZ(posX+back.x,posY,posZ+back.z,1.1);
            nextPath=ticksExisted+10;
            return;
        }
        if(mode==Mode.POSITION&&ticksExisted<nextPath){
            getMoveHelper().setMoveTo(posX+Math.sin(Math.toRadians(facing))*2,posY,posZ-Math.cos(Math.toRadians(facing))*2,1.1);
            return;
        }
        if(!ranged&&point!=null)rotationYaw=rotationYawHead=renderYawOffset=facing-(float)Math.toDegrees(Math.atan2(point[0],-point[2]));
        dataManager.set(TARGET,prey.getPosition());mode=Mode.WINDUP;play(planned);planned=null;
    }
    // Follow the unique tree path via room centers. No chunk tickets.
    private BlockPos route(Dungeon.Run r){
        List<Layout.Node> rooms=r.layout.nodes;
        int a=0,b=0;double da=Double.MAX_VALUE,db=da;
        for(int i=0;i<rooms.size();i++){
            Layout.Node n=rooms.get(i);BlockPos p=r.at(n.x,n.z).up(n.y);
            double x=getDistanceSqToCenter(p),y=prey.getDistanceSqToCenter(p);
            if(x<da){a=i;da=x;}if(y<db){b=i;db=y;}
        }
        if(a==b)return prey.getPosition();
        int child=b;
        while(rooms.get(child).parent>=0&&rooms.get(child).parent!=a)child=rooms.get(child).parent;
        Layout.Node next=rooms.get(rooms.get(child).parent==a?child:rooms.get(a).parent);
        return r.at(next.x,next.z).up(next.y);
    }
    static double[] contact(Roster.Clip c){
        if(c.physical.length==0)return null;
        Roster.Window w=c.windows.length>0?c.windows[0]:c.contacts.length>0?c.contacts[0]:null;
        String tip=w!=null&&w.socket!=null?w.socket:c.tracks.containsKey("socket_element")?"socket_element":"socket_weapon";
        double[][] path=c.tracks.get(tip);
        return path==null?null:path[c.physical[0]];
    }
    private String choose(){
        String pick=null;int n=0;
        for(String k:spec.clips.keySet()){
            if(spec.clips.get(k).tracks==null||k.equals("phase_transition"))continue;
            if(spec.phase1!=null&&!(second()?spec.phase2:spec.phase1).contains(k))continue;
            if(rand.nextInt(++n)==0)pick=k;
        }
        return pick;
    }
    public Vec3d socket(String node,double time){
        double[][] path=clip().tracks==null?null:clip().tracks.get(node);
        if(path==null)return new Vec3d(0,height*.5,0);
        double t=Math.min(path.length-1,Math.max(0,time));int i=(int)t;
        double[] a=path[i],b=path[Math.min(i+1,path.length-1)];
        return Annaza.rotate(new Vec3d(a[0]+(b[0]-a[0])*(t-i),a[1]+(b[1]-a[1])*(t-i),a[2]+(b[2]-a[2])*(t-i)),renderYawOffset);
    }
    // Arrow gravity is .05 blocks/tick². Compensate for discrete flight and drag.
    static double lift(double x,double z){
        double ticks=Math.hypot(x,z)/1.5;
        return .025*ticks*Math.max(0,ticks-1)*(1+.01*ticks);
    }
    void step(){
        Roster.Clip c=clip();String k=action();int t=age();
        if(k.equals("phase_transition")&&(t==c.event("phase_two")||t==c.event("ascend")))dataManager.set(SECOND,true);
        if(c.tracks==null)return;
        if(t==c.event("draw"))cue("draw");
        if(t==c.event("roar"))EssenceAudio.play(this,spec.id+"_cry");
        if(t==c.event("cast")||t==c.event("support")||t==c.event("rally")||t==c.event("charge")||t==c.event("seal"))cue("cast");
        if(spec.id.equals("unyielding_king")){
            if(t==c.event("ignite"))EssenceAudio.play(this,"unyielding_king_phase");
            if(k.equals("last_oath")&&t==c.event("ring"))EssenceAudio.play(this,"unyielding_king_signature");
        }
        rotationYawHead=renderYawOffset=rotationYaw;
        Vec3d dir=Vec3d.fromPitchYaw(0,rotationYaw);
        if(k.equals("charge")&&t>=c.event("rush")&&t<c.event("stop")||k.equals("advance")&&t>=6&&t<=18||t==c.event("dash")||t==c.event("step")||t==c.event("sidestep")||k.equals("march")&&t%8==1&&t<24||k.equals("pursuit")&&t<=10||k.equals("lunge")&&t<9){
            double speed=k.equals("withdraw")||k.equals("reposition")||k.equals("evade")?-.65:.18;
            if(t==c.event("sidestep"))dir=new Vec3d(dir.z,0,-dir.x);
            move(MoverType.SELF,dir.x*speed,0,dir.z*speed);
        }
        if(t==c.event("support")||t==c.event("rally")||k.equals("barrier")&&t==c.event("release"))
            for(Raider r:world.getEntitiesWithinAABB(Raider.class,getEntityBoundingBox().grow(6)))if(r.instance==instance)r.heal(4);
        if(t==c.event("projectile")||t==c.event("release")&&(k.equals("bolt")||k.equals("lance")||k.equals("shoot")||spec.id.contains("archer"))){
            cue("release");
            EntityTippedArrow arrow=new EntityTippedArrow(world,this);
            if(c.tracks.containsKey("socket_projectile")){
                Vec3d from=getPositionVector().add(socket("socket_projectile",t));
                arrow.setPosition(from.x,from.y,from.z);
            }
            Vec3d v=new Vec3d(target()).add(.5,1,.5).subtract(arrow.getPositionVector());
            arrow.shoot(v.x,v.y+lift(v.x,v.z),v.z,1.5f,0);arrow.setDamage(spec.damage/1.5);world.spawnEntity(arrow);
        }
        if(k.equals("summon")&&(t==c.event("raise_dead")||t==c.event("release")))summon();
        double radius=t==c.event("outer_ring")?6:t==c.event("ring")&&spec.ash?k.equals("execution")?3:4:
            t==c.event("pulse")||t==c.event("wave")||t==c.event("echo")?5:
            t==c.event("release")&&k.equals("repel")?2.5:t==c.event("release")&&k.equals("blight")?4:0;
        if(radius>0){
            Vec3d origin=k.equals("blight")?new Vec3d(target()):getPositionVector();
            for(EntityPlayer p:world.playerEntities)if(p.getPositionVector().distanceTo(origin)<=radius&&canEntityBeSeen(p))hit(p);
        }
        for(int i=0;i<c.physical.length;i++){
            int start=c.physical[i];
            Roster.Window w=i<c.windows.length?c.windows[i]:i<c.contacts.length?c.contacts[i]:null;
            if(t<start||t>=(w!=null&&w.ticks!=null?w.ticks[1]:start+1))continue;
            if(t==start){struck.clear();sounded=false;cue(spec.ash?"swing":"spectral");}
            String tip=w!=null&&w.socket!=null?w.socket:c.tracks.containsKey("socket_element")?"socket_element":"socket_weapon";
            String base=w!=null&&w.base!=null?w.base:"socket_weapon";
            Vec3d o=getPositionVector(),a=o.add(socket(base,t)),b=o.add(socket(tip,t)),last=o.add(socket(tip,t-1));
            for(EntityPlayer p:world.playerEntities){
                AxisAlignedBB box=p.getEntityBoundingBox().grow(w!=null&&w.radius_blocks>0?w.radius_blocks:.48);
                if((Annaza.segment(box,a,b)||Annaza.segment(box,last,b)||spec.boss&&p.getEntityBoundingBox().intersects(getEntityBoundingBox()))&&canEntityBeSeen(p)&&struck.add(p.getUniqueID()))hit(p);
                if(clip()!=c)return;
            }
        }
    }
    // Summons share the encounter ledger, never create a second boss reward.
    void summon(){
        if(instance==0||!HollowConfig.allowSummons)return;
        net.minecraft.world.WorldServer w=(net.minecraft.world.WorldServer)world;
        HollowManager data=Portal.manager(w);
        Dungeon.Run run=data.runs.get(instance);
        if(run==null||!run.active.contains(getUniqueID())||run.summoned>=HollowConfig.summonLimit)return;
        Raider add=Roster.find("rotwalker").create(world);
        add.instance=instance;add.room=room;
        for(EnumFacing side:EnumFacing.HORIZONTALS){
            BlockPos p=target().offset(side,2);
            add.setPosition(p.getX()+.5,p.getY(),p.getZ()+.5);
            if(!world.getBlockState(p.down()).isTopSolid()||!add.isNotColliding())continue;
            if(world.spawnEntity(add)){
                run.active.add(add.getUniqueID());if(run.layout!=null)run.guards.put(add.getUniqueID(),room);run.summoned++;data.markDirty();
            }
            break;
        }
    }
    void hit(EntityPlayer p){
        if(p.attackEntityFrom(DamageSource.causeMobDamage(this),spec.damage)&&!sounded){cue("impact");sounded=true;}
    }
}
