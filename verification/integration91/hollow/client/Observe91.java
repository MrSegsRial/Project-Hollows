package hollow.client;
import hollow.*;
import net.minecraft.inventory.ClickType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import static hollow.client.SystemClient.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class Observe91 {
 static int t;static boolean creative;
 @SubscribeEvent public static void audio(net.minecraftforge.client.event.sound.PlaySoundEvent e){
    String id=e.getSound().getSoundLocation().toString();
    if(id.contains("essence."))System.out.println("SOUND91 "+id);
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
    if(e.phase!=TickEvent.Phase.END||mc.player==null)return;
    if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){mc.player.respawnPlayer();mc.displayGuiScreen(null);return;}
    if(mc.player.capabilities.isCreativeMode!=creative){
        creative=!creative;
        mc.displayGuiScreen(new net.minecraft.client.gui.inventory.GuiInventory(mc.player));
        System.out.println("MODE91 "+creative+" "+mc.player.inventoryContainer.inventorySlots.size());
    }
    if(mc.player.ticksExisted%5==0)for(net.minecraft.entity.Entity a:mc.world.loadedEntityList)if(a instanceof Raider){
        Raider r=(Raider)a;System.out.println("POSE91 "+r.spec.id+" "+r.action()+" "+r.age());
    }
    if(t==0&&!(mc.player.inventory.getStackInSlot(5).getItem() instanceof Artifacts.Ring))return;
    if(++t==5)mc.displayGuiScreen(new net.minecraft.client.gui.inventory.GuiInventory(mc.player));
    if(mc.player.openContainer instanceof EquipmentWindow){
        int id=mc.player.openContainer.windowId;
        if(t>=30&&t<60&&t%5==0){
            int i=(t-30)/5;
            mc.playerController.windowClick(id,36+i,0,ClickType.PICKUP,mc.player);
            mc.playerController.windowClick(id,46+i,0,ClickType.PICKUP,mc.player);
        }
        if(t==70||t>95)mc.player.closeScreen();
    }
 }
}
