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
            ResourceLocation id = new ResourceLocation("projecthollow", species + "." + cue);
            event.getRegistry().register(new SoundEvent(id).setRegistryName(id));
        }
    }

    @SubscribeEvent
    public static void register(RegistryEvent.Register<SoundEvent> event) {
        String common = "idle detect aggression attack heavy_attack hurt death walk run";
        add(event, "petra_humanoid", common);
        add(event, "petra_quadruped", common + " charge");
        add(event, "petra_hunter", common + " lunge rapid");
        add(event, "petra_heavy", common + " charge sprint charge_step brake impact slam");
        add(event, "petra_avian", common + " wing takeoff landing");

        String radiant = common + " spawn radiance";
        add(event, "irradiant_humanoid", radiant);
        add(event, "irradiant_quadruped", radiant + " charge");
        add(event, "irradiant_hunter", radiant + " lunge rapid");
        add(event, "irradiant_heavy", radiant + " charge sprint charge_step brake impact slam");
        add(event, "irradiant_avian", radiant + " wing takeoff landing");

        String spatial = common + " spawn fragment reassemble disappear reappear teleport_attack distortion_windup";
        add(event, "inverto_humanoid", spatial);
        add(event, "inverto_quadruped", spatial + " charge");
        add(event, "inverto_hunter", spatial + " lunge rapid");
        add(event, "inverto_heavy", spatial + " charge sprint charge_step brake impact slam");
        add(event, "inverto_avian", spatial + " wing takeoff landing");

        String acoustic = common + " spawn buildup expand recovery sonic_pulse sonic_pulse_wind sustained sustained_wind resonance_overload resonance_overload_wind attack_wind heavy_attack_wind";
        add(event, "cacophony_humanoid", acoustic + " rib_chorus rib_chorus_wind");
        add(event, "cacophony_quadruped", acoustic + " howl howl_wind pounce pounce_wind charge charge_hit");
        add(event, "cacophony_hunter", acoustic + " fork_lunge fork_lunge_wind blade_trill blade_trill_wind lunge lunge_wind rapid rapid_wind");
        add(event, "cacophony_heavy", acoustic + " slam slam_wind shockwave shockwave_wind seismic_chord seismic_chord_wind charge sprint charge_step brake");
        add(event, "cacophony_avian", acoustic + " wing takeoff landing sonic_scream sonic_scream_wind aerial_dive aerial_dive_wind");
    }
}
