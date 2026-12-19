package hollow;

import java.util.*;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

/** One authoritative registry per save. Cell and chunk indices are rebuilt without issuing rewards. */
final class Crystals {
    final HollowManager manager;
    final Map<UUID,Crystal> all=new LinkedHashMap<>();
    final Map<BlockPos,Crystal> byCell=new HashMap<>();
    final Map<Long,Set<Crystal>> anchors=new HashMap<>();
    final Map<Long,Set<Crystal>> occupants=new HashMap<>();
    final Set<BlockPos> pending=new HashSet<>();
    int turn;
    boolean editing;
    Crystals(HollowManager m) { manager=m; }
    static long key(BlockPos p) { return ChunkPos.asLong(p.getX()>>4,p.getZ()>>4); }

    private void index(Crystal f) {
        all.put(f.id,f);
        anchors.computeIfAbsent(key(f.anchor),k->new LinkedHashSet<>()).add(f);
        for(BlockPos p:f.cells.keySet()) {
            byCell.put(p,f);
            occupants.computeIfAbsent(key(p),k->new HashSet<>()).add(f);
        }
    }
    private void unindex(Crystal f) {
        all.remove(f.id);
        Set<Crystal> chunk=anchors.get(key(f.anchor));
        chunk.remove(f);
        if(chunk.isEmpty()) anchors.remove(key(f.anchor));
        for(BlockPos p:f.cells.keySet()) {
            byCell.remove(p,f);
            Set<Crystal> set=occupants.get(key(p));
            if(set!=null && set.remove(f) && set.isEmpty()) occupants.remove(key(p));
        }
    }

    void write(NBTTagCompound n) {
        NBTTagList list=new NBTTagList();
        for(Crystal f:all.values()) list.appendTag(f.save());
        n.setTag("crystals",list);
        NBTTagList cleanup=new NBTTagList();
        for(BlockPos p:pending) cleanup.appendTag(new NBTTagLong(p.toLong()));
        n.setTag("cleanup",cleanup);
        n.setInteger("growthTurn",turn);
    }
    void read(NBTTagCompound n) {
        all.clear(); anchors.clear(); occupants.clear(); byCell.clear(); pending.clear();
        turn=n.getInteger("growthTurn");
        NBTTagList cleanup=n.getTagList("cleanup",4);
        for(int i=0;i<cleanup.tagCount();i++) pending.add(BlockPos.fromLong(((NBTTagLong)cleanup.get(i)).getLong()));
        NBTTagList list=n.getTagList("crystals",10);
        for(int i=0;i<list.tagCount();i++) {
            NBTTagCompound tag=list.getCompoundTagAt(i);
            int data=tag.getInteger("geometry"),stage=(data>>3)&7;
            if(!tag.hasUniqueId("id") || (data&7)>=6 || stage<1 || stage>5 || tag.getInteger("limit")<stage
                || tag.getInteger("limit")>5 || ((data>>6)&15)<1 || ((data>>6)&15)>6 || ((data>>10)&15)<1) continue;
            Crystal f=Crystal.load(tag);
            Set<BlockPos> saved=new HashSet<>();
            for(int d:tag.getIntArray("occupied"))
                saved.add(f.anchor.add((d>>10)-16,((d>>5)&31)-16,(d&31)-16));
            if(!saved.equals(f.cells.keySet()) || all.containsKey(f.id) || !Collections.disjoint(saved,byCell.keySet()))
                pending.addAll(saved);
            else index(f);
        }
    }

    private void clear(BlockPos p) {
        WorldServer w=manager.world;
        if(byCell.containsKey(p)) return;
        if(!w.isBlockLoaded(p)) { pending.add(p); return; }
        if(w.getBlockState(p).getBlock() instanceof CrystalPart) w.setBlockState(p,Blocks.AIR.getDefaultState(),Matter.SYNC_CELL);
    }
    void remove(Crystal f) {
        if(f==null || all.get(f.id)!=f) return;
        editing=true;
        try {
            unindex(f);
            for(BlockPos p:f.cells.keySet()) clear(p);
            manager.markDirty();
        } finally { editing=false; }
    }

    // Reconcile saved cell records before paying emissions on a newly loaded chunk.
    void reconcile() {
        WorldServer w=manager.world;
        pending.removeIf(p->{
            if(!w.isBlockLoaded(p)) return false;
            clear(p);
            manager.markDirty();
            return true;
        });
        for(Chunk c:new ArrayList<>(w.getChunkProvider().getLoadedChunks())) {
            Residue r=Residue.existing(c);
            if(r!=null && r.checked) continue;
            long id=ChunkPos.asLong(c.x,c.z);
            Set<Crystal> expected=occupants.get(id);
            if(r==null && expected==null) continue;
            if(r==null) r=Residue.at(c);
            r.checked=true;
            // A crash can save the global registry and the chunk in different ticks.
            if(expected!=null) for(Crystal f:new ArrayList<>(expected)) {
                for(BlockPos p:f.cells.keySet()) if(key(p)==id) {
                    if(c.getBlockState(p).getBlock()!=f.kind().block) { remove(f); break; }
                    r.put(p,f.kind());
                }
            }
            for(int k:new ArrayList<>(r.cells.keySet())) if(r.cells.get(k)!=null && r.cells.get(k).part()) {
                BlockPos p=Residue.position(c,k);
                Crystal f=byCell.get(p);
                if(f==null) clear(p);
                else if(c.getBlockState(p).getBlock()!=f.kind().block) remove(f);
            }
        }
    }

    static int potential(Random random) {
        int sum=0;
        for(int i=0;i<5;i++) sum+=Matter.Kind.setting(HollowConfig.potentialWeights,i);
        if(sum==0) return 1;
        int roll=random.nextInt(sum);
        for(int i=0;i<5;i++) if((roll-=Matter.Kind.setting(HollowConfig.potentialWeights,i))<0) return i+1;
        return 1;
    }

    Crystal spawn(BlockPos p,EnumFacing face,int stage,boolean test) {
        Random rng=manager.random;
        if(!test && anchors.getOrDefault(key(p),Collections.emptySet()).size()>=HollowConfig.anchorsPerChunk) return null;
        Crystal f=new Crystal(UUID.randomUUID(),p,face,rng.nextLong(),stage,test?5:potential(rng),
            75+rng.nextInt(51),test,HollowConfig.maxWidth,HollowConfig.maxHeight);
        f.born=manager.world.getTotalWorldTime();
        return install(null,f)?f:null;
    }

    private boolean install(Crystal old,Crystal f) {
        WorldServer w=manager.world;
        BlockPos base=f.anchor.offset(f.face.getOpposite());
        if(base.getY()<0 || base.getY()>255 || !w.isBlockLoaded(base) || !w.getBlockState(base).isFullCube()) return false;
        Hollow owner=Corruption.owner(manager.sorted,f.anchor);
        if(manager.protectedSite(f.anchor))return false;
        if(owner==null) return false;
        if(old!=null) for(BlockPos p:old.cells.keySet())
            if(!w.isBlockLoaded(p) || w.getBlockState(p).getBlock()!=old.kind().block) return false;
        for(BlockPos p:f.cells.keySet()) {
            if(p.getY()<0 || p.getY()>255 || !w.getWorldBorder().contains(p) || !w.isBlockLoaded(p)
                || Corruption.owner(manager.sorted,p)==null || w.getTileEntity(p)!=null) return false;
            if(byCell.get(p)!=null && byCell.get(p)!=old) return false;
            if((old==null || !old.cells.containsKey(p)) && w.getBlockState(p).getBlock()!=Blocks.AIR) return false;
        }
        if(!w.checkNoEntityCollision(f.bounds)) return false;
        editing=true;
        try {
            // Keep the previous index until every placement succeeds. Roll back rejected writes.
            List<BlockPos> written=new ArrayList<>();
            for(BlockPos p:f.cells.keySet()) {
                if(!w.setBlockState(p,f.kind().block.getDefaultState(),Matter.SYNC_CELL)) {
                    for(BlockPos q:written) w.setBlockState(q,(old!=null && old.cells.containsKey(q)?
                        old.kind().block:Blocks.AIR).getDefaultState(),Matter.SYNC_CELL);
                    return false;
                }
                written.add(p);
            }
            if(old!=null) unindex(old);
            index(f);
            if(old!=null) for(BlockPos p:old.cells.keySet()) if(!f.cells.containsKey(p)) clear(p);
            if(!f.test) {
                long reward=Matter.Kind.setting(HollowConfig.stageReward,f.stage-1);
                owner.initialGain=Corruption.sum(owner.initialGain,Corruption.credit(owner,reward));
                owner.transformed=Corruption.sum(owner.transformed,1);
            }
            manager.markDirty();
            return true;
        } finally { editing=false; }
    }

    void seed(BlockPos base,Hollow h) {
        if(h.ageTicks<20L*Matter.Kind.setting(HollowConfig.crystalMinSeconds,0))return;
        WorldServer w=manager.world;
        if(!w.getBlockState(base).isFullCube() || Corruption.owner(manager.sorted,base)!=h) return;
        int first=manager.random.nextInt(6);
        for(int i=0;i<6;i++) {
            EnumFacing face=EnumFacing.values()[(first+i)%6];
            BlockPos p=base.offset(face);
            if(p.getY()>=0 && p.getY()<256 && w.isBlockLoaded(p) && w.isAirBlock(p)
                && Corruption.owner(manager.sorted,p)==h && spawn(p,face,1,false)!=null) return;
        }
    }

    long needed(Crystal f) {
        return Math.max(1,Matter.Kind.setting(HollowConfig.growthSeconds,f.stage-1))*100L;
    }

    boolean grow(Crystal f) {
        WorldServer w=manager.world;
        if(f.stage>=f.limit || all.get(f.id)!=f) return false;
        for(BlockPos p:f.cells.keySet())
            if(!w.isBlockLoaded(p) || Corruption.owner(manager.sorted,p)==null) return false;
        if(f.born<0)f.born=w.getTotalWorldTime();
        Residue region=Residue.at(w.getChunk(f.anchor));
        long threshold=needed(f);
        f.progress=Math.min(threshold,f.progress+f.speed*(100+Math.min(100,region.cells.size()/3))/100);
        manager.markDirty();
        if(f.progress<threshold||w.getTotalWorldTime()-f.born<20L*Matter.Kind.setting(HollowConfig.crystalMinSeconds,f.stage)) return false;
        return install(f,f.next());
    }

    int step() {
        if(all.isEmpty() || manager.all.isEmpty()) return 0;
        // Interleave per-owner queues, rotating their starts even when the budget is smaller than the population.
        Map<UUID,List<Crystal>> queues=new TreeMap<>();
        for(Chunk chunk:manager.world.getChunkProvider().getLoadedChunks()) {
            Set<Crystal> set=anchors.get(ChunkPos.asLong(chunk.x,chunk.z));
            if(set==null) continue;
            for(Crystal f:set) if(f.stage<f.limit) {
                Hollow h=Corruption.owner(manager.sorted,f.anchor);
                if(h!=null) queues.computeIfAbsent(h.id,k->new ArrayList<>()).add(f);
            }
        }
        if(queues.isEmpty()) return 0;
        List<List<Crystal>> groups=new ArrayList<>(queues.values());
        int n=0,advanced=0;
        for(int round=0;n<HollowConfig.growthBudget;round++) {
            int before=n;
            for(int i=0;i<groups.size() && n<HollowConfig.growthBudget;i++) {
                List<Crystal> group=groups.get((i+turn)%groups.size());
                if(round>=group.size()) continue;
                Crystal f=group.get((turn/groups.size()+round)%group.size());
                if(grow(f)) advanced++;
                n++;
            }
            if(before==n) break;
        }
        turn=(turn+1)&0x3fffffff;
        return advanced;
    }

    long[] nearby(double x,double y,double z,int range) {
        List<Crystal> nearby=new ArrayList<>();
        for(int i=MathHelper.floor(x-range)>>4;i<=MathHelper.floor(x+range)>>4;i++)
            for(int j=MathHelper.floor(z-range)>>4;j<=MathHelper.floor(z+range)>>4;j++) {
                Set<Crystal> group=anchors.get(ChunkPos.asLong(i,j));
                if(group!=null) for(Crystal f:group) if(f.anchor.distanceSqToCenter(x,y,z)<=range*range) nearby.add(f);
            }
        long[] data=new long[nearby.size()*3];
        int i=0;
        for(Crystal f:nearby) {
            data[i++]=f.anchor.toLong();
            data[i++]=f.seed;
            data[i++]=f.descriptor();
        }
        return data;
    }
}
