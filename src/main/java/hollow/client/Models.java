package hollow.client;

import hollow.Matter;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class Models {
    static void bind(Item item) {
        ModelLoader.setCustomModelResourceLocation(item,0,new ModelResourceLocation(item.getRegistryName(),"inventory"));
    }
    @SubscribeEvent public static void register(ModelRegistryEvent event) {
        bind(Matter.crystal);
        for(Matter.Kind k:Matter.Kind.values()) bind(Item.getItemFromBlock(k.block));
    }
}
