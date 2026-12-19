package hollow;

import java.util.*;
import net.minecraft.block.material.EnumPushReaction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;

/** Physical occupancy only. The client draws one faceted mesh per bundle. */
final class CrystalPart extends Matter.EtherBlock {
    CrystalPart(Matter.Kind k) { super(k); }
    public EnumBlockRenderType getRenderType(IBlockState s) { return EnumBlockRenderType.INVISIBLE; }
    public EnumPushReaction getPushReaction(IBlockState s) { return EnumPushReaction.BLOCK; }
    public boolean canSilkHarvest(World w,BlockPos p,IBlockState s,EntityPlayer e) { return false; }
    public void getDrops(NonNullList<ItemStack> drops,IBlockAccess w,BlockPos p,IBlockState s,int fortune) {}
    public ItemStack getPickBlock(IBlockState state,RayTraceResult result,World w,BlockPos p,EntityPlayer player) {
        return new ItemStack(Matter.crystal);
    }
    private Crystal find(World w,BlockPos p) {
        if(w.isRemote) return ProjectHollow.proxy.at(p);
        return HollowManager.get((WorldServer)w).crystals.byCell.get(p);
    }
    @Override public void addCollisionBoxToList(IBlockState s,World w,BlockPos p,AxisAlignedBB mask,
            List<AxisAlignedBB> result,Entity entity,boolean actual) {
        Crystal f=find(w,p);
        if(f!=null) for(AxisAlignedBB b:f.cells.get(p)) if(mask.intersects(b)) result.add(b);
    }
    public AxisAlignedBB getBoundingBox(IBlockState s,IBlockAccess world,BlockPos p) {
        if(!(world instanceof World)) return FULL_BLOCK_AABB;
        Crystal f=find((World)world,p);
        if(f==null) return new AxisAlignedBB(0,0,0,0,0,0);
        AxisAlignedBB box=null;
        for(AxisAlignedBB b:f.cells.get(p)) box=box==null?b:box.union(b);
        return box.offset(-p.getX(),-p.getY(),-p.getZ());
    }
    public RayTraceResult collisionRayTrace(IBlockState s,World w,BlockPos p,Vec3d start,Vec3d end) {
        Crystal f=find(w,p);
        RayTraceResult hit=null;
        if(f!=null) for(AxisAlignedBB b:f.cells.get(p)) {
            RayTraceResult r=b.calculateIntercept(start,end);
            if(r!=null && (hit==null || r.hitVec.squareDistanceTo(start)<hit.hitVec.squareDistanceTo(start)))
                hit=new RayTraceResult(r.hitVec,r.sideHit,p);
        }
        return hit;
    }

    @Override public boolean removedByPlayer(IBlockState s,World w,BlockPos p,EntityPlayer player,boolean harvest) {
        Crystal f=find(w,p);
        if(f==null) return super.removedByPlayer(s,w,p,player,harvest);
        onBlockHarvested(w,p,s,player);
        boolean removed=w.setBlockState(p,net.minecraft.init.Blocks.AIR.getDefaultState(),Matter.SYNC_CELL);
        if(removed && !w.isRemote && f!=null && harvest && !player.capabilities.isCreativeMode)
            spawnAsEntity(w,p,new ItemStack(Matter.crystal,1+(f.stage-1)*f.stage));
        return removed;
    }

    @Override public void onBlockAdded(World w,BlockPos p,IBlockState state) {
        super.onBlockAdded(w,p,state);
        if(!w.isRemote && w.provider.getDimension()==0 && !HollowManager.get((WorldServer)w).crystals.editing)
            Residue.at(w.getChunk(p)).checked=false;
    }

    @Override public void breakBlock(World w,BlockPos p,IBlockState state) {
        super.breakBlock(w,p,state);
        if(!w.isRemote && w.provider.getDimension()==0) {
            Crystals store=HollowManager.get((WorldServer)w).crystals;
            if(!store.editing) store.remove(store.byCell.get(p));
        }
    }
}
