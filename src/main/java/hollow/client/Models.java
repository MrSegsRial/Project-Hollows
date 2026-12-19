package hollow.client;

import hollow.Matter;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.client.model.obj.OBJLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class Models {
    @SubscribeEvent public static void stitch(net.minecraftforge.client.event.TextureStitchEvent.Pre event) {
        EtherSprite.register(event.getMap());
    }
    @SubscribeEvent public static void register(ModelRegistryEvent event) {
        OBJLoader.INSTANCE.addDomain("projecthollow");
        ModelLoader.setCustomModelResourceLocation(Matter.crystal,0,
            new ModelResourceLocation(Matter.crystal.getRegistryName(),"inventory"));
        for(Matter.Kind k:Matter.TYPES) {
            ModelLoader.setCustomStateMapper(k.block,new StateMapperBase() {
                @Override protected ModelResourceLocation getModelResourceLocation(IBlockState state) {
                    int m=k.block.getMetaFromState(state)%k.variants();
                    String name=k.part()?"ether_formation":k.key();
                    return new ModelResourceLocation("projecthollow:"+name,k.variants()==1?"normal":"style="+m);
                }
            });
            if(k.part() || k==Matter.Kind.WATER) continue;
            Item item=Item.getItemFromBlock(k.block);
            for(int i=0;i<k.variants();i++) {
                String name=k.key()+(k.dye() || k==Matter.Kind.FLOWER || k==Matter.Kind.MUSHROOM?"_"+i:"");
                ModelLoader.setCustomModelResourceLocation(item,i,new ModelResourceLocation("projecthollow:"+name,"inventory"));
            }
        }
    }
}
