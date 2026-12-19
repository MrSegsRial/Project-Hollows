package projecthollow.audio;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "projecthollow")
public final class SoundRegistration {
    private static void add(RegistryEvent.Register<SoundEvent> event, String species, String names) {
        for (String cue : names.split(" ")) {
            ResourceLocation id = new ResourceLocation("projecthollow", "petra_" + species + "." + cue);
            event.getRegistry().register(new SoundEvent(id).setRegistryName(id));
        }
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<SoundEvent> event) {
        String common = "idle detect aggression attack heavy_attack hurt death walk run";
        add(event, "humanoid", common);
        add(event, "quadruped", common + " charge");
        add(event, "hunter", common + " lunge rapid");
        add(event, "heavy", common + " charge sprint charge_step brake impact slam");
        add(event, "avian", common + " wing takeoff landing");
    }
}
