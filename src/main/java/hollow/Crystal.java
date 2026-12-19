package hollow;

import java.util.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.*;
import net.minecraft.nbt.NBTTagCompound;

/** Deterministic crystal bundle. All spatial calculations use the anchor's supporting face. */
public final class Crystal {
    public final UUID id;
    public final BlockPos anchor;
    public final EnumFacing face;
    public final long seed;
    public final int stage,limit,width,height;
    final int speed;
    final boolean test;
    long progress,born=-1;
    public final List<Shard> shards=new ArrayList<>();
    public final Map<BlockPos,List<AxisAlignedBB>> cells=new LinkedHashMap<>();
    public AxisAlignedBB bounds;
    public final Vec3d axis,u,v,origin;

    public static final class Shard {
        public final Vec3d base,tip;
        public final double radius,twist;
        public Shard(Vec3d b,Vec3d t,double r,double angle) {
            base=b; tip=t; radius=r; twist=angle;
        }
        public Vec3d point(double t) { return base.scale(1-t).add(tip.scale(t)); }
        public double size(double t) {
            return radius*(t<.16?.82+t*1.125:t<.72?1-(t-.16)*.27:(1-t)*3.03);
        }
    }

    Crystal(UUID id,BlockPos p,EnumFacing face,long seed,int stage,int limit,int speed,boolean test,int width,int height) {
        this.id=id; anchor=p; this.face=face; this.seed=seed; this.stage=stage;
        this.limit=limit; this.speed=speed; this.test=test; this.width=width; this.height=height;
        axis=new Vec3d(face.getDirectionVec());
        u=face.getAxis()==EnumFacing.Axis.X?new Vec3d(0,0,1):new Vec3d(1,0,0);
        v=axis.crossProduct(u);
        origin=new Vec3d(p).add(.5,.5,.5).add(axis.scale(-.5));
        build();
    }

    Crystal next() { Crystal result=new Crystal(id,anchor,face,seed,stage+1,limit,speed,test,width,height); result.born=born;return result; }
    public long descriptor() { return face.ordinal() | stage<<3 | width<<6 | height<<10; }
    public static Crystal visual(long pos,long seed,long data) {
        return new Crystal(new UUID(0,0),BlockPos.fromLong(pos),EnumFacing.values()[(int)data&7],seed,
            (int)(data>>3)&7,5,100,false,(int)(data>>6)&15,(int)(data>>10)&15);
    }
    private void build() {
        Random r=new Random(seed);
        double scale=r.nextDouble();
        double h=Math.min(height,new double[]{0,.32+.14*scale,.78+.21*scale,2.25+1.65*scale,
            4.55+3.2*scale,8.5+6.35*scale}[stage]);
        double spread=Math.min((width-.05)/2,new double[]{0,.34,.48,1.15,1.82,2.92}[stage]);
        int count=new int[]{0,5,8,12,18,26}[stage];
        double start=r.nextDouble()*Math.PI*2;
        for(int i=0;i<count;i++) {
            double angle=start+i*2.399963+.26*r.nextDouble();
            Vec3d radial=u.scale(Math.cos(angle)).add(v.scale(Math.sin(angle)));
            double band=i==0?0:(.24+.76*i/count);
            double length=i==0?h:h*(1-.77*band)*(.52+.46*r.nextDouble());
            double thick=Math.min(length*.36,spread*(i==0?.31:(.055+.13*r.nextDouble())));
            Vec3d base=origin.add(radial.scale(spread*band*.39));
            double lean=i==0?spread*.11:(spread-thick)*band;
            Vec3d end=origin.add(radial.scale(lean)).add(axis.scale(length));
            Shard shard=new Shard(base,end,thick,angle+r.nextDouble());
            shards.add(shard);
            // Slice along the growth axis, splitting the local collision boxes at block boundaries.
            int slices=Math.max(3,(int)Math.ceil(length*3));
            for(int j=0;j<slices;j++) {
                double a=(double)j/slices,b=(double)(j+1)/slices;
                double radius=Math.max(shard.size(a),shard.size(b));
                Vec3d lo=shard.point(a),hi=shard.point(b);
                AxisAlignedBB box=new AxisAlignedBB(lo.x,lo.y,lo.z,hi.x,hi.y,hi.z).grow(radius*(1-Math.abs(axis.x)),
                    radius*(1-Math.abs(axis.y)),radius*(1-Math.abs(axis.z)));
                split(box);
            }
        }
    }

    private void split(AxisAlignedBB box) {
        bounds=bounds==null?box:bounds.union(box);
        for(BlockPos p:BlockPos.getAllInBox(new BlockPos(box.minX,box.minY,box.minZ),
                new BlockPos(box.maxX-1e-7,box.maxY-1e-7,box.maxZ-1e-7))) {
            AxisAlignedBB piece=box.intersect(new AxisAlignedBB(p));
            if(piece.maxX-piece.minX<1e-7 || piece.maxY-piece.minY<1e-7 || piece.maxZ-piece.minZ<1e-7) continue;
            cells.computeIfAbsent(p,k->new ArrayList<>()).add(piece);
        }
    }

    public Matter.Kind kind() { return Matter.TYPES[Matter.Kind.STAGE_1.ordinal()+stage-1]; }
    long rate() { return (long)cells.size()*kind().value(HollowConfig.milliEpcPerSecond); }
    NBTTagCompound save() {
        NBTTagCompound n=new NBTTagCompound();
        n.setUniqueId("id",id);
        n.setLong("anchor",anchor.toLong());
        n.setLong("seed",seed);
        n.setLong("geometry",descriptor());
        n.setInteger("limit",limit);
        n.setInteger("speed",speed);
        n.setLong("progress",progress);n.setLong("born",born);
        n.setBoolean("test",test);
        // Position deltas stay within +/- 15 blocks in every orientation.
        int[] offsets=new int[cells.size()];
        int i=0;
        for(BlockPos p:cells.keySet()) {
            BlockPos d=p.subtract(anchor);
            offsets[i++]=(16+d.getX())<<10 | (16+d.getY())<<5 | (16+d.getZ());
        }
        n.setIntArray("occupied",offsets);
        return n;
    }
    static Crystal load(NBTTagCompound n) {
        int data=(int)n.getLong("geometry");
        Crystal f=new Crystal(n.getUniqueId("id"),BlockPos.fromLong(n.getLong("anchor")),
            EnumFacing.values()[data&7],n.getLong("seed"),(data>>3)&7,n.getInteger("limit"),n.getInteger("speed"),
            n.getBoolean("test"),(data>>6)&15,(data>>10)&15);
        f.progress=n.getLong("progress");f.born=n.hasKey("born")?n.getLong("born"):-1;
        return f;
    }
}
