package hollow;

import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import hollow.Matter.Kind;

final class Corruption {
    final HollowManager manager;
    int turn;
    Corruption(HollowManager m) { manager=m; }

    static double depth(double radius,Random rng) {
        return radius*(HollowConfig.depthMin+rng.nextDouble()*(HollowConfig.depthMax-HollowConfig.depthMin))/100;
    }

    static double center(WorldServer w,double x,double z,double radius,Random rng) {
        BlockPos column=new BlockPos(x,0,z);
        // Resolve one center chunk at birth, even for a distant companion.
        w.getChunk(column);
        return w.getHeight(column).getY()-depth(radius,rng);
    }

    static boolean intersects(Hollow h,Chunk c) {
        double dx=Math.max(0,Math.abs(c.x*16+8-h.x)-8);
        double dz=Math.max(0,Math.abs(c.z*16+8-h.z)-8);
        double dy=Math.max(0,Math.abs(128-h.y)-128);
        return dx*dx+dy*dy+dz*dz<=h.radius*h.radius;
    }

    static boolean covers(Hollow h,Chunk c,Residue r) {
        double dx=Math.abs(c.x*16+8-h.x)+8,dz=Math.abs(c.z*16+8-h.z)+8;
        double dy=Math.max(Math.abs((r.cells.firstKey()>>8)+.5-h.y),Math.abs((r.cells.lastKey()>>8)+.5-h.y));
        return dx*dx+dy*dy+dz*dz<=h.radius*h.radius;
    }

    static Hollow owner(Collection<Hollow> candidates,BlockPos p) {
        Hollow best=null;
        for(Hollow h:candidates) if(h.remaining==0 && h.epc>HollowConfig.depletion &&
            h.distanceSquared(p.getX()+.5,p.getY()+.5,p.getZ()+.5)<=h.radius*h.radius &&
            (best==null || h.id.compareTo(best.id)<0)) best=h;
        return best;
    }

    static long credit(Hollow h,long amount) {
        long gain=Math.min(Long.MAX_VALUE-h.epc,amount);
        h.epc+=gain;
        return gain;
    }

    static void emit(Hollow h) {
        long units=h.rate+h.remainder;
        h.remainder=units%1000;
        h.emitted+=credit(h,units/1000);
    }

    void process(WorldServer w,boolean distribute,boolean generate) {
        List<Hollow> active=new ArrayList<>();
        Map<Hollow,List<Chunk>> pool=new HashMap<>();
        for(Hollow h:manager.sorted) {
            if(distribute) h.rate=0;
            if(h.remaining>0 || h.epc<=HollowConfig.depletion) continue;
            active.add(h);
            pool.put(h,new ArrayList<>());
        }
        if(active.isEmpty()) return;
        // Cache intersections for this whole processing pass.
        for(Chunk c:w.getChunkProvider().getLoadedChunks()) {
            Residue r=Residue.existing(c);
            boolean emit=distribute && r!=null && !r.cells.isEmpty();
            if(!generate && !emit) continue;
            List<Hollow> candidates=new ArrayList<>();
            for(Hollow h:active) {
                if(h.x-h.radius>c.x*16+16) break;
                if(intersects(h,c)) {
                    if(generate) pool.get(h).add(c);
                    if(emit) candidates.add(h);
                }
            }
            if(!emit || candidates.isEmpty()) continue;
            r.audit(c);
            if(r.cells.isEmpty()) continue;
            Hollow first=Collections.min(candidates,Comparator.comparing(h->h.id));
            if(covers(first,c,r)) first.rate+=r.rate();
            else for(Map.Entry<Integer,Kind> e:r.cells.entrySet()) {
                Hollow h=owner(candidates,Residue.position(c,e.getKey()));
                if(h!=null) h.rate+=e.getValue().value(HollowConfig.milliEpcPerSecond);
            }
        }
        if(distribute) for(Hollow h:active) emit(h);
        if(generate) {
            active.removeIf(h->pool.get(h).isEmpty());
            active.sort(Comparator.comparing(h->h.id));
            int count=(int)Math.min(HollowConfig.globalAttempts,(long)active.size()*HollowConfig.hollowAttempts);
            for(int i=0;i<count;i++) {
                turn%=active.size();
                Hollow h=active.get(turn++);
                attempt(w,h,pool.get(h));
            }
        }
        manager.markDirty();
    }

    void attempt(WorldServer w,Hollow h,List<Chunk> chunks) {
        h.attempts++;
        Random rng=manager.random;
        Chunk c=chunks.get(rng.nextInt(chunks.size()));
        int x=c.x*16+rng.nextInt(16),z=c.z*16+rng.nextInt(16);
        double dx=x+.5-h.x,dz=z+.5-h.z,r2=h.radius*h.radius-dx*dx-dz*dz;
        if(r2<=0) return;
        double extent=Math.sqrt(r2);
        int top=Math.min(255,c.getHeightValue(x&15,z&15)-1);
        int low=Math.max(0,(int)Math.ceil(h.y-extent-.5));
        int high=Math.min(top,(int)Math.floor(h.y+extent-.5));
        if(high<low) return;
        int y=rng.nextBoolean()?high:low+rng.nextInt(high-low+1);
        BlockPos p=new BlockPos(x,y,z);
        transform(w,h,p,rng);
    }

    boolean transform(WorldServer w,Hollow h,BlockPos p,Random rng) {
        if(p.getY()<0 || p.getY()>255 || !w.isBlockLoaded(p) || !w.getWorldBorder().contains(p)
            || owner(manager.sorted,p)!=h) return false;
        IBlockState old=w.getBlockState(p);
        Kind k=Matter.source(old.getBlock());
        if(k==null || old.getBlock().hasTileEntity(old) || w.getTileEntity(p)!=null ||
            Arrays.asList(HollowConfig.exclusions).contains(String.valueOf(old.getBlock().getRegistryName()))) return false;
        if(rng.nextInt(100)>=h.variant.chance(k)) return false;
        if(k==Kind.STONE && rng.nextInt(1000)<HollowConfig.orePermille) k=Kind.ORE;
        if(!replace(w,h,p,k)) return false;
        BlockPos above=p.up();
        if(p.getY()<255 && k!=Kind.LEAVES && rng.nextInt(1000)<HollowConfig.formationPermille
            && owner(manager.sorted,above)==h && w.getBlockState(above).getBlock()==net.minecraft.init.Blocks.AIR
            && w.checkNoEntityCollision(new AxisAlignedBB(above))) replace(w,h,above,Kind.FORMATION);
        return true;
    }

    private boolean replace(WorldServer w,Hollow h,BlockPos p,Kind k) {
        if(!w.setBlockState(p,k.block.getDefaultState(),2) || w.getBlockState(p).getBlock()!=k.block) return false;
        h.transformed++;
        h.initialGain+=credit(h,k.value(HollowConfig.reward));
        manager.markDirty();
        return true;
    }
}
