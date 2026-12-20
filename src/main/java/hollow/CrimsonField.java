package hollow;

import java.util.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import static hollow.JudgeRig.*;

/** Server-owned casts. Only geometry changes and the local clock travel over entity tracking. */
public final class CrimsonField {
    public static final int SHOT=0,RING=1,JET=2;
    public static final class Site {
        public final int kind,index,start,sequence;
        public final String action;
        public final Vec3d origin;
        public final float yaw;
        public final Cast cast;
        private final Set<UUID> touched=new HashSet<>();
        Site(int kind,int index,int start,int sequence,String action,Vec3d origin,float yaw){
            this.kind=kind;this.index=index;this.start=start;this.sequence=sequence;
            this.action=action;this.origin=origin;this.yaw=yaw;
            Clip c=clips.get(action);
            cast=(kind==SHOT?c.projectiles:kind==RING?c.waves:c.pillars)[index];
        }
        public double travel(double age){return Math.min(cast.range_blocks,age*cast.speed_blocks_per_tick);}
        public double radius(double age){return Math.max(0,Math.min(1,age/cast.duration))*cast.max_radius;}
        public Vec3d at(double distance){return origin.add(Annaza.rotate(new Vec3d(0,0,-distance),yaw));}
        boolean collides(EntityPlayer player,int age,double limit){
            AxisAlignedBB box=player.getEntityBoundingBox();
            if(kind==JET)return age<=cast.active_until-cast.eruption &&
                box.minY<origin.y+cast.height && box.maxY>=origin.y &&
                Math.hypot(player.posX-origin.x,player.posZ-origin.z)<=cast.footprint_radius+player.width/2;
            if(kind==RING){
                double d=Math.hypot(player.posX-origin.x,player.posZ-origin.z);
                double pad=(cast.width+player.width)/2;
                return box.minY<=origin.y+1 && box.maxY>=origin.y &&
                    d>=radius(age-1)-pad && d<=radius(age)+pad;
            }
            double angle=Math.toRadians(cast.roll_deg);
            Vec3d from=at(travel(age-1)),to=at(limit);
            box=box.grow(cast.radius);
            for(int sign=-1;sign<=1;sign+=2){
                boolean cross="cross".equals(cast.shape);
                for(int i=-10;i<=10;i++){
                    double u=cast.span*i/20;
                    Vec3d off=Annaza.rotate(new Vec3d(u*Math.cos(angle),cross?sign*u:u*Math.sin(angle),0),yaw);
                    if(Annaza.segment(box,from.add(off),to.add(off)))return true;
                }
                if(!cross)break;
            }
            return false;
        }
    }

    public final List<Site> sites=new ArrayList<>();
    private int clock;
    private boolean dirty;
    public static int time(Annaza e){return e.getDataManager().get(Annaza.CLOCK);}
    void clear(){sites.clear();dirty=true;}
    void cancelWarnings(int serial){
        if(sites.removeIf(s->s.sequence==serial && s.start>clock))dirty=true;
    }
    void blockOverlap(int serial,int age,EntityPlayer p){
        for(Site s:sites)if(s.sequence==serial && s.kind==SHOT &&
            Math.abs(s.cast.release-age)<=1)s.touched.add(p.getUniqueID());
    }
    private final Set<UUID> lastBlade=new HashSet<>();
    private int bladeClock=-2;
    void blade(EntityPlayer p){
        if(bladeClock!=clock)lastBlade.clear();
        bladeClock=clock;lastBlade.add(p.getUniqueID());
    }
    void emit(Annaza e,Clip c,int age){
        int count=sites.size();
        for(int i=0;i<c.projectiles.length;i++){
            Cast a=c.projectiles[i];
            if(age!=a.release)continue;
            double[][][] edges=tracks.get(c.id)[2*age];
            Vec3d local="cross".equals(a.shape)?point(edges[0][1]).add(point(edges[1][1])).scale(.5):
                point(edges["swordL".equals(a.origin)?0:1][1]);
            Site shot=new Site(SHOT,i,clock,e.sequence(),c.id,e.getPositionVector().add(Annaza.rotate(local,e.heading())),e.heading());
            if(clock-bladeClock==1)shot.touched.addAll(lastBlade);
            sites.add(shot);
        }
        for(int i=0;i<c.waves.length;i++){
            Cast a=c.waves[i];
            if(age==a.warning)sites.add(new Site(RING,i,clock+a.release-age,e.sequence(),c.id,e.getPositionVector(),e.heading()));
        }
        for(int i=0;i<c.pillars.length;i++){
            Cast a=c.pillars[i];
            if(age!=a.warning)continue;
            for(int j=0;j<a.columns;j++){
                double angle=Math.toRadians(a.offset_degrees+360.*j/a.columns);
                Vec3d p=e.getPositionVector().add(Annaza.rotate(new Vec3d(Math.cos(angle)*a.radius,0,Math.sin(angle)*a.radius),e.heading()));
                if(!e.world.isBlockLoaded(new BlockPos(p)))continue;
                RayTraceResult r=e.world.rayTraceBlocks(p.add(0,3,0),p.add(0,-4,0),true);
                if(r==null || r.sideHit!=EnumFacing.UP || !e.world.getBlockState(r.getBlockPos()).isTopSolid())continue;
                sites.add(new Site(JET,i,clock+a.eruption-age,e.sequence(),c.id,r.hitVec,e.heading()));
            }
        }
        if(sites.size()!=count)dirty=true;
    }
    void tick(Annaza e){
        clock++;
        if(sites.isEmpty())return;
        e.getDataManager().set(Annaza.CLOCK,clock);
        Iterator<Site> it=sites.iterator();
        while(it.hasNext()){
            Site s=it.next();
            int age=clock-s.start;
            if(age<0)continue;
            Cast a=s.cast;
            boolean stop=false;
            double limit=s.travel(age);
            if(s.kind==SHOT){
                Vec3d from=s.at(s.travel(age-1));
                RayTraceResult r=e.world.rayTraceBlocks(from,s.at(limit));
                if(r!=null){limit=r.hitVec.distanceTo(s.origin);stop=true;}
                stop|=limit>=a.range_blocks;
            }else stop=age>=(s.kind==RING?a.duration:14);
            for(EntityPlayer p:e.world.playerEntities){
                if(!e.eligible(p)||s.touched.contains(p.getUniqueID())||!s.collides(p,age,limit))continue;
                Vec3d source=s.kind==SHOT?s.at(limit):s.origin.add(0,.3,0);
                if(e.world.rayTraceBlocks(source,p.getPositionEyes(1))!=null)continue;
                s.touched.add(p.getUniqueID());
                int immunity=p.hurtResistantTime;
                p.hurtResistantTime=0;
                float damage=s.kind==JET?HollowConfig.judgePillar:s.kind==SHOT?HollowConfig.judgeProjectile:HollowConfig.judgeWave;
                DamageSource src=a.fatal?new EntityDamageSource("mob",e){public Vec3d getDamageLocation(){return null;}}:DamageSource.causeMobDamage(e);
                if(p.attackEntityFrom(src,a.fatal?1000000:damage))p.setFire(HollowConfig.judgeBurnSeconds);
                else p.hurtResistantTime=immunity;
                if(s.kind==SHOT)stop=true;
            }
            if(stop){it.remove();dirty=true;}
        }
        publish(e);
    }

    void publish(Annaza e){
        if(!dirty||e.world.isRemote)return;
        dirty=false;
        e.getDataManager().set(Annaza.FIELD,snapshot());
        e.getDataManager().set(Annaza.CLOCK,clock);
    }
    NBTTagCompound snapshot(){
        NBTTagCompound data=new NBTTagCompound();
        NBTTagList list=new NBTTagList();
        for(Site s:sites){
            NBTTagCompound n=new NBTTagCompound();
            n.setIntArray("id",new int[]{s.kind,s.index,s.start,s.sequence});
            n.setString("a",s.action);n.setFloat("yaw",s.yaw);
            n.setDouble("x",s.origin.x);n.setDouble("y",s.origin.y);n.setDouble("z",s.origin.z);
            list.appendTag(n);
        }
        data.setTag("casts",list);
        return data;
    }
    void restore(NBTTagCompound data){
        sites.clear();
        NBTTagList list=data.getTagList("casts",10);
        for(int i=0;i<list.tagCount();i++){
            NBTTagCompound n=list.getCompoundTagAt(i);
            int[] id=n.getIntArray("id");
            sites.add(new Site(id[0],id[1],id[2],id[3],n.getString("a"),
                new Vec3d(n.getDouble("x"),n.getDouble("y"),n.getDouble("z")),n.getFloat("yaw")));
        }
    }
}
