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
    public HollowManager(String name) { super(name); }

    static HollowManager get(WorldServer world) {
        MapStorage storage=world.getMapStorage();
        HollowManager m=(HollowManager)storage.getOrLoadData(HollowManager.class,KEY);
        if (m==null) {
            m=new HollowManager(KEY);
            storage.setData(KEY,m);
        }
        m.world=world;
        return m;
    }
    public void readFromNBT(NBTTagCompound tag){
        palaces.clear();NBTTagList sites=tag.getTagList("sites",10);
        for(int i=0;i<sites.tagCount();i++){Sanctuary s=Sanctuary.load(sites.getCompoundTagAt(i));palaces.put(s.hollow,s);}
    }
    public NBTTagCompound writeToNBT(NBTTagCompound tag){
        NBTTagList sites=new NBTTagList();for(Sanctuary s:palaces.values())sites.appendTag(s.save());tag.setTag("sites",sites);
        return tag;
    }
}
