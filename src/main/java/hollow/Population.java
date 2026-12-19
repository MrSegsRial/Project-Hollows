package hollow;

import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.nbt.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraft.world.chunk.Chunk;

final class Population {
    final HollowManager m;
    final Map<UUID,Group> groups=new HashMap<>();
    int turn;
    static class Group{
        int age,pending,next;
        Set<UUID> live=new HashSet<>();
        int capacity(Hollow h){
            return Math.min(Math.max(0,HollowConfig.populationLimit),6+(int)(h.radius/12)+
                (int)Math.min(20,h.epc/100000)+Math.min(age/300,16));
        }
    }
    Population(HollowManager m){this.m=m;}
    Group group(Hollow h){
        return groups.computeIfAbsent(h.id,k->{
            Group g=new Group();g.pending=5+m.random.nextInt(2);g.next=Math.max(1,HollowConfig.firstDelay);
            m.markDirty();return g;
        });
    }
    static int offset(Hollow h){
        return h.variant==EtherVariant.PETRA?0:h.variant==EtherVariant.IRRADIANT?5:h.variant==EtherVariant.NILAK?25:h.variant==EtherVariant.MIASMA?20:h.variant==EtherVariant.CACOPHONY?15:h.variant==EtherVariant.INVERTO?10:-1;
    }
    void write(NBTTagCompound root){
        NBTTagList list=new NBTTagList();
        groups.forEach((id,g)->{
            NBTTagCompound n=new NBTTagCompound();
            n.setUniqueId("owner",id);
            n.setInteger("age",g.age);
            n.setInteger("pending",g.pending);
            n.setInteger("next",g.next);
            NBTTagList ids=new NBTTagList();
            for(UUID uuid:g.live)ids.appendTag(NBTUtil.createUUIDTag(uuid));
            n.setTag("members",ids);list.appendTag(n);
        });
        root.setTag("populations",list);
    }
    void read(NBTTagCompound root){
        groups.clear();
        NBTTagList list=root.getTagList("populations",10);
        for(int i=0;i<list.tagCount();i++){
            NBTTagCompound n=list.getCompoundTagAt(i);
            Group g=new Group();
            g.age=n.getInteger("age");g.pending=n.getInteger("pending");g.next=n.getInteger("next");
            NBTTagList ids=n.getTagList("members",10);
            for(int j=0;j<ids.tagCount();j++)g.live.add(NBTUtil.getUUIDFromTag(ids.getCompoundTagAt(j)));
            groups.put(n.getUniqueId("owner"),g);
        }
    }
    void release(Ethereal e,boolean kill){
        Group g=groups.get(e.owner);
        if(g==null||!g.live.remove(e.getUniqueID()))return;
        Hollow h=m.all.get(e.owner);
        if(kill&&h!=null&&h.remaining==0){
            h.setEpc(Math.max(0,h.epc-Matter.Kind.setting(HollowConfig.deathLoss,e.role())));
            m.changed();
        }
        m.markDirty();
    }
    boolean convert(Hollow h,EntityLivingBase e,int role){
        return role>=0&&offset(h)>=0&&spawn(h,offset(h)+role,e.getPosition(),e)!=null;
    }
    Ethereal spawn(Hollow h,int type,BlockPos p,EntityLivingBase replaced){
        WorldServer w=m.world;
        if(m.protectedSite(p))return null;
        if(h!=null&&(h.remaining>0||offset(h)<0||type/5!=offset(h)/5||group(h).live.size()>=group(h).capacity(h)
            ||!Distortion.contains(h,p)))return null;
        if(w.getDifficulty()==EnumDifficulty.PEACEFUL||p.getY()<1||p.getY()>251||!w.isAreaLoaded(p,3)
            ||!w.getWorldBorder().contains(p))return null;
        Ethereal mob=new Ethereal(w);
        mob.select(type);
        mob.setLocationAndAngles(p.getX()+.5,p.getY(),p.getZ()+.5,m.random.nextFloat()*360,0);
        AxisAlignedBB box=mob.getEntityBoundingBox();
        if(!w.getCollisionBoxes(mob,box).isEmpty()||w.containsAnyLiquid(box)||!w.checkNoEntityCollision(box,replaced))return null;
        mob.owner=h==null?null:h.id;
        if(!w.spawnEntity(mob))return null;
        if(h!=null)group(h).live.add(mob.getUniqueID());
        mob.play("spawn");m.markDirty();
        return mob;
    }
    void tick(){
        groups.keySet().retainAll(m.all.keySet());
        List<Hollow> due=new ArrayList<>();
        for(Hollow h:m.sorted)if(h.remaining==0&&offset(h)>=0){
            Group g=group(h);g.age++;
            if(g.age>=g.next && g.live.size()<g.capacity(h))due.add(h);
        }
        if(!groups.isEmpty())m.markDirty();
        if(due.isEmpty())return;
        List<Chunk> loaded=new ArrayList<>(m.world.getChunkProvider().getLoadedChunks());
        Map<Hollow,List<Chunk>> pools=new HashMap<>();
        for(int i=0;i<Math.min(128,HollowConfig.spawnBudget);i++){
            Hollow h=due.get(Math.floorMod(turn++,due.size()));
            Group g=group(h);
            if(g.age<g.next||g.live.size()>=g.capacity(h))continue;
            List<Chunk> pool=pools.computeIfAbsent(h,key->{
                List<Chunk> result=new ArrayList<>();
                for(Chunk c:loaded)if(Corruption.intersects(key,c))result.add(c);
                return result;
            });
            if(pool.isEmpty())continue;
            Random rng=m.random;
            Chunk c=pool.get(rng.nextInt(pool.size()));
            int x=c.x*16+rng.nextInt(16),z=c.z*16+rng.nextInt(16);
            BlockPos p=Distortion.landing(m.world,x,z,(int)(h.y-h.radius),(int)(h.y+h.radius),
                q->Distortion.contains(h,q)&&m.world.isAreaLoaded(q,3));
            if(p==null)continue;
            int roll=rng.nextInt(100);
            int role=roll<30?0:roll<60?1:roll<80?2:roll<87?3:4;
            if(spawn(h,offset(h)+role,p,null)!=null){
                if(g.pending>0)g.pending--;
                if(g.pending==0)g.next=g.age+Math.max(1,HollowConfig.spawnSeconds);
            }
        }
    }
}
