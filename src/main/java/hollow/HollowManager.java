package hollow;

import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.*;

public final class HollowManager extends WorldSavedData {
    static final String KEY="projecthollow";
    final Map<UUID,Sanctuary> palaces=new LinkedHashMap<>();
    WorldServer world;
    final Depths depths=new Depths();
    final Map<Long,Dungeon.Run> runs=new LinkedHashMap<>();
    static final com.google.gson.Gson gson=new com.google.gson.Gson();
    public HollowManager(String name) { super(name); }

    static HollowManager get(WorldServer world) {
        MapStorage storage=world.getMapStorage();
        HollowManager m=(HollowManager)storage.getOrLoadData(HollowManager.class,KEY);
        if (m==null) {
            m=new HollowManager(KEY);
            storage.setData(KEY,m);
        }
        if(m.world==null){
            m.world=world;
            for(Dungeon.Run r:m.runs.values())m.depths.touch(r,m);
        }
        return m;
    }
    public void readFromNBT(NBTTagCompound tag){
        runs.clear();NBTTagList gates=tag.getTagList("gates",8);for(int i=0;i<gates.tagCount();i++){Dungeon.Run run=gson.fromJson(gates.getStringTagAt(i),Dungeon.Run.class);runs.put(run.id,run);}
        palaces.clear();NBTTagList sites=tag.getTagList("sites",10);
        for(int i=0;i<sites.tagCount();i++){Sanctuary s=Sanctuary.load(sites.getCompoundTagAt(i));palaces.put(s.hollow,s);}
    }
    public NBTTagCompound writeToNBT(NBTTagCompound tag){
        NBTTagList gates=new NBTTagList();for(Dungeon.Run run:runs.values())gates.appendTag(new NBTTagString(gson.toJson(run)));tag.setTag("gates",gates);
        NBTTagList sites=new NBTTagList();for(Sanctuary s:palaces.values())sites.appendTag(s.save());tag.setTag("sites",sites);
        return tag;
    }
}
