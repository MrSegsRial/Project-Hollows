package hollow;

import java.util.*;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import hollow.Matter.Kind;

final class Corruption {
    final HollowManager manager;
    int turn;
    int localTurn;
    long localAttempts,localChanges;
    static long sum(long a,long b) { return a+Math.min(Long.MAX_VALUE-a,b); }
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
        long units=sum(h.rate,h.remainder);
        h.remainder=units%1000;
        h.emitted=sum(h.emitted,credit(h,units/1000));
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
        if(distribute)Stains.account(manager);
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
            if(covers(first,c,r)) first.rate=sum(first.rate,r.rate());
            else for(Map.Entry<Integer,Kind> e:r.cells.entrySet()) {
                Hollow h=owner(candidates,Residue.position(c,e.getKey()));
                if(h!=null) h.rate=sum(h.rate,e.getValue().value(HollowConfig.milliEpcPerSecond));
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
                List<Chunk> eligible=pool.get(h);
                Chunk c=eligible.get(manager.random.nextInt(eligible.size()));
                int x=c.x,z=c.z;
                queue.add(()->{
                    Chunk loaded=w.getChunkProvider().getLoadedChunk(x,z);
                    if(loaded!=null&&manager.all.get(h.id)==h&&h.remaining==0)attempt(w,h,loaded);
                });
            }
        }
        manager.markDirty();
    }

    final Queue<Runnable> queue=new ArrayDeque<>();
    long ticks,total,peak;
    void measure(long nanos){ticks++;total+=nanos;peak=Math.max(peak,nanos);}
    String profile(){
        return "World work "+ticks+" ticks | mean "+total/Math.max(1,ticks)/1000+" us | peak "+peak/1000+
            " us | queued "+queue.size()+" | local attempts "+localAttempts+" | local changes "+localChanges;
    }
    void drain(WorldServer w){
        int budget=Math.max(1,(HollowConfig.globalAttempts+HollowConfig.corruptionInterval-1)/HollowConfig.corruptionInterval);
        while(budget-->0&&!queue.isEmpty())queue.remove().run();
    }
    void attempt(WorldServer w,Hollow h,Chunk c) {
        h.attempts=sum(h.attempts,1);
        Random rng=manager.random;

        int x=c.x*16+rng.nextInt(16),z=c.z*16+rng.nextInt(16);
        double dx=x+.5-h.x,dz=z+.5-h.z,r2=h.radius*h.radius-dx*dx-dz*dz;
        if(r2<=0) return;
        double extent=Math.sqrt(r2);
        int top=Math.min(255,c.getHeightValue(x&15,z&15)-1);
        int low=Math.max(0,(int)Math.ceil(h.y-extent-.5));
        int high=Math.min(top,(int)Math.floor(h.y+extent-.5));
        if(high<low) return;
        int y=rng.nextBoolean()?high:low+rng.nextInt(high-low+1);
        if(y==high && high<255 && Matter.source(c.getBlockState(x,high+1,z))!=null) y++;
        BlockPos p=new BlockPos(x,y,z);
        transform(w,h,p,rng);
    }

    boolean transform(WorldServer w,Hollow h,BlockPos p,Random rng) {
        if(manager.protectedSite(p))return false;
        if(p.getY()<0 || p.getY()>255 || !w.isBlockLoaded(p) || !w.getWorldBorder().contains(p)
            || owner(manager.sorted,p)!=h) return false;
        IBlockState old=w.getBlockState(p);
        Kind k=Matter.source(old);
        if(k==null)return Stains.mark(w,p,h,rng);
        if(k==null || old.getBlock().hasTileEntity(old) || w.getTileEntity(p)!=null ||
            Arrays.asList(HollowConfig.exclusions).contains(String.valueOf(old.getBlock().getRegistryName()))) return false;
        if(rng.nextInt(100)>=h.variant.chance(k)) return false;
        if(k==Kind.DOUBLE_PLANT) {
            BlockPos bottom=old.getBlock().getMetaFromState(old)>=8?p.down():p;
            BlockPos top=bottom.up();
            if(bottom.getY()<0 || top.getY()>255 || owner(manager.sorted,bottom)!=h || owner(manager.sorted,top)!=h
                || w.getBlockState(bottom).getBlock()!=old.getBlock() || w.getBlockState(top).getBlock()!=old.getBlock()
                || w.getTileEntity(bottom)!=null || w.getTileEntity(top)!=null) return false;
            IBlockState a=w.getBlockState(bottom);
            if(!w.setBlockState(bottom,k.block.getStateFromMeta(k.meta(a)),Matter.SYNC_CELL)) return false;
            if(!w.setBlockState(top,k.block.getStateFromMeta(8 | (k.meta(a)&7)),Matter.SYNC_CELL)) {
                w.setBlockState(bottom,a,Matter.SYNC_CELL);
                return false;
            }
            reward(h,k,2);
            return true;
        }
        if(k==Kind.STONE && rng.nextInt(1000)<HollowConfig.orePermille) k=Kind.ORE;
        IBlockState next=k.block.getStateFromMeta(k.meta(old));
        if(!w.setBlockState(p,next,Matter.SYNC_CELL) || w.getBlockState(p).getBlock()!=k.block) return false;
        reward(h,k,1);
        if(rng.nextInt(1000)<HollowConfig.formationPermille) manager.crystals.seed(p,h);
        return true;
    }

    private void reward(Hollow h,Kind k,int count) {
        h.transformed=sum(h.transformed,count);
        h.initialGain=sum(h.initialGain,credit(h,(long)count*k.value(HollowConfig.reward)));
        manager.markDirty();
    }

    void local(WorldServer w) {
        if(manager.sorted.isEmpty() || HollowConfig.localBudget==0) return;
        Map<Hollow,List<Chunk>> pools=new LinkedHashMap<>();
        for(Chunk c:w.getChunkProvider().getLoadedChunks()) {
            Residue r=Residue.existing(c);
            if(r==null || r.cells.isEmpty()) continue;
            for(Hollow h:manager.sorted) if(h.remaining==0 && intersects(h,c))
                pools.computeIfAbsent(h,k->new ArrayList<>()).add(c);
        }
        if(pools.isEmpty()) return;
        Random rng=manager.random;
        List<Hollow> list=new ArrayList<>(pools.keySet());
        int n=Math.min(HollowConfig.localBudget,list.size()*HollowConfig.hollowAttempts);
        for(int i=0;i<n;i++) {
            localTurn%=list.size();
            Hollow h=list.get(localTurn++);
            List<Chunk> pool=pools.get(h);
            Chunk c=pool.get(rng.nextInt(pool.size()));
            Residue r=Residue.at(c);
            if(r.cells.isEmpty()) continue;
            int lo=r.cells.firstKey(),hi=r.cells.lastKey();
            int key=r.cells.ceilingKey(lo+rng.nextInt(hi-lo+1));
            BlockPos source=Residue.position(c,key);
            if(owner(manager.sorted,source)!=h || Matter.kind(c.getBlockState(source).getBlock())!=r.cells.get(key)) continue;
            localAttempts=sum(localAttempts,1);
            if(!r.cells.get(key).part() && rng.nextInt(1000)<HollowConfig.formationPermille)
                manager.crystals.seed(source,h);
            EnumFacing side=EnumFacing.values()[rng.nextInt(6)];
            BlockPos p=source.offset(side,rng.nextInt(4)==0?1+rng.nextInt(HollowConfig.localRadius):1);
            if(transform(w,h,p,rng)) localChanges=sum(localChanges,1);
        }
        manager.markDirty();
    }
}
