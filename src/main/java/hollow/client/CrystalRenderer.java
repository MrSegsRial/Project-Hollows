package hollow.client;

import hollow.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.math.*;
import static org.lwjgl.opengl.GL11.*;

final class CrystalRenderer {
    final Map<BlockPos,Crystal> cells=new HashMap<>();
    private Map<Long,Mesh> bundles=new HashMap<>();

    void sync(long[] data) {
        Map<Long,Mesh> next=new HashMap<>();
        cells.clear();
        for(int i=0;i<data.length;i+=3) {
            Mesh m=bundles.get(data[i]);
            if(m==null || m.f.seed!=data[i+1] || m.f.descriptor()!=data[i+2])
                m=new Mesh(Crystal.visual(data[i],data[i+1],data[i+2]));
            next.put(data[i],m);
            for(BlockPos p:m.f.cells.keySet()) cells.put(p,m.f);
        }
        bundles=next;
    }

    private boolean visiblePart(Crystal f) {
        net.minecraft.world.World w=Minecraft.getMinecraft().world;
        if(w.isBlockLoaded(f.anchor)) return w.getBlockState(f.anchor).getBlock()==f.kind().block;
        for(BlockPos p:f.cells.keySet()) if(w.isBlockLoaded(p) && w.getBlockState(p).getBlock()==f.kind().block) return true;
        return false;
    }

    void draw(double x,double y,double z) {
        if(bundles.isEmpty()) return;
        Frustum frustum=new Frustum();
        frustum.setPosition(x,y,z);
        glDepthMask(true);
        glPushMatrix();
        try {
            glTranslated(-x,-y,-z);
            for(Mesh m:bundles.values()) {
                double d=m.f.anchor.distanceSqToCenter(x,y,z);
                if(d>HollowConfig.crystalDistance*HollowConfig.crystalDistance ||
                   !frustum.isBoundingBoxInFrustum(m.f.bounds) || !visiblePart(m.f)) continue;
                int detail=Math.min(HollowConfig.crystalDetail,d>4096?1:d>1024?2:3);
                m.draw(detail);
            }
        } finally { glPopMatrix(); }
    }

    // Facet data is rebuilt only when the seed, stage or distance band changes.
    static final class Mesh {
        final Crystal f;
        int level;
        double[] points=new double[384];
        int size;
        static final int[] DARK={0x130e29,0x251344,0x0b1025,0x221446,0x37245e,0x100e25};
        static final int[] BODY={0x5133ab,0x271753,0x9254ec,0x4634a5,0x632ecc,0x293681};
        static final int[] CROWN={0x67f2ff,0x7747ed,0xd297ff,0x4d61d4,0xa66cfc,0x678fff};
        Mesh(Crystal f) { this.f=f; }
        void vertex(Vec3d p,int rgb) {
            if(size+4>points.length) points=Arrays.copyOf(points,points.length*2);
            points[size++]=p.x;
            points[size++]=p.y;
            points[size++]=p.z;
            points[size++]=rgb;
        }
        Vec3d mix(Vec3d a,Vec3d b,double k) { return a.scale(1-k).add(b.scale(k)); }
        void ribbon(Vec3d a,Vec3d b,Vec3d c,Vec3d d,int color) {
            vertex(a,color); vertex(b,color); vertex(c,color);
            vertex(a,color); vertex(c,color); vertex(d,color);
        }
        void build(int detail) {
            size=0;
            level=detail;
            Random rng=new Random(f.seed);
            int sides=detail==1?4:6;
            for(Crystal.Shard s:f.shards) {
                Vec3d[] foot=new Vec3d[sides],waist=new Vec3d[sides],end=new Vec3d[sides];
                for(int j=0;j<sides;j++) {
                    double a=s.twist+j*Math.PI*2/sides;
                    Vec3d dir=f.u.scale(Math.cos(a)).add(f.v.scale(Math.sin(a)));
                    double t=.64+rng.nextDouble()*.13;
                    foot[j]=s.base.add(dir.scale(s.size(0)));
                    waist[j]=s.point(.18).add(dir.scale(s.size(.18)));
                    end[j]=s.point(t).add(dir.scale(s.size(t)));
                }
                int phase=rng.nextInt(6);
                for(int j=0;j<sides;j++) {
                    int k=(j+1)%sides,idx=(phase+j)%6,body=BODY[idx],dark=DARK[idx],bright=CROWN[idx];
                    vertex(s.base,dark); vertex(foot[j],dark); vertex(foot[k],dark);
                    vertex(foot[j],0x0b0818); vertex(foot[k],dark); vertex(waist[j],body);
                    vertex(waist[j],body); vertex(waist[k],dark); vertex(foot[k],dark);
                    vertex(waist[j],dark); vertex(waist[k],body); vertex(end[k],bright);
                    vertex(waist[j],dark); vertex(end[k],body); vertex(end[j],bright);
                    vertex(end[j],body); vertex(end[k],bright); vertex(s.tip,idx%3==0?0xe0ffff:0xbdb2ff);
                    if(detail<2) continue;
                    Vec3d lift=end[j].subtract(s.point(.7)).scale(.013);
                    Vec3d a=waist[j].add(lift),b=end[j].add(lift);
                    Vec3d c=mix(end[j],end[k],.037).add(lift);
                    ribbon(a,b,c,mix(waist[j],waist[k],.03).add(lift),idx%3==0?0x8dfbff:0x9770fd);
                    vertex(b,0xd2ebff); vertex(c,0x92edff); vertex(s.tip,0xffffff);
                    if(detail==3) {
                        Vec3d from=mix(a,b,.25),to=mix(a,b,.49);
                        Vec3d spur=mix(to,mix(waist[k],end[k],.7),.53);
                        vertex(from,0x5635aa); vertex(to,0xa89bff); vertex(spur,0x67dafa);
                        if(idx%2==0) {
                            Vec3d l=mix(b,c,1.7);
                            ribbon(l,mix(end[k],b,.12).add(lift),mix(end[k],b,.15).add(lift),mix(l,a,.032),0xb8ffff);
                        }
                    }
                }
            }
        }
        void draw(int detail) {
            if(level!=detail) build(detail);
            glBegin(GL_TRIANGLES);
            for(int j=0;j<size;j+=4) {
                int color=(int)points[j+3];
                glColor3ub((byte)(color>>16),(byte)(color>>8),(byte)color);
                glVertex3d(points[j],points[j+1],points[j+2]);
            }
            glEnd();
        }
    }
}
