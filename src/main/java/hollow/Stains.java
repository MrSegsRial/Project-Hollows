package hollow;

import java.util.*;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.world.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Stains {
    static final String KEY="HollowStains";
    static final Map<Chunk,Map<BlockPos,String>> data=Collections.synchronizedMap(new WeakHashMap<>());
    static final Map<EntityPlayerMP,long[]> sent=new WeakHashMap<>();
    @SubscribeEvent public static void load(ChunkDataEvent.Load e){
        NBTTagList rows=e.getData().getTagList(KEY,10);
        if(rows.isEmpty())return;
        Map<BlockPos,String> map=new HashMap<>();
        for(int i=0;i<rows.tagCount();i++){
            NBTTagCompound n=rows.getCompoundTagAt(i);
            map.put(BlockPos.fromLong(n.getLong("p")),n.getString("id"));
        }
        data.put(e.getChunk(),map);
    }
    @SubscribeEvent public static void save(ChunkDataEvent.Save e){
        NBTTagList rows=new NBTTagList();
        Map<BlockPos,String> map=data.get(e.getChunk());
        if(map!=null)map.forEach((p,id)->{
            NBTTagCompound n=new NBTTagCompound();
            n.setLong("p",p.toLong());n.setString("id",id);rows.appendTag(n);
        });
        if(!rows.isEmpty())e.getData().setTag(KEY,rows);else e.getData().removeTag(KEY);
    }
    static boolean mark(WorldServer w,BlockPos p,Hollow h,Random rng){
        if(h==null||!w.isAreaLoaded(p,1)||!w.getWorldBorder().contains(p))return false;
        IBlockState state=w.getBlockState(p);
        Block b=state.getBlock();
        String id=String.valueOf(b.getRegistryName());
        if(Matter.kind(b)!=null||Matter.source(state)!=null||b.isAir(state,w,p)||state.getMaterial().isLiquid()
            ||state.getBlockHardness(w,p)<0||Arrays.asList(HollowConfig.exclusions).contains(id)
            ||Arrays.asList(HollowConfig.blockedMods).contains(b.getRegistryName().getNamespace())
            ||rng!=null&&rng.nextInt(100)>=HollowConfig.universalChance)return false;
        Chunk c=w.getChunk(p);
        Map<BlockPos,String> map=data.computeIfAbsent(c,k->new HashMap<>());
        if(id.equals(map.put(p.toImmutable(),id)))return false;
        c.markDirty();
        h.transformed=Corruption.sum(h.transformed,1);
        h.initialGain=Corruption.sum(h.initialGain,Corruption.credit(h,Math.max(0,HollowConfig.universalReward)));
        HollowManager.get(w).markDirty();
        return true;
    }
    static long rate(Chunk c){
        return data.getOrDefault(c,Collections.emptyMap()).size()*(long)Math.max(0,HollowConfig.universalRate);
    }
    static void account(HollowManager m){
        for(Chunk c:m.world.getChunkProvider().getLoadedChunks()){
            Map<BlockPos,String> map=data.get(c);
            if(map==null)continue;
            map.entrySet().removeIf(e->{
                BlockPos p=e.getKey();
                if(!e.getValue().equals(String.valueOf(c.getBlockState(p).getBlock().getRegistryName()))){
                    c.markDirty();return true;
                }
                Hollow h=Corruption.owner(m.sorted,p);
                if(h!=null)h.rate=Corruption.sum(h.rate,Math.max(0,HollowConfig.universalRate));
                return false;
            });
        }
    }
    static void sync(EntityPlayerMP player){
        List<Long> list=new ArrayList<>();
        for(int x=player.chunkCoordX-5;x<=player.chunkCoordX+5;x++)
            for(int z=player.chunkCoordZ-5;z<=player.chunkCoordZ+5;z++){
                Chunk c=player.getServerWorld().getChunkProvider().getLoadedChunk(x,z);
                if(c==null)continue;
                Map<BlockPos,String> map=data.get(c);
                if(map!=null)for(BlockPos p:map.keySet())list.add(p.toLong());
            }
        long[] snapshot=list.stream().mapToLong(Long::longValue).toArray();
        if(!Arrays.equals(sent.put(player,snapshot),snapshot))
            ProjectHollow.channel.sendTo(new PacketStains(snapshot),player);
    }
}
