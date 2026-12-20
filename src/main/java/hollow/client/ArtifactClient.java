package hollow.client;
import hollow.Artifacts;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class ArtifactClient {
    @SubscribeEvent public static void models(ModelRegistryEvent event){
        for(Artifacts.Ring r:Artifacts.all())
            ModelLoader.setCustomModelResourceLocation(r,0,new ModelResourceLocation(r.getRegistryName(),"inventory"));
    }
    @SubscribeEvent public static void tooltip(ItemTooltipEvent e){
        if(!(e.getItemStack().getItem() instanceof Artifacts.Ring))return;
        Artifacts.Ring ring=(Artifacts.Ring)e.getItemStack().getItem();
        e.getToolTip().add("§b"+ring.def.rank+"  •  System ring");
        NBTTagCompound n=Artifacts.read(e.getItemStack());
        if(n==null){e.getToolTip().add("§7Rolls on pickup");return;}
        e.getToolTip().add("§a+"+n.getInteger("value")+" "+n.getString("bonus"));
        e.getToolTip().add(n.getBoolean("flawless")?"§6Flawless":"§c-"+n.getInteger("penalty")+" "+n.getString("cost"));
    }
}
