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
    }
}
