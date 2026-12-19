package hollow;

import java.util.*;
import java.util.function.Predicate;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.*;
import net.minecraft.world.WorldServer;
import net.minecraft.init.Blocks;
import net.minecraft.block.state.IBlockState;

final class Distortion {
    final HollowManager manager;
    final Map<UUID,Fissure> rifts=new LinkedHashMap<>();
    final Map<UUID,Travel> players=new HashMap<>();

    Distortion(HollowManager manager) { this.manager=manager; }

    static class Travel {
        Set<UUID> inside=Collections.emptySet();
        long ready;
        int air=-1;
        boolean touching;
        boolean entered(boolean contact,long now) {
            boolean trigger=contact && !touching && now>=ready;
            touching=contact;
            return trigger;
        }
        void arrived(long now) {
            ready=now+HollowConfig.cooldownTicks;
            touching=true;
        }
    }

    Set<UUID> membership(double x,double y,double z) {
        Set<UUID> ids=new HashSet<>();
        for(Hollow h:manager.sorted) {
            if(h.x-h.radius>x) break;
            if(h.distanceSquared(x,y,z)<=h.radius*h.radius) ids.add(h.id);
        }
        return ids;
    }

    static boolean contains(Hollow h,BlockPos pos) {
        return h!=null && h.distanceSquared(pos.getX()+.5,pos.getY(),pos.getZ()+.5)<=h.radius*h.radius;
    }

    void prune() {
        rifts.values().removeIf(f->!contains(manager.all.get(f.owner),f.pos));
    }

    Fissure add(Hollow h,BlockPos pos,Fissure.Type type) {
        Fissure f=new Fissure(UUID.randomUUID(),h.id,pos,type);
        rifts.put(f.id,f);
        manager.markDirty();
        return f;
    }

    static boolean safe(WorldServer w,BlockPos p) {
        if(p.getY()<1 || p.getY()>254 || !w.getWorldBorder().contains(p)
            || !w.isAreaLoaded(p,1) || !w.isAirBlock(p) || !w.isAirBlock(p.up())) return false;
        IBlockState floor=w.getBlockState(p.down());
        if(!floor.isFullCube() || !floor.getMaterial().blocksMovement()
            || floor.getBlock()==Blocks.MAGMA || floor.getBlock()==Blocks.LEAVES
            || floor.getBlock()==Blocks.LEAVES2) return false;
        for(BlockPos q:BlockPos.getAllInBox(p.add(-1,-1,-1),p.add(1,1,1))) {
            IBlockState s=w.getBlockState(q);
            if(s.getMaterial().isLiquid() || s.getBlock()==Blocks.FIRE || s.getBlock()==Blocks.CACTUS
                || s.getBlock()==Blocks.MAGMA) return false;
        }
        AxisAlignedBB box=new AxisAlignedBB(p.getX()+.2,p.getY(),p.getZ()+.2,
            p.getX()+.8,p.getY()+1.8,p.getZ()+.8);
        return w.getCollisionBoxes(null,box).isEmpty() && w.checkNoEntityCollision(box);
    }

    // Search the surface and walkable ledges below it, including caves.
    static BlockPos landing(WorldServer w,int x,int z,int low,int high,Predicate<BlockPos> accept) {
        BlockPos column=new BlockPos(x,64,z);
        if(!w.isAreaLoaded(column,1)) return null;
        int top=Math.min(Math.min(254,high),w.getHeight(column).getY());
        for(int y=top;y>=Math.max(1,low);y--) {
            BlockPos p=new BlockPos(x,y,z);
            if(w.isAirBlock(p) && !w.isAirBlock(p.down()) && accept.test(p) && safe(w,p)) return p;
        }
        return null;
    }

    int target(Hollow h) {
        double scale=h.radius/HollowConfig.fissureSpacing;
        return Math.min(HollowConfig.maxFissures,3+(int)(scale*scale));
    }

    boolean clear(BlockPos p,double distance) {
        for(Fissure f:rifts.values()) if(f.pos.distanceSq(p)<distance*distance) return false;
        return true;
    }

    void generate(WorldServer w) {
        Random rng=manager.random;
        for(Hollow h:manager.sorted) {
            if(h.remaining>0) continue;
            int count=0;
            for(Fissure f:rifts.values()) if(f.owner.equals(h.id)) count++;
            for(int i=0;i<HollowConfig.generationAttempts && count<target(h);i++) {
                double angle=rng.nextDouble()*Math.PI*2, range=h.radius*Math.sqrt(rng.nextDouble());
                double x=h.x,z=h.z;
                if(i%2==1 && !w.playerEntities.isEmpty()) {
                    net.minecraft.entity.player.EntityPlayer p=w.playerEntities.get(rng.nextInt(w.playerEntities.size()));
                    x=p.posX;
                    z=p.posZ;
                    range=Math.min(h.radius,80)*Math.sqrt(rng.nextDouble());
                }
                int bx=MathHelper.floor(x+Math.cos(angle)*range),bz=MathHelper.floor(z+Math.sin(angle)*range);
                BlockPos pos=landing(w,bx,bz,(int)(h.y-h.radius),(int)(h.y+h.radius),
                    p->contains(h,p) && clear(p,Math.min(20,Math.max(3,h.radius*.35))));
                if(pos!=null) add(h,pos,count++%4==2?Fissure.Type.EXTRACTION:Fissure.Type.SPATIAL);
            }
        }
    }

    BlockPos spatial(Fissure origin,Predicate<BlockPos> valid) {
        List<Fissure> options=new ArrayList<>();
        for(Fissure f:rifts.values())
            if(f.owner.equals(origin.owner) && !f.id.equals(origin.id)) options.add(f);
        Collections.shuffle(options,manager.random);
        for(Fissure f:options) if(valid.test(f.pos)) return f.pos;
        return null;
    }

    BlockPos extract(WorldServer w,Hollow h,BlockPos from) {
        double start=Math.atan2(from.getZ()+.5-h.z,from.getX()+.5-h.x);
        BlockPos fallback=null;
        for(int i=0;i<64;i++) {
            double angle=start+i*2.39996323;
            double range=h.radius+5+manager.random.nextInt(12);
            int x=MathHelper.floor(h.x+range*Math.cos(angle)),z=MathHelper.floor(h.z+range*Math.sin(angle));
            if(Math.abs(x)>=29999980 || Math.abs(z)>=29999980) continue;
            // At most two fresh terrain columns' chunks per activation.
            if(i<2 && w.getWorldBorder().contains(new BlockPos(x,64,z))) w.getChunk(x>>4,z>>4);
            BlockPos p=landing(w,x,z,1,254,q->!contains(h,q) && clear(q,3));
            if(p==null) continue;
            if(membership(x+.5,p.getY(),z+.5).isEmpty()) return p;
            if(fallback==null) fallback=p;
        }
        return fallback;
    }

    void update(WorldServer w) {
        long now=w.getTotalWorldTime();
        if(now%20==0) generate(w);
        Set<UUID> present=new HashSet<>();
        for(net.minecraft.entity.player.EntityPlayer player:w.playerEntities) {
            if(!(player instanceof EntityPlayerMP)) continue;
            EntityPlayerMP p=(EntityPlayerMP)player;
            present.add(p.getUniqueID());
            Travel state=players.computeIfAbsent(p.getUniqueID(),k->{
                Travel initial=new Travel();
                initial.touching=true; // Joining on a fissure is not an entry.
                return initial;
            });
            state.inside=membership(p.posX,p.posY,p.posZ);
            Fissure origin=null;
            for(Fissure f:rifts.values()) {
                if(f.touches(p.posX,p.posY,p.posZ) && state.inside.contains(f.owner)) {
                    origin=f;
                    break;
                }
            }
            if(!state.entered(origin!=null,now) || p.isSpectator() || !p.isEntityAlive()
                || p.isRiding() || p.isBeingRidden()) continue;
            Hollow h=manager.all.get(origin.owner);
            BlockPos dest=origin.type==Fissure.Type.EXTRACTION?extract(w,h,origin.pos):
                spatial(origin,q->{
                    if(!w.getWorldBorder().contains(q)) return false;
                    // A landing at a chunk edge needs its neighboring safety margin loaded too.
                    for(int x=(q.getX()-1)>>4;x<=((q.getX()+1)>>4);x++)
                        for(int z=(q.getZ()-1)>>4;z<=((q.getZ()+1)>>4);z++) w.getChunk(x,z);
                    return safe(w,q);
                });
            if(dest==null) continue;
            p.motionX=p.motionY=p.motionZ=p.fallDistance=0;
            p.velocityChanged=true;
            p.connection.setPlayerLocation(dest.getX()+.5,dest.getY(),dest.getZ()+.5,p.rotationYaw,p.rotationPitch);
            state.arrived(now);
            state.inside=membership(p.posX,p.posY,p.posZ);
        }
        players.keySet().retainAll(present);
    }
}
