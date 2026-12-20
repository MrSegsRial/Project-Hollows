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

        String organic = common + " spawn buildup growth contraction convulsion discharge_wind discharge attack_wind heavy_attack_wind recovery";
        add(event, "miasma_humanoid", organic + " tendon_snap_wind tendon_snap raking_frenzy_wind raking_frenzy");
        add(event, "miasma_quadruped", organic + " charge charge_hit pounce_wind pounce jaw_lunge_wind jaw_lunge");
        add(event, "miasma_hunter", organic + " rapid lunge lunge_wind rapid_wind saw_cross_wind saw_cross hook_thrust_wind hook_thrust");
        add(event, "miasma_heavy", organic + " slam charge sprint charge_step brake slam_wind carapace_crush_wind carapace_crush brood_heave_wind brood_heave");
        add(event, "miasma_avian", organic + " wing takeoff landing talon_dive_wind talon_dive wing_shear_wind wing_shear");

        String glacial = common + " spawn buildup expansion compression thermal_fracture glacial_discharge_wind glacial_discharge attack_wind heavy_attack_wind recovery";
        add(event, "nilak_humanoid", glacial + " rime_rake rime_rake_wind split_claw split_claw_wind");
        add(event, "nilak_quadruped", glacial + " charge charge_hit fang_lunge fang_lunge_wind ice_pounce ice_pounce_wind");
        add(event, "nilak_hunter", glacial + " edge_flurry edge_flurry_wind lance_dash lance_dash_wind lunge lunge_wind rapid rapid_wind");
        add(event, "nilak_heavy", glacial + " brake charge charge_step fault_slam fault_slam_wind shelf_crush shelf_crush_wind slam slam_wind sprint");
        add(event, "nilak_avian", glacial + " frost_dive frost_dive_wind landing takeoff wing wing_cut wing_cut_wind");

        add(event, "black_death_annaza", "step dash brake armor retreat breath phase_breath hurt fall awaken vanish appear rush swing snap orbit feint phase charge verdict cross clash sever cut_l cut_r guard fracture pierce silk furnace kindle lunar crucible launch vacuum spire rift embers steel firebind ascension sentence beat_1 beat_2 beat_3 beat_4 beat_5 beat_6 beat_7 beat_8");
    }
}
