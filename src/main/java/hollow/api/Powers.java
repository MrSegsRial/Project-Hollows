package hollow.api;

import java.util.*;
import net.minecraft.util.ResourceLocation;

/** Read-only contracts for a future server-side loadout resolver. No combat effects here. */
public final class Powers {
    private Powers(){}
    public enum Origin { SYSTEM, EQUIPMENT, WEAPON }
    public enum Operation { ADD, MULTIPLY_BASE, MULTIPLY_TOTAL }

    public interface Source {
        ResourceLocation id();
        UUID instance();
        Origin origin();
        Collection<? extends Attribute> attributes();
        Collection<? extends Modifier> modifiers();
        Collection<? extends Ability> abilities();
    }

    public interface Attribute {
        ResourceLocation id();
        double value();
    }

    public interface Modifier {
        ResourceLocation id();
        ResourceLocation target();
        Operation operation();
        double amount();
    }

    public interface Ability {
        ResourceLocation id();
        Requirement requirement();
        int cooldownTicks();
        Map<ResourceLocation,Integer> costs();
    }

    /** The caller supplies current sources, including the granting source, after server validation. */
    public interface Context {
        Source granting();
        Collection<? extends Source> active();
        int available(ResourceLocation resource);
        int remainingTicks(UUID sourceInstance,ResourceLocation ability);
    }

    @FunctionalInterface public interface Requirement {
        boolean allows(Context context);
        default Requirement and(Requirement other){return ctx->allows(ctx) && other.allows(ctx);}
        default Requirement or(Requirement other){return ctx->allows(ctx) || other.allows(ctx);}
    }

    /** A positive affinity on any active source qualifies, unless restricted to the granting item. */
    public static Requirement has(ResourceLocation attribute,boolean grantingOnly){
        return ctx->{
            for(Source source:ctx.active()){
                if(grantingOnly && !ctx.granting().instance().equals(source.instance()))continue;
                for(Attribute a:source.attributes())
                    if(attribute.equals(a.id()) && a.value()>0)return true;
            }
            return false;
        };
    }
}
