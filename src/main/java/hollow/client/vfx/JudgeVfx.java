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
        int serial;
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
        public final Annaza actor;
        public float yaw,partial;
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
            actor=e;
            id=e.getUniqueID();
            if(cursor.serial!=e.sequence()){cursor.action=null;cursor.serial=e.sequence();}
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

    // Construct the frame only after the GL gate accepts the pass. A skipped
    // shadow/foreign pass must not advance the visible animation cursor.
    private static final class Attempt implements AdditivePass.Draw {
        final Annaza entity;
        final Skeleton rig;
        final float[][] joints;
        final float time;
        Frame frame;
        float yaw,partial;
        Attempt(Annaza e,Skeleton rig,float[][] joints,float time){
            entity=e;
            this.rig=rig;
            this.joints=joints;
            this.time=time;
        }
        public void render(VfxProgram active){
            frame=new Frame(entity,rig,joints,time,clocks.computeIfAbsent(entity,key->new Cursor()));
            frame.yaw=yaw;frame.partial=entity.updateBlocked?0:partial;
            layer.draw(frame,active);
        }
    }

    public static Set<JudgeRig.Fx> render(Annaza e,Skeleton rig,float[][] joints,float time){
        return render(e,rig,joints,time,e.rotationYaw,0);
    }
    public static Set<JudgeRig.Fx> render(Annaza e,Skeleton rig,float[][] joints,float time,float yaw,float partial){
        if(layer==null)return Collections.emptySet();
        Attempt attempt=new Attempt(e,rig,joints,time);
        attempt.yaw=yaw;attempt.partial=partial;
        try{
            AdditivePass.draw(program,program!=null&&HollowConfig.vfxShaders,attempt);
        }catch(RuntimeException ex){
            // Drop any partial replacement claims. The owner retains program ownership.
            install(null,null);
            org.apache.logging.log4j.LogManager.getLogger("ProjectHollow/VFX")
                .error("Disabled optional judge layer during "+e.currentAction()+" at tick "+e.localTick(),ex);
            return Collections.emptySet();
        }
        Frame frame=attempt.frame;
        return frame==null||frame.replaced==null?Collections.emptySet():frame.replaced;
    }
}
