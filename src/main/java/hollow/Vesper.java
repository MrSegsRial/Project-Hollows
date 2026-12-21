package hollow;

import net.minecraft.world.World;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.DamageSource;

/** S-rank encounter. Uses the shared server clock and parry damage path. */
public final class Vesper extends Raider {
    public Vesper(World world){
        super(world,"vesper");
        setSize(1.65f,spec.height);
        getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(.9);
    }
    @Override void step(){
        int t=age();
        if(action().equals("spawn")){
            EntityPlayer target=world.getNearestAttackablePlayer(this,22,8);
            if(target!=null)rotationYaw=(float)Math.toDegrees(Math.atan2(posX-target.posX,target.posZ-posZ));
            rotationYawHead=renderYawOffset=rotationYaw;
        }
        if(t==1)playSound(SoundEvents.BLOCK_ANVIL_LAND,.65f,.6f);
        if(t==33&&action().equals("phase_transition"))playSound(SoundEvents.ENTITY_WITHER_SPAWN,.7f,.7f);
        for(int beat:clip().physical){
            if(t==beat-5)playSound(SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,1,.65f);
            if(t==beat)playSound(SoundEvents.BLOCK_ANVIL_LAND,.8f,.75f);
        }
        super.step();
    }
    @Override void hit(EntityPlayer p){
        boolean heavy=action().equals("midnight")||action().equals("knell")||action().equals("vespers")&&age()>=49;
        p.attackEntityFrom(DamageSource.causeMobDamage(this),spec.damage*(heavy?1.5f:1f));
    }
    @Override protected void dropFewItems(boolean playerKill,int looting){
        if(playerKill&&!world.isRemote&&attackingPlayer instanceof net.minecraft.entity.player.EntityPlayerMP
                &&!(attackingPlayer instanceof net.minecraftforge.common.util.FakePlayer))
            entityDropItem(Stones.roll(spec.rank,true,"Vesper, the Tollkeeper",rand),0);
    }
}
