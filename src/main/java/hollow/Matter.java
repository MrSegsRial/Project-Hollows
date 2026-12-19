package hollow;

import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.*;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraftforge.fluids.*;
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
        FORMATION(Material.GLASS,1.2f,"pickaxe",1),
        GRANITE(STONE),
        POLISHED_GRANITE(STONE),
        DIORITE(STONE),
        POLISHED_DIORITE(STONE),
        ANDESITE(STONE),
        POLISHED_ANDESITE(STONE),
        SANDSTONE(STONE),
        RED_SANDSTONE(STONE),
        MOSSY_COBBLESTONE(STONE),
        GRAVEL(SAND),
        CLAY(DIRT),
        COARSE_DIRT(DIRT),
        PODZOL(DIRT),
        MYCELIUM(DIRT),
        RED_SAND(SAND),
        TALL_GRASS(Material.PLANTS,.15f,"shears",0),
        FLOWER(Material.PLANTS,.15f,"shears",0),
        VINE(Material.PLANTS,.15f,"shears",0),
        MUSHROOM(Material.PLANTS,.15f,"shears",0),
        FERN(Material.PLANTS,.15f,"shears",0),
        DOUBLE_PLANT(Material.PLANTS,.15f,"shears",0),
        SPRUCE_LOG(LOG),
        BIRCH_LOG(LOG),
        JUNGLE_LOG(LOG),
        ACACIA_LOG(LOG),
        DARK_OAK_LOG(LOG),
        SPRUCE_LEAVES(LEAVES),
        BIRCH_LEAVES(LEAVES),
        JUNGLE_LEAVES(LEAVES),
        ACACIA_LEAVES(LEAVES),
        DARK_OAK_LEAVES(LEAVES),
        OAK_PLANKS(LOG),
        SPRUCE_PLANKS(LOG),
        BIRCH_PLANKS(LOG),
        JUNGLE_PLANKS(LOG),
        ACACIA_PLANKS(LOG),
        DARK_OAK_PLANKS(LOG),
        STONE_BRICKS(STONE),
        MOSSY_STONE_BRICKS(STONE),
        CRACKED_STONE_BRICKS(STONE),
        CHISELED_STONE_BRICKS(STONE),
        BRICKS(STONE),
        CONCRETE(STONE),
        TERRACOTTA(STONE),
        HARDENED_CLAY(STONE),
        COAL_ORE(Material.ROCK,3.5f,"pickaxe",0),
        IRON_ORE(Material.ROCK,3.5f,"pickaxe",1),
        GOLD_ORE(Material.ROCK,3.5f,"pickaxe",2),
        DIAMOND_ORE(Material.ROCK,3.5f,"pickaxe",2),
        REDSTONE_ORE(Material.ROCK,3.5f,"pickaxe",2),
        LAPIS_ORE(Material.ROCK,3.5f,"pickaxe",1),
        EMERALD_ORE(Material.ROCK,3.5f,"pickaxe",2),
        WATER(Material.WATER,100,"",0),
        STAGE_1(FORMATION),
        STAGE_2(FORMATION),
        STAGE_3(FORMATION),
        STAGE_4(FORMATION),
        STAGE_5(FORMATION);

        final Material material;
        final float hardness;
        final String tool;
        final int tier;
        public Block block;

        Kind(Kind k) { this(k.material,k.hardness,k.tool,k.tier); }
        Kind(Material material,float hardness,String tool,int tier) {
            this.material=material;
            this.hardness=hardness;
            this.tool=tool;
            this.tier=tier;
        }
        static int setting(int[] values,int i) {
            return i>=0 && i<values.length?Math.min(1000000,Math.max(0,values[i])):0;
        }
        int value(int[] values) {
            if(part()) return setting(HollowConfig.stageRate,ordinal()-STAGE_1.ordinal());
            if(ordinal()<9) return setting(values,ordinal());
            int[] extra=values==HollowConfig.reward?HollowConfig.expandedReward:
                values==HollowConfig.chancePercent?HollowConfig.expandedChance:HollowConfig.expandedRate;
            return setting(extra,ordinal()-9);
        }
        public boolean part() { return ordinal()>=STAGE_1.ordinal(); }
        public boolean log() { return this==LOG || name().endsWith("_LOG"); }
        public boolean dye() { return this==CONCRETE || this==TERRACOTTA; }
        public boolean plant() { return material==Material.PLANTS; }
        public boolean mineral() { return ordinal()>=COAL_ORE.ordinal() && ordinal()<=EMERALD_ORE.ordinal(); }
        public int variants() {
            if(log() || dye() || this==VINE || this==DOUBLE_PLANT) return 16;
            if(this==FLOWER) return 10;
            return this==MUSHROOM?2:1;
        }
        public String key() { return "ether_"+name().toLowerCase(Locale.ROOT); }
        int meta(IBlockState state) {
            int m=state.getBlock().getMetaFromState(state);
            if(log()) return m&12;
            if(this==FLOWER) return state.getBlock()==Blocks.YELLOW_FLOWER?9:m;
            if(this==MUSHROOM) return state.getBlock()==Blocks.RED_MUSHROOM?1:0;
            if(this==WATER) return Math.min(7,m);
            return variants()>1?m:0;
        }
    }

    public static final Kind[] TYPES=Kind.values();
    public static final PropertyInteger STYLE=PropertyInteger.create("style",0,15);
    public static Item crystal;
    static ResourceLocation texture(String name) { return new ResourceLocation("projecthollow","blocks/ether_"+name); }
    public static final Fluid WATER=new Fluid("projecthollow_ether_water",texture("still"),texture("flow"));

    @SubscribeEvent public static void blocks(RegistryEvent.Register<Block> event) {
        FluidRegistry.registerFluid(WATER);
        for(Kind k:TYPES) {
            k.block=k==Kind.WATER?new Water():k.part()?new CrystalPart(k):new EtherBlock(k);
            event.getRegistry().register(k.block);
        }
    }

    @SubscribeEvent public static void items(RegistryEvent.Register<Item> event) {
        crystal=new Item().setTranslationKey("projecthollow.ether_crystal").setCreativeTab(CreativeTabs.MATERIALS);
        event.getRegistry().register(crystal.setRegistryName("projecthollow","ether_crystal"));
        for(Kind k:TYPES) if(!k.part() && k!=Kind.WATER) {
            ItemBlock item=new ItemBlock(k.block) {
                @Override public int getMetadata(int meta) { return meta&15; }
            };
            item.setHasSubtypes(k.variants()>1);
            event.getRegistry().register(item.setRegistryName(k.block.getRegistryName()));
        }
    }

    private static Block[] minerals() {
        return new Block[]{Blocks.COAL_ORE,Blocks.IRON_ORE,Blocks.GOLD_ORE,Blocks.DIAMOND_ORE,
            Blocks.REDSTONE_ORE,Blocks.LAPIS_ORE,Blocks.EMERALD_ORE};
    }

    static Kind source(IBlockState state) {
        Block b=state.getBlock();
        if(b.getRegistryName()==null||!"minecraft".equals(b.getRegistryName().getNamespace()))return null;
        int m=b.getMetaFromState(state);
        if(b==Blocks.STONE) return m==0?Kind.STONE:TYPES[Kind.GRANITE.ordinal()+m-1];
        if(b==Blocks.DIRT) return m==1?Kind.COARSE_DIRT:m==2?Kind.PODZOL:Kind.DIRT;
        if(b==Blocks.GRASS) return Kind.GRASS;
        if(b==Blocks.COBBLESTONE) return Kind.COBBLESTONE;
        if(b==Blocks.MOSSY_COBBLESTONE) return Kind.MOSSY_COBBLESTONE;
        if(b==Blocks.SAND) return m==1?Kind.RED_SAND:Kind.SAND;
        if(b==Blocks.SANDSTONE) return Kind.SANDSTONE;
        if(b==Blocks.RED_SANDSTONE) return Kind.RED_SANDSTONE;
        if(b==Blocks.GRAVEL) return Kind.GRAVEL;
        if(b==Blocks.CLAY) return Kind.CLAY;
        if(b==Blocks.MYCELIUM) return Kind.MYCELIUM;
        if(b==Blocks.TALLGRASS) return m==2?Kind.FERN:Kind.TALL_GRASS;
        if(b==Blocks.RED_FLOWER || b==Blocks.YELLOW_FLOWER) return Kind.FLOWER;
        if(b==Blocks.VINE) return Kind.VINE;
        if(b==Blocks.RED_MUSHROOM || b==Blocks.BROWN_MUSHROOM) return Kind.MUSHROOM;
        if(b==Blocks.DOUBLE_PLANT) return Kind.DOUBLE_PLANT;
        if(b==Blocks.PLANKS) return TYPES[Kind.OAK_PLANKS.ordinal()+m];
        if(b==Blocks.LOG || b==Blocks.LOG2 || b==Blocks.LEAVES || b==Blocks.LEAVES2) {
            boolean log=b==Blocks.LOG || b==Blocks.LOG2;
            int wood=(m&3)+(b==Blocks.LOG2 || b==Blocks.LEAVES2?4:0);
            if(wood==0) return log?Kind.LOG:Kind.LEAVES;
            return TYPES[(log?Kind.SPRUCE_LOG:Kind.SPRUCE_LEAVES).ordinal()+wood-1];
        }
        if(b==Blocks.STONEBRICK) return TYPES[Kind.STONE_BRICKS.ordinal()+m];
        if(b==Blocks.BRICK_BLOCK) return Kind.BRICKS;
        if(b==Blocks.CONCRETE) return Kind.CONCRETE;
        if(b==Blocks.STAINED_HARDENED_CLAY) return Kind.TERRACOTTA;
        if(b==Blocks.HARDENED_CLAY) return Kind.HARDENED_CLAY;
        if(b==Blocks.WATER || b==Blocks.FLOWING_WATER) return Kind.WATER;
        if(b==Blocks.LIT_REDSTONE_ORE) return Kind.REDSTONE_ORE;
        int i=0;
        for(Block mineral:minerals()) {
            if(b==mineral) return TYPES[Kind.COAL_ORE.ordinal()+i];
            i++;
        }
        return null;
    }

    static Kind kind(Block b) {
        if(b instanceof EtherBlock) return ((EtherBlock)b).kind;
        return b instanceof Water?Kind.WATER:null;
    }

    // Sync the changed cell without triggering vanilla observer reads across unloaded borders.
    static final int SYNC_CELL=2|16;

    static void index(World w,BlockPos p,Kind type) {
        if(!w.isRemote && w.provider.getDimension()==0) Residue.at(w.getChunk(p)).put(p,type);
    }

    static final class Water extends BlockFluidClassic {
        Water() {
            super(Matter.WATER,Material.WATER);
            setRegistryName("projecthollow",Kind.WATER.key());
            setTranslationKey("projecthollow.ether_water");
            canCreateSources=false;
        }
        public boolean canDisplace(IBlockAccess w,BlockPos p) {
            return w.getBlockState(p).getMaterial()==Material.AIR;
        }
        public boolean displaceIfPossible(World w,BlockPos p) { return canDisplace(w,p); }
        @Override public void onBlockAdded(World w,BlockPos p,IBlockState state) {
            super.onBlockAdded(w,p,state);
            index(w,p,Kind.WATER);
        }
        @Override public void breakBlock(World w,BlockPos p,IBlockState s) {
            index(w,p,null);
            super.breakBlock(w,p,s);
        }
    }

    public static class EtherBlock extends Block {
        final Kind kind;
        EtherBlock(Kind k) {
            super(k.material);
            kind=k;
            setRegistryName("projecthollow",k.key());
            setTranslationKey("projecthollow."+k.key());
            setDefaultState(blockState.getBaseState().withProperty(STYLE,0));
            if(!k.part()) setCreativeTab(CreativeTabs.BUILDING_BLOCKS);
            setHardness(k.hardness);
            setResistance(k.hardness*3);
            setHarvestLevel(k.tool,k.tier);
            setSoundType(k.material==Material.WOOD?SoundType.WOOD:k.material==Material.SAND?SoundType.SAND:
                k.material==Material.GLASS?SoundType.GLASS:k.material==Material.LEAVES || k==Kind.GRASS || k.plant()?SoundType.PLANT:
                k.material==Material.GROUND?SoundType.GROUND:SoundType.STONE);
            if(!isOpaqueCube(getDefaultState())) setLightOpacity(0);
            if(k==Kind.FORMATION || k.part()) setLightLevel(.55f);
        }
        protected BlockStateContainer createBlockState() { return new BlockStateContainer(this,STYLE); }
        public int getMetaFromState(IBlockState state) { return state.getValue(STYLE); }
        public IBlockState getStateFromMeta(int m) { return getDefaultState().withProperty(STYLE,m%kind.variants()); }
        public int damageDropped(IBlockState s) { return getMetaFromState(s); }
        public boolean isOpaqueCube(IBlockState s) { return isFullCube(s) && material!=Material.LEAVES; }
        public boolean isFullCube(IBlockState s) { return material!=Material.GLASS && material!=Material.PLANTS; }
        public BlockRenderLayer getRenderLayer() {
            return kind.plant() || material==Material.LEAVES?BlockRenderLayer.CUTOUT_MIPPED:BlockRenderLayer.SOLID;
        }
        public AxisAlignedBB getCollisionBoundingBox(IBlockState s,IBlockAccess w,BlockPos p) {
            return kind.plant()?NULL_AABB:super.getCollisionBoundingBox(s,w,p);
        }
        public AxisAlignedBB getBoundingBox(IBlockState s,IBlockAccess w,BlockPos p) {
            return kind==Kind.FORMATION?new AxisAlignedBB(.125,0,.125,.875,.875,.875):FULL_BLOCK_AABB;
        }
        public Item getItemDropped(IBlockState s,Random r,int fortune) {
            if(kind==Kind.ORE || kind==Kind.FORMATION) return crystal;
            return Item.getItemFromBlock(kind==Kind.STONE?Kind.COBBLESTONE.block:this);
        }
        private Block original() { return minerals()[kind.ordinal()-Kind.COAL_ORE.ordinal()]; }
        public void getDrops(NonNullList<ItemStack> drops,IBlockAccess w,BlockPos p,IBlockState s,int fortune) {
            if(!kind.mineral()) { super.getDrops(drops,w,p,s,fortune); return; }
            Block ore=original();
            ore.getDrops(drops,w,p,ore.getDefaultState(),fortune);
            if(w instanceof World && ((World)w).rand.nextInt(1000)<HollowConfig.mineralBonusPermille)
                drops.add(new ItemStack(crystal));
        }
        public int getExpDrop(IBlockState s,IBlockAccess w,BlockPos p,int fortune) {
            return kind.mineral()?original().getExpDrop(original().getDefaultState(),w,p,fortune):0;
        }
        public int quantityDropped(Random r) { return kind==Kind.ORE?2+r.nextInt(3):1; }
        public void onBlockAdded(World w,BlockPos p,IBlockState s) {
            super.onBlockAdded(w,p,s);
            index(w,p,kind);
        }
        public void breakBlock(World w,BlockPos p,IBlockState s) {
            index(w,p,null);
            super.breakBlock(w,p,s);
        }
    }
}
