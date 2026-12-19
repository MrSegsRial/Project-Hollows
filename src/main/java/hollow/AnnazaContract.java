package hollow;
import java.util.*;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.WorldServer;

/** Contract only. No registered entity, fabricated durations, stats, or assets. */
public final class AnnazaContract {
    public static final String JUDGEMENT="judgement_of_the_death_judge";
    public static final List<String> IDS=Collections.unmodifiableList(Arrays.asList("twin_crimson","execution",
        "rejection","deaths_embrace","false_judgement","crimson_pursuit","final_verdict",JUDGEMENT));
    public static void install(CombatPlan plan){
        plan.phases.add(new CombatPlan.Phase(.5,.85,2,1.5,1.5,true));
    }
    public static void transition(CombatPlan plan){
        if(plan.attacks.containsKey(JUDGEMENT))plan.begin(JUDGEMENT);
    }
    public static boolean hidden(String action,int age){return action.equals("execution")&&age<10;}
    public static void execution(HighEthereal e,EntityLivingBase t,int age){
        if(age==1)((WorldServer)e.world).spawnParticle(EnumParticleTypes.CLOUD,e.posX,e.posY+1,e.posZ,32,.6,1,.6,.18);
        if(age==10){
            if(!Blink.behind(e,t)){e.plan.stop(8);return;}
            e.rotationYaw=(float)Math.toDegrees(Math.atan2(t.posZ-e.posZ,t.posX-e.posX))-90;
        }
    }
    public static void twin(HighEthereal e,int age,int back,int lunge,double speed){
        if(age==back||age==lunge){
            double yaw=Math.toRadians(e.rotationYaw),v=age==back?-speed:speed;
            e.motionX=-Math.sin(yaw)*v;e.motionZ=Math.cos(yaw)*v;
        }
    }
}
