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
        add(event,"black_death_annaza","step dash brake armor retreat breath phase_breath hurt fall awaken vanish appear rush swing snap orbit feint phase charge verdict cross clash sever cut_l cut_r guard fracture pierce");
        add(event,"irradiant_avian","idle detect aggression attack heavy_attack hurt death walk run wing takeoff landing radiance spawn");
        add(event,"irradiant_heavy","idle detect aggression attack heavy_attack hurt death walk run charge sprint charge_step brake impact slam radiance spawn");
        add(event,"irradiant_humanoid","idle detect aggression attack heavy_attack hurt death walk run radiance spawn");
        add(event,"irradiant_hunter","idle detect aggression attack heavy_attack hurt death walk run lunge rapid radiance spawn");
        add(event,"irradiant_quadruped","idle detect aggression attack heavy_attack hurt death walk run charge radiance spawn");
        add(event,"petra_avian","idle detect aggression attack heavy_attack hurt death walk run wing takeoff landing");
        add(event,"petra_heavy","idle detect aggression attack heavy_attack hurt death walk run charge sprint charge_step brake impact slam");
        add(event,"petra_humanoid","idle detect aggression attack heavy_attack hurt death walk run");
        add(event,"petra_hunter","idle detect aggression attack heavy_attack hurt death walk run lunge rapid");
        add(event,"petra_quadruped","idle detect aggression attack heavy_attack hurt death walk run charge");
        add(event,"inverto_humanoid","idle detect aggression attack heavy_attack hurt death walk run spawn fragment reassemble disappear reappear teleport_attack distortion_windup");
        add(event,"inverto_quadruped","idle detect aggression attack heavy_attack hurt death walk run charge spawn fragment reassemble disappear reappear teleport_attack distortion_windup");
        add(event,"inverto_hunter","idle detect aggression attack heavy_attack hurt death walk run lunge rapid spawn fragment reassemble disappear reappear teleport_attack distortion_windup");
        add(event,"inverto_heavy","idle detect aggression attack heavy_attack hurt death walk run charge sprint charge_step brake impact slam spawn fragment reassemble disappear reappear teleport_attack distortion_windup");
        add(event,"inverto_avian","idle detect aggression attack heavy_attack hurt death walk run wing takeoff landing spawn fragment reassemble disappear reappear teleport_attack distortion_windup");
        add(event,"cacophony_humanoid","idle detect aggression hurt spawn death walk run attack heavy_attack buildup expand sonic_pulse_wind sonic_pulse sustained_wind sustained resonance_overload_wind resonance_overload rib_chorus_wind rib_chorus attack_wind heavy_attack_wind recovery");
        add(event,"cacophony_quadruped","idle detect aggression hurt spawn death walk run attack heavy_attack charge buildup expand sonic_pulse_wind sonic_pulse sustained_wind sustained resonance_overload_wind resonance_overload howl_wind howl pounce_wind pounce attack_wind heavy_attack_wind charge_hit recovery");
        add(event,"cacophony_hunter","idle detect aggression hurt spawn death walk run attack heavy_attack rapid lunge buildup expand sonic_pulse_wind sonic_pulse sustained_wind sustained resonance_overload_wind resonance_overload fork_lunge_wind fork_lunge blade_trill_wind blade_trill attack_wind heavy_attack_wind lunge_wind rapid_wind recovery");
        add(event,"cacophony_heavy","idle detect aggression hurt spawn death walk run attack heavy_attack slam charge sprint charge_step brake buildup expand sonic_pulse_wind sonic_pulse sustained_wind sustained resonance_overload_wind resonance_overload shockwave_wind shockwave seismic_chord_wind seismic_chord attack_wind heavy_attack_wind slam_wind recovery");
        add(event,"cacophony_avian","idle detect aggression hurt spawn death walk run attack heavy_attack wing takeoff landing buildup expand sonic_pulse_wind sonic_pulse sustained_wind sustained resonance_overload_wind resonance_overload sonic_scream_wind sonic_scream aerial_dive_wind aerial_dive attack_wind heavy_attack_wind recovery");
        add(event,"miasma_humanoid","idle detect aggression hurt spawn death walk run attack heavy_attack buildup growth contraction convulsion discharge_wind discharge tendon_snap_wind tendon_snap raking_frenzy_wind raking_frenzy attack_wind heavy_attack_wind recovery");
        add(event,"miasma_quadruped","idle detect aggression hurt spawn death walk run attack heavy_attack charge buildup growth contraction convulsion discharge_wind discharge pounce_wind pounce jaw_lunge_wind jaw_lunge attack_wind heavy_attack_wind charge_hit recovery");
        add(event,"miasma_hunter","idle detect aggression hurt spawn death walk run attack heavy_attack rapid lunge buildup growth contraction convulsion discharge_wind discharge saw_cross_wind saw_cross hook_thrust_wind hook_thrust attack_wind heavy_attack_wind lunge_wind rapid_wind recovery");
        add(event,"miasma_heavy","idle detect aggression hurt spawn death walk run attack heavy_attack slam charge sprint charge_step brake buildup growth contraction convulsion discharge_wind discharge carapace_crush_wind carapace_crush brood_heave_wind brood_heave attack_wind heavy_attack_wind slam_wind recovery");
        add(event,"miasma_avian","idle detect aggression hurt spawn death walk run attack heavy_attack wing takeoff landing buildup growth contraction convulsion discharge_wind discharge talon_dive_wind talon_dive wing_shear_wind wing_shear attack_wind heavy_attack_wind recovery");
        add(event,"nilak_humanoid","idle detect aggression hurt spawn death walk run attack heavy_attack buildup expansion compression thermal_fracture glacial_discharge_wind glacial_discharge rime_rake_wind rime_rake split_claw_wind split_claw attack_wind heavy_attack_wind recovery");
        add(event,"nilak_quadruped","idle detect aggression hurt spawn death walk run attack heavy_attack charge buildup expansion compression thermal_fracture glacial_discharge_wind glacial_discharge ice_pounce_wind ice_pounce fang_lunge_wind fang_lunge attack_wind heavy_attack_wind charge_hit recovery");
        add(event,"nilak_hunter","idle detect aggression hurt spawn death walk run attack heavy_attack rapid lunge buildup expansion compression thermal_fracture glacial_discharge_wind glacial_discharge edge_flurry_wind edge_flurry lance_dash_wind lance_dash attack_wind heavy_attack_wind lunge_wind rapid_wind recovery");
        add(event,"nilak_heavy","idle detect aggression hurt spawn death walk run attack heavy_attack slam charge sprint charge_step brake buildup expansion compression thermal_fracture glacial_discharge_wind glacial_discharge shelf_crush_wind shelf_crush fault_slam_wind fault_slam attack_wind heavy_attack_wind slam_wind recovery");
        add(event,"nilak_avian","idle detect aggression hurt spawn death walk run attack heavy_attack wing takeoff landing buildup expansion compression thermal_fracture glacial_discharge_wind glacial_discharge frost_dive_wind frost_dive wing_cut_wind wing_cut attack_wind heavy_attack_wind recovery");
    }
}
