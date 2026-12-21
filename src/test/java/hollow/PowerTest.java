package hollow;

import hollow.api.Powers.*;
import static hollow.api.Powers.has;
import java.util.*;
import net.minecraft.util.ResourceLocation;
import static org.junit.Assert.*;
import org.junit.Test;

public class PowerTest {
    private static Source source(Origin kind,ResourceLocation affinity){
        return new Source(){
            final UUID key=UUID.randomUUID();
            public ResourceLocation id(){return new ResourceLocation("example","module");}
            public UUID instance(){return key;}
            public Origin origin(){return kind;}
            public Collection<Attribute> attributes(){
                return Collections.singletonList(new Attribute(){
                    public ResourceLocation id(){return affinity;}
                    public double value(){return 1;}
                });
            }
            public Collection<Modifier> modifiers(){return Collections.emptyList();}
            public Collection<Ability> abilities(){return Collections.emptyList();}
        };
    }

    @Test public void independentSources(){
        ResourceLocation fire=new ResourceLocation("example","fire");
        ResourceLocation ice=new ResourceLocation("example","ice");
        Source blade=source(Origin.WEAPON,fire),disc=source(Origin.EQUIPMENT,ice);
        Context ctx=new Context(){
            public Source granting(){return blade;}
            public Collection<Source> active(){return Arrays.asList(blade,disc);}
            public int available(ResourceLocation r){return 0;}
            public int remainingTicks(UUID s,ResourceLocation a){return 0;}
        };
        assertTrue(has(fire,true).and(has(ice,false)).allows(ctx));
        assertFalse(has(ice,true).allows(ctx));
        assertTrue(has(ice,true).or(has(fire,true)).allows(ctx));
    }
}
