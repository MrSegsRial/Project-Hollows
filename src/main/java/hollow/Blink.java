package hollow;
import net.minecraft.entity.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import net.minecraft.init.Blocks;

public final class Blink {
    public static boolean behind(EntityLivingBase e,EntityLivingBase t){
        JudgeRig.Landing rear=new JudgeRig.Landing();rear.distance=2;rear.bearing_from_target_forward=180;
        Vec3d p=reserve(e,t,rear);if(p==null)return false;
        e.setPositionAndUpdate(p.x,p.y,p.z);e.fallDistance=0;return true;
    }
    public static Vec3d reserve(EntityLivingBase e,EntityLivingBase t,JudgeRig.Landing landing){
        World w=e.world;
        if(w.isRemote||t==null||!t.isEntityAlive()||t.world!=w)return null;
        for(int turn:new int[]{0,35,-35,70,-70}){
            double a=Math.toRadians(t.rotationYaw+landing.bearing_from_target_forward+turn);
            double x=t.posX-Math.sin(a)*landing.distance,z=t.posZ+Math.cos(a)*landing.distance;
            for(int dy:new int[]{0,1,-1,2,-2}){
                BlockPos p=new BlockPos(x,t.posY+dy,z);
                if(!w.isAreaLoaded(p,6)||!w.getWorldBorder().contains(p)||p.getY()<1||p.getY()+e.height>256)continue;
                if(e instanceof Annaza&&(w.rayTraceBlocks(t.getPositionEyes(1),new Vec3d(x,p.getY()+1,z),false,true,false)!=null||w.rayTraceBlocks(e.getPositionEyes(1),t.getPositionEyes(1),false,true,false)!=null))continue;
                AxisAlignedBB box=e.getEntityBoundingBox().offset(x-e.posX,p.getY()-e.posY,z-e.posZ);
                if(!w.getBlockState(p.down()).isTopSolid()||w.getBlockState(p.down()).getBlock()==Blocks.MAGMA
                    ||w.getBlockState(p).getBlock()==Blocks.FIRE||w.containsAnyLiquid(box)
                    ||!w.getCollisionBoxes(e,box).isEmpty()||!w.checkNoEntityCollision(box,e))continue;
                return new Vec3d(x,p.getY(),z);
            }
        }
        return null;
    }
}
