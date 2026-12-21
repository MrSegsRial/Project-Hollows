package hollow.client;
import hollow.Artifacts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.item.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class RingProbe {
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        Minecraft mc=Minecraft.getMinecraft();
        if(!(mc.currentScreen instanceof GuiMainMenu)||e.phase!=TickEvent.Phase.END)return;
        ItemModelMesher m=mc.getRenderItem().getItemModelMesher();
        int count=0;
        for(Artifacts.Ring r:Artifacts.all()){
            ItemStack s=Artifacts.create(r.def.id,new java.util.Random(count),false);
            ItemStack copy=new ItemStack(s.serializeNBT());
            if(Item.REGISTRY.getObject(r.getRegistryName())!=r||copy.getItem()!=r||
               !Artifacts.read(s).equals(Artifacts.read(copy))||
               m.getItemModel(s)==m.getModelManager().getMissingModel()||
               m.getItemModel(s).getParticleTexture().getIconName().contains("missing"))
                throw new AssertionError(r.def.id);
            count++;
        }
        if(count!=142)throw new AssertionError(count);
        System.out.println("ARTIFACT CHECK PASS "+count);
        mc.shutdown();
    }
}
