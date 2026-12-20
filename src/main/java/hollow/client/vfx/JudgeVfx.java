package hollow.client.vfx;

import hollow.Annaza;
import hollow.HollowConfig;
import hollow.JudgeRig;
import hollow.Skeleton;
import java.util.*;
import net.minecraft.util.math.Vec3d;

/** Optional client layer in the already posed judge's local coordinate system. */
public final class JudgeVfx {
    private JudgeVfx(){}
    public interface Layer {
        void draw(Frame frame,VfxProgram active);
    }
    private static Layer layer;
    private static VfxProgram program;
    private static final Map<Annaza,Cursor> clocks=new WeakHashMap<>();

    /** Install on the render thread. The caller owns the program and its reload listener. */
    public static void install(VfxProgram shader,Layer renderer){
        program=shader;
        layer=renderer;
        clocks.clear();
    }

    static final class Cursor {
        String action;
        int tick;
        int advance(String name,int now){
            int previous=name.equals(action)&&now>=tick?tick:now-1;
            action=name;
            tick=now;
            return previous;
        }
    }

    public static final class Frame {
        public final UUID id;
        public final String action,pose;
        public final boolean second;
        public final int tick,previous;
        public final float poseTime;
        public final JudgeRig.Clip clip;
        private final Skeleton rig;
        private final float[][] joints;
        private Set<JudgeRig.Fx> replaced;

        Frame(Annaza e,Skeleton rig,float[][] joints,float time,Cursor cursor){
            id=e.getUniqueID();
            action=e.currentAction();
            pose=e.pose();
            tick=e.localTick();
            previous=cursor.advance(action,tick);
            poseTime=time;
            second=e.second();
            clip=e.clip();
            this.rig=rig;
            this.joints=joints;
        }

        public boolean crossed(int marker){return previous<marker&&marker<=tick;}
        public Vec3d socket(String bone,Vec3d restPoint){return rig.transformBone(restPoint,joints,bone);}
        public double[][][][] blades(){return JudgeRig.tracks.get(pose);}
        /** Claim only an authored effect actually drawn this frame. */
        public void replace(JudgeRig.Fx fx){
            if(replaced==null)replaced=new HashSet<>();
            replaced.add(fx);
        }
    }

    public static Set<JudgeRig.Fx> render(Annaza e,Skeleton rig,float[][] joints,float time){
        if(layer==null)return Collections.emptySet();
        Frame frame=new Frame(e,rig,joints,time,clocks.computeIfAbsent(e,key->new Cursor()));
        AdditivePass.draw(program,program!=null&&HollowConfig.vfxShaders,active->layer.draw(frame,active));
        return frame.replaced==null?Collections.emptySet():frame.replaced;
    }
}
