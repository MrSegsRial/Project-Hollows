package hollow;

import net.minecraft.entity.player.*;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/** Summon-only training opponent. No natural spawns, drops or progression hooks. */
public final class Prism extends GeoEthereal implements Parry.Reaction {
    public static final String ASSET="prism";
    private EntityPlayer target;
    private int ready;
    private boolean phased;

    public Prism(World world){
        super(world,ASSET);
        setSize(1,1.75f);
        enablePersistence();
    }

    @Override protected void serverStep(Pose pose,int age){
        if(pose==Pose.ATTACK){
            if(age==10 && target!=null && target.isEntityAlive() && target.world==world
                    && !target.isSpectator() && !target.capabilities.disableDamage && getDistanceSq(target)<=9 && canEntityBeSeen(target)
                    && Parry.front(this,target)){
                target.attackEntityFrom(DamageSource.causeMobDamage(this),3);
            }
            return;
        }
        if(pose!=Pose.IDLE)return;
        if(!phased && getHealth()<=getMaxHealth()/2){
            phased=true;
            getNavigator().clearPath();
            begin(Pose.PHASE);
            return;
        }
        if(ticksExisted%5!=0)return;
        target=world.getClosestPlayer(posX,posY,posZ,12,true);
        if(target==null)return;
        faceEntity(target,180,90);
        if(getDistanceSq(target)>6.25){
            getNavigator().tryMoveToEntityLiving(target,.6);
        }else{
            getNavigator().clearPath();
            if(ticksExisted>=ready && canEntityBeSeen(target)){
                ready=ticksExisted+45;
                begin(Pose.ATTACK);
            }
        }
    }

    @Override public Parry.Cue cue(){return Parry.Cue.GOLD;}
    @Override public void deflected(EntityPlayerMP by){begin(Pose.STAGGER);}
}
