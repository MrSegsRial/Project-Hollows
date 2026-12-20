package hollow;

import net.minecraft.entity.EntityCreature;
import net.minecraft.network.datasync.*;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.*;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.manager.*;

/** Server publishes one atomic action/start pair. Locomotion follows tracked motion. */
public abstract class GeoEthereal extends EntityCreature implements IAnimatable {
    public enum Pose {
        IDLE("idle",0), MOVE("move",0), ATTACK("attack",20), STAGGER("stagger",12),
        DEATH("death",20), PHASE("phase_transition",30);

        final String clip;
        final int ticks;
        Pose(String clip,int ticks){this.clip=clip;this.ticks=ticks;}
    }

    private static final Pose[] POSES=Pose.values();
    private static final int MASK=0x1fffffff;
    private static final DataParameter<Integer> ACTION=EntityDataManager.createKey(GeoEthereal.class,DataSerializers.VARINT);
    private final AnimationFactory factory=new AnimationFactory(this);
    private final String asset;

    protected GeoEthereal(World world,String asset){
        super(world);
        this.asset=asset;
    }

    @Override protected void entityInit(){
        super.entityInit();
        dataManager.register(ACTION,0);
    }

    public final Pose action(){return POSES[dataManager.get(ACTION)&7];}

    public final int actionAge(){
        int delta=((int)world.getTotalWorldTime()-(dataManager.get(ACTION)>>>3))&MASK;
        return delta>MASK/2 ? 0 : delta;
    }

    protected final void begin(Pose pose){
        if(world.isRemote || action()==Pose.DEATH)return;
        dataManager.set(ACTION,((int)world.getTotalWorldTime()<<3)|pose.ordinal());
    }

    @Override public void onLivingUpdate(){
        super.onLivingUpdate();
        if(world.isRemote || !isEntityAlive())return;
        Pose pose=action();
        int age=actionAge();
        if(pose.ticks>0 && age>=pose.ticks)begin(Pose.IDLE);
        serverStep(action(),age);
    }

    protected abstract void serverStep(Pose pose,int age);

    @Override public void onDeath(DamageSource source){
        super.onDeath(source);
        if(getHealth()<=0)begin(Pose.DEATH);
    }

    @Override public AnimationFactory getFactory(){return factory;}

    @Override public void registerControllers(AnimationData data){
        AnimationBuilder[] clips=new AnimationBuilder[POSES.length];
        for(Pose pose:POSES){
            clips[pose.ordinal()]=new AnimationBuilder().addAnimation("animation."+asset+"."+pose.clip,pose.ticks==0);
        }
        data.addAnimationController(new AnimationController<GeoEthereal>(this,"body",2,event->{
            Pose pose=action();
            if(pose==Pose.IDLE && event.isMoving())pose=Pose.MOVE;
            event.getController().setAnimation(clips[pose.ordinal()]);
            return PlayState.CONTINUE;
        }){
            // Seek one-shots to world time even for spectators entering tracking range mid-attack.
            @Override protected double adjustTick(double tick){
                double local=super.adjustTick(tick);
                Pose pose=action();
                if(pose.ticks==0 || getAnimationState()!=AnimationState.Running)return local;
                return Math.min(pose.ticks-2.001,Math.max(0,actionAge()-2)+(local%1));
            }
        });
    }
}
