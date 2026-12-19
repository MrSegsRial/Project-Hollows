package hollow;

import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import hollow.Matter.Kind;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Residue {
    private static final String TAG="ProjectHollowResidue";
    // Values never reference the chunk. Forge saves the index alongside its block data.
    private static final Map<Chunk,Residue> records=Collections.synchronizedMap(new WeakHashMap<>());
    final NavigableMap<Integer,Kind> cells=new TreeMap<>();
    final int[] counts=new int[Kind.values().length];
    private int cursor;

    static Residue at(Chunk c) { return records.computeIfAbsent(c,k->new Residue()); }

    @SubscribeEvent public static void load(ChunkDataEvent.Load e) {
        if(e.getData().hasKey(TAG)) records.put(e.getChunk(),decode(e.getData().getIntArray(TAG)));
    }

    @SubscribeEvent public static void save(ChunkDataEvent.Save e) {
        Residue r=records.get(e.getChunk());
        if(r!=null && !r.cells.isEmpty()) e.getData().setIntArray(TAG,r.encode());
        else e.getData().removeTag(TAG);
    }

    static Residue decode(int[] data) {
        Residue r=new Residue();
        Kind[] types=Kind.values();
        for(int i:data) if((i>>>16)<types.length) r.update(i&65535,types[i>>>16]);
        return r;
    }

    int[] encode() {
        int[] data=new int[cells.size()];
        int i=0;
        for(Map.Entry<Integer,Kind> e:cells.entrySet()) data[i++]=e.getKey()|(e.getValue().ordinal()<<16);
        return data;
    }

    private void update(int key,Kind k) {
        Kind old=k==null?cells.remove(key):cells.put(key,k);
        if(old!=null) counts[old.ordinal()]--;
        if(k!=null) counts[k.ordinal()]++;
    }

    void put(BlockPos p,Kind k) {
        update((p.getY()<<8)|((p.getZ()&15)<<4)|(p.getX()&15),k);
    }

    static BlockPos position(Chunk c,int key) {
        return new BlockPos(c.x*16+(key&15),key>>8,c.z*16+((key>>4)&15));
    }

    // Ordinary changes use block callbacks. Rotate through entries to repair bypassed removals.
    void audit(Chunk c) {
        int n=Math.min(8,cells.size());
        while(n-->0) {
            Integer key=cells.ceilingKey(cursor);
            if(key==null) key=cells.firstKey();
            cursor=key+1;
            Block block=c.getBlockState(position(c,key)).getBlock();
            if(block!=cells.get(key).block) {
                update(key,block instanceof Matter.EtherBlock?((Matter.EtherBlock)block).kind:null);
                c.markDirty();
            }
        }
    }

    long rate() {
        long rate=0;
        for(Kind k:Kind.values()) rate+=(long)counts[k.ordinal()]*k.value(HollowConfig.milliEpcPerSecond);
        return rate;
    }

    static Residue existing(Chunk c) { return records.get(c); }
}
