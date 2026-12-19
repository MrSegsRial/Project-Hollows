package hollow;

import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.nbt.*;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.*;

public final class HollowManager extends WorldSavedData {
    static final String KEY="projecthollow";
    final Map<UUID,Sanctuary> palaces=new LinkedHashMap<>();
    boolean protectedSite(BlockPos p){for(Sanctuary s:palaces.values())if(s.protects(p))return true;return false;}
    final Map<UUID,Hollow> all=new LinkedHashMap<>();
    final List<Hollow> sorted=new ArrayList<>();
    final Map<UUID,Set<UUID>> anomalies=new HashMap<>();
    final Random random=new Random();
    final Population population=new Population(this);
    final Crystals crystals=new Crystals(this);
    final Distortion space=new Distortion(this);
    int elapsed;
    final Corruption corruption=new Corruption(this);
    WorldServer world;

    void place(Hollow h) {
        if(world!=null) h.y=Corruption.center(world,h.x,h.z,h.radius,random);
    }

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

    void changed() {
        markDirty();
        index();
    }

    // Sweep by leftmost X. Only intersecting intervals need a sphere test.
    private void index() {
        space.prune();
        sorted.clear();
        sorted.addAll(all.values());
        sorted.sort(Comparator.comparingDouble(h->h.x-h.radius));
        anomalies.clear();
        for (int i=0;i<sorted.size();i++) {
            Hollow a=sorted.get(i);
            for (int j=i+1;j<sorted.size();j++) {
                Hollow b=sorted.get(j);
                if (b.x-b.radius>=a.x+a.radius) break;
                double sum=a.radius+b.radius;
                if (a.distanceSquared(b.x,b.y,b.z)<sum*sum) {
                    anomalies.computeIfAbsent(a.id,k->new HashSet<>()).add(b.id);
                    anomalies.computeIfAbsent(b.id,k->new HashSet<>()).add(a.id);
                }
            }
        }
    }

    void advance(int ticks) {
        List<Hollow> children=new ArrayList<>();
        Iterator<Hollow> iterator=all.values().iterator();
        while (iterator.hasNext()) {
            Hollow h=iterator.next();
            h.ageTicks+=ticks;
            if (h.remaining==0 && h.epc<=HollowConfig.depletion) h.collapse();
            if (h.remaining>0) {
                if (ticks>=h.remaining) iterator.remove();
                else {
                    h.radius*=1.0-(double)ticks/h.remaining;
                    h.remaining-=ticks;
                }
                continue;
            }
            if(palaces.containsKey(h.id))continue;
            boolean alreadyAbove=h.epc>h.limit;
            long production=h.fraction+(long)ticks*HollowConfig.passivePerSecond;
            h.fraction=(int)(production%20);
            h.passive=Corruption.sum(h.passive,Math.min(Long.MAX_VALUE-h.epc,production/20));
            h.setEpc(h.epc+Math.min(Long.MAX_VALUE-h.epc,production/20));
            if (alreadyAbove && (h.above+=ticks)>=h.required) {
                long share=h.epc/5;
                h.setEpc(h.epc-share);
                h.above=0;
                h.required=Hollow.duration(random);
                double angle=random.nextDouble()*Math.PI*2;
                children.add(new Hollow(h.variant,h.x+h.radius*Math.cos(angle),h.y,
                    h.z+h.radius*Math.sin(angle),share,random));
            }
        }
        for (Hollow h:children) { place(h); all.put(h.id,h); }
        changed();
    }

    @Override public void readFromNBT(NBTTagCompound tag) {
        all.clear();
        palaces.clear();NBTTagList sites=tag.getTagList("sites",10);
        for(int i=0;i<sites.tagCount();i++){Sanctuary s=Sanctuary.load(sites.getCompoundTagAt(i));palaces.put(s.hollow,s);}
        crystals.read(tag);
        population.read(tag);
        NBTTagList list=tag.getTagList("hollows",10);
        for (int i=0;i<list.tagCount();i++) {
            Hollow h=Hollow.load(list.getCompoundTagAt(i));
            all.put(h.id,h);
        }
        space.rifts.clear();
        NBTTagList fissures=tag.getTagList("fissures",10);
        for(int i=0;i<fissures.tagCount();i++) {
            Fissure f=Fissure.load(fissures.getCompoundTagAt(i));
            space.rifts.put(f.id,f);
        }
        corruption.localTurn=tag.getInteger("localTurn");
        corruption.localAttempts=tag.getLong("localAttempts");
        corruption.localChanges=tag.getLong("localChanges");
        corruption.turn=tag.getInteger("corruptionTurn");
        elapsed=tag.getInteger("elapsed");
        index();
    }

    @Override public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        NBTTagList sites=new NBTTagList();for(Sanctuary s:palaces.values())sites.appendTag(s.save());tag.setTag("sites",sites);
        NBTTagList list=new NBTTagList();
        for (Hollow h:all.values()) list.appendTag(h.save());
        tag.setTag("hollows",list);
        crystals.write(tag);
        population.write(tag);
        NBTTagList fissures=new NBTTagList();
        for(Fissure f:space.rifts.values()) fissures.appendTag(f.save());
        tag.setTag("fissures",fissures);
        tag.setInteger("localTurn",corruption.localTurn);
        tag.setLong("localAttempts",corruption.localAttempts);
        tag.setLong("localChanges",corruption.localChanges);
        tag.setInteger("corruptionTurn",corruption.turn);
        tag.setInteger("elapsed",elapsed);
        return tag;
    }
    static double[] visible(HollowManager m,double x,double y,double z) {
        double[] data=new double[16];
        int n=0;
        for (Hollow h:m.sorted) {
            if (h.x-h.radius>x+HollowConfig.visibility) break;
            double range=h.radius+HollowConfig.visibility;
            if (h.distanceSquared(x,y,z)>range*range) continue;
            if (n==data.length) data=Arrays.copyOf(data,2*n);
            data[n++]=h.x;
            data[n++]=h.y;
            data[n++]=h.z;
            data[n++]=(float)h.radius;
        }
        return Arrays.copyOf(data,n);
    }
}
