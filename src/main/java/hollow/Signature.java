package hollow;

import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;

final class Signature {
    String pending;
    int resonance;
    static final String[][] organic={{"tendon_snap","raking_frenzy"},{"pounce","jaw_lunge"},{"saw_cross","hook_thrust"},{"carapace_crush","brood_heave"},{"talon_dive","wing_shear"}};
    static final String[][] ice={{"rime_rake","split_claw"},{"ice_pounce","fang_lunge"},{"edge_flurry","lance_dash"},{"shelf_crush","fault_slam"},{"frost_dive","wing_cut"}};
    static final String[][] sonic={{"rib_chorus"},{"howl","pounce"},{"fork_lunge","blade_trill"},
        {"shockwave","seismic_chord"},{"sonic_scream","aerial_dive"}};
    void begin(Ethereal e,double range){
        int kind=e.type()/5;
        if(kind==2){e.play("teleport_attack");return;}
        String[] close=(kind==5?ice:kind==4?organic:sonic)[e.role()];
        boolean near=range<=5||range<=9&&e.role()==4;
        if(near&&e.getRNG().nextBoolean()){e.play(close[e.getRNG().nextInt(close.length)]);return;}
        if(kind==4){
            pending="discharge";
            e.play(resonance++%2==0?"ether_buildup":"growth");return;
        }
        if(kind==5){
            pending="glacial_discharge";
            e.play(resonance++%2==0?"frost_buildup":"thermal_fracture");return;
        }
        if(++resonance>=3){
            resonance=0;
            pending="resonance_overload";
            e.play("acoustic_buildup");
        }else e.play(e.getRNG().nextBoolean()?"sonic_pulse":"sustained");
    }
    static boolean area(String a){
        return Arrays.asList("shockwave","seismic_chord","resonance_overload","howl","brood_heave","fault_slam").contains(a);
    }
    static boolean ranged(String a){
        return Arrays.asList("sonic_pulse","sustained","sonic_scream","rib_chorus","discharge","glacial_discharge").contains(a);
    }
    static boolean rush(String a){
        return a.endsWith("lunge")||a.endsWith("pounce")||a.endsWith("dive")||a.endsWith("dash")||a.endsWith("thrust");
    }
    static boolean special(Ethereal e){
        return e.type()>=15&&!Arrays.asList("attack","heavy_attack","slam","charge","rapid","lunge").contains(e.action);
    }
    static void hit(Ethereal e,EntityLivingBase target){
        WorldServer w=(WorldServer)e.world;
        String a=e.action;
        boolean area=area(a);
        double reach=area?HollowConfig.waveRadius:ranged(a)?HollowConfig.signatureRange:4;
        EnumParticleTypes fx=e.type()/5==5?EnumParticleTypes.SNOWBALL:e.type()/5==4?EnumParticleTypes.SLIME:EnumParticleTypes.NOTE;
        Vec3d eye=e.getPositionEyes(1),dir=Vec3d.fromPitchYaw(0,e.rotationYaw);
        for(int i=1;i<=24;i++){
            double theta=i*Math.PI/12;
            Vec3d pos=area?e.getPositionVector().add(reach*Math.cos(theta),.25,reach*Math.sin(theta)):
                eye.add(dir.scale(i*reach/24));
            w.spawnParticle(fx,pos.x,pos.y,pos.z,1,.09,.09,.09,0);
        }
        List<EntityLivingBase> victims=new ArrayList<>();
        if(area)victims.addAll(w.getEntitiesWithinAABB(EntityPlayer.class,e.getEntityBoundingBox().grow(reach)));
        if(target!=null&&!victims.contains(target))victims.add(target);
        for(EntityLivingBase v:victims){
            Vec3d delta=v.getPositionVector().subtract(e.getPositionVector());
            if(!area&&dir.dotProduct(new Vec3d(delta.x,0,delta.z).normalize())<.57)continue;
            if(e.impact(v,reach,true))effects(e,v);
        }
    }
    static void effects(Ethereal e,EntityLivingBase v){
        if(e.type()/5==5)v.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.init.MobEffects.SLOWNESS,HollowConfig.dischargeTicks,1));
        if(e.type()/5==4)v.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.init.MobEffects.POISON,HollowConfig.dischargeTicks,0));
        if(e.type()/5==3&&area(e.action))v.knockBack(e,1,e.posX-v.posX,e.posZ-v.posZ);
    }
}
