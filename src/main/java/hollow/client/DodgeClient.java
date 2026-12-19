package hollow.client;
import hollow.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.*;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class DodgeClient {
    static final KeyBinding key=new KeyBinding("Dash",org.lwjgl.input.Keyboard.KEY_LMENU,"Project Hollow");
    static void init(){ClientRegistry.registerKeyBinding(key);}
    static int down(KeyBinding k){return k.isKeyDown()?1:0;}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        Minecraft mc=Minecraft.getMinecraft();
        GameSettings g=mc.gameSettings;
        if(e.phase==TickEvent.Phase.END)while(key.isPressed()){
            if(mc.currentScreen==null&&mc.inGameHasFocus&&mc.player!=null&&mc.player.isEntityAlive()&&!mc.player.isSpectator())
                Dash.request(down(g.keyBindForward)-down(g.keyBindBack),down(g.keyBindRight)-down(g.keyBindLeft));
        }
    }
}
