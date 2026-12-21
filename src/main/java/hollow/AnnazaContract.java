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
}
