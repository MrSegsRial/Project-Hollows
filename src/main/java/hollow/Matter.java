package hollow;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Matter {
    public enum Kind {
        DIRT(Material.GROUND,.8f,"shovel",0),
        GRASS(Material.GRASS,.9f,"shovel",0),
        STONE(Material.ROCK,2.5f,"pickaxe",1),
        COBBLESTONE(Material.ROCK,2.8f,"pickaxe",1),
        SAND(Material.SAND,.7f,"shovel",0),
        LOG(Material.WOOD,2.6f,"axe",0),
        LEAVES(Material.LEAVES,.35f,"shears",0),
        ORE(Material.ROCK,4,"pickaxe",2),
        FORMATION(Material.GLASS,1.2f,"pickaxe",1);

        final Material material;
        final float hardness;
        final String tool;
        final int tier;
        public EtherBlock block;
        Kind(Material material,float hardness,String tool,int tier) {
            this.material=material;
            this.hardness=hardness;
            this.tool=tool;
            this.tier=tier;
        }
        int value(int[] values) {
            return ordinal()<values.length?Math.min(1000000,Math.max(0,values[ordinal()])):0;
        }
        String key() { return "ether_"+name().toLowerCase(Locale.ROOT); }
    }

    public static Item crystal;

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> event) {
        for(Kind k:Kind.values()) event.getRegistry().register(k.block=new EtherBlock(k));
    }

    @SubscribeEvent public static void items(RegistryEvent.Register<Item> event) {
        crystal=new Item().setTranslationKey("projecthollow.ether_crystal").setCreativeTab(CreativeTabs.MATERIALS);
        event.getRegistry().register(crystal.setRegistryName("projecthollow","ether_crystal"));
        for(Kind k:Kind.values()) event.getRegistry().register(new ItemBlock(k.block).setRegistryName(k.block.getRegistryName()));
    }

    static Kind source(Block b) {
        if(b==Blocks.DIRT) return Kind.DIRT;
        if(b==Blocks.GRASS) return Kind.GRASS;
        if(b==Blocks.STONE) return Kind.STONE;
        if(b==Blocks.COBBLESTONE) return Kind.COBBLESTONE;
        if(b==Blocks.SAND) return Kind.SAND;
        if(b==Blocks.LOG || b==Blocks.LOG2) return Kind.LOG;
        if(b==Blocks.LEAVES || b==Blocks.LEAVES2) return Kind.LEAVES;
        return null;
    }

    public static final class EtherBlock extends Block {
        final Kind kind;
        EtherBlock(Kind k) {
            super(k.material);
            kind=k;
            setRegistryName("projecthollow",k.key());
            setTranslationKey("projecthollow."+k.key());
            setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
            setHardness(k.hardness);
            setResistance(k.hardness*3);
            setHarvestLevel(k.tool,k.tier);
            setSoundType(k==Kind.LOG?SoundType.WOOD:k==Kind.SAND?SoundType.SAND:
                k==Kind.FORMATION?SoundType.GLASS:k==Kind.LEAVES || k==Kind.GRASS?SoundType.PLANT:
                k==Kind.DIRT?SoundType.GROUND:SoundType.STONE);
            if(k==Kind.FORMATION || k==Kind.LEAVES) setLightOpacity(0);
            if(k==Kind.FORMATION) setLightLevel(.55f);
        }
        public boolean isOpaqueCube(IBlockState s) { return kind!=Kind.FORMATION && kind!=Kind.LEAVES; }
        public boolean isFullCube(IBlockState s) { return kind!=Kind.FORMATION; }
        public BlockRenderLayer getRenderLayer() {
            return kind==Kind.LEAVES?BlockRenderLayer.CUTOUT_MIPPED:BlockRenderLayer.SOLID;
        }
        public AxisAlignedBB getBoundingBox(IBlockState s,IBlockAccess w,BlockPos p) {
            return kind==Kind.FORMATION?new AxisAlignedBB(.125,0,.125,.875,.875,.875):FULL_BLOCK_AABB;
        }
        public Item getItemDropped(IBlockState s,Random r,int fortune) {
            if(kind==Kind.ORE || kind==Kind.FORMATION) return crystal;
            return Item.getItemFromBlock(kind==Kind.STONE?Kind.COBBLESTONE.block:this);
        }
        public int quantityDropped(Random r) { return kind==Kind.ORE?2+r.nextInt(3):1; }
        public void onBlockAdded(World w,BlockPos p,IBlockState s) {
            super.onBlockAdded(w,p,s);
            if(!w.isRemote && w.provider.getDimension()==0) Residue.at(w.getChunk(p)).put(p,kind);
        }
        public void breakBlock(World w,BlockPos p,IBlockState s) {
            if(!w.isRemote && w.provider.getDimension()==0) Residue.at(w.getChunk(p)).put(p,null);
            super.breakBlock(w,p,s);
        }
    }
}
