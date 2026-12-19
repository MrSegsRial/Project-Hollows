package hollow;
import net.minecraft.util.math.Vec3d;

import com.google.gson.Gson;
import java.io.Reader;
import java.util.Map;


/** Shared pose sampling for rendering and server-side nucleus tests. */
public class Skeleton {
    static class Part { int tile; float[][] vertices; int[][] faces; }
    static class Bone { String name, parent; float[] pivot; Part[] parts; }
    static class Key { float time; Map<String,float[]> pose; }
    public static class Contact { public float tick; public String foot; }
    public static class Clip {
        public int ticks;
        public boolean loop;
        public int[] impact;
        public Contact[] contacts = new Contact[0];
        public float[] speed_bps = new float[0];
        Key[] keys;
    }
    static class Clips extends java.util.HashMap<String,Clip> {
        private static final long serialVersionUID = 1L;
    }
    final Bone[] bones;
    public final Map<String,Clip> clips;

    public Skeleton(Reader rig, Reader motion) {
        Gson gson = new Gson();
        bones = gson.fromJson(rig, Bone[].class);
        clips = gson.fromJson(motion, Clips.class);
    }

    public float[][] sample(String name, float tick, float pitch, float yaw) {
        Clip clip = clips.get(name);
        float t = Math.max(0,tick);
        t = clip.loop ? t % clip.ticks : Math.min(t,clip.ticks);
        int j = 1;
        while (j < clip.keys.length-1 && t > clip.keys[j].time) j++;
        Key a = clip.keys[j-1], b = clip.keys[j];
        float u = (t-a.time)/(b.time-a.time);
        u = u*u*(3-2*u);
        float[][] pose = new float[bones.length][6];
        for (int i=0;i<bones.length;i++) {
            String id = bones[i].name;
            add(pose[i],a.pose.get(id),1-u);
            add(pose[i],b.pose.get(id),u);
            if ("head".equals(id)) {
                pose[i][0] += pitch;
                pose[i][1] += yaw;
            }
        }
        if(name.equals("walk") && clips.containsKey("sprint") && !clips.containsKey("twin_crimson")){
            // Heavy rigs share the same hierarchy. Preserve the authored torso and arm sway.
            plant(pose,"legL",t);
            plant(pose,"legR",(t+16)%32);
        }
        return pose;
    }
    private int bone(String name){
        for(int i=0;i<bones.length;i++)if(bones[i].name.equals(name))return i;
        throw new IllegalArgumentException(name);
    }
    // Two-link sagittal solve. During stance the ankle moves back at exactly the
    // distance the entity moved forward. The return stroke lands with matched velocity.
    private void plant(float[][] pose,String side,double t){
        int hip=bone(side),knee=bone(side+"Knee"),foot=bone(side+"Foot");
        float[] h=bones[hip].pivot,k=bones[knee].pivot,f=bones[foot].pivot;
        double a=Math.hypot(h[1]-k[1],h[2]-k[2]),b=Math.hypot(k[1]-f[1],k[2]-f[2]);
        double swing=Math.max(0,(t-16)/16);
        double z=2.1/20*(t-8-32*HeavyMotion.ease(0,1,swing));
        double down=h[1]+pose[bone("pelvis")][4]-.282-.32*Math.pow(Math.sin(Math.PI*swing),2);
        double d=Math.min(a+b-1e-6,Math.hypot(z,down));
        double bindA=Math.atan2(h[2]-k[2],h[1]-k[1]);
        double bindB=Math.atan2(f[2]-k[2],k[1]-f[1]);
        pose[hip][0]=(float)Math.toDegrees(Math.atan2(-z,down)+Math.acos((d*d+a*a-b*b)/(2*a*d))-bindA);
        pose[knee][0]=(float)Math.toDegrees(bindA+bindB-Math.acos((d*d-a*a-b*b)/(2*a*b)));
        pose[foot][0]=-pose[hip][0]-pose[knee][0];
    }

    private static void add(float[] dst,float[] src,float weight) {
        if (src!=null) for(int i=0;i<src.length;i++) dst[i]+=weight*src[i];
    }


    Vec3d transform(Vec3d point,float[][] pose) {
        return transformBone(point,pose,"nucleus");
    }
    public Vec3d transformBone(Vec3d point,float[][] pose,String name){
        for(int depth=0;depth<bones.length && !name.isEmpty();depth++){
            for(int i=0;i<bones.length;i++)if(bones[i].name.equals(name)){
                Bone b=bones[i];
                float[] k=pose[i];
                Vec3d pivot=new Vec3d(b.pivot[0],b.pivot[1],b.pivot[2]);
                Vec3d v=point.subtract(pivot).rotatePitch((float)Math.toRadians(-k[0])).rotateYaw((float)Math.toRadians(k[1]));
                double z=Math.toRadians(k[2]);
                point=new Vec3d(v.x*Math.cos(z)-v.y*Math.sin(z),v.y*Math.cos(z)+v.x*Math.sin(z),v.z)
                    .add(pivot).add(k[3],k[4],k[5]);
                name=b.parent;
                break;
            }
        }
        return point;
    }
}
