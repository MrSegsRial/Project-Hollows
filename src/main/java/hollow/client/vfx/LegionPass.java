package hollow.client.vfx;
import static org.lwjgl.opengl.GL11.*;

/** Client/render thread only. One reusable scratch buffer per render thread. */
public final class LegionPass implements LegionFx.Sink {
    private final double[] xyz = new double[4096*3];
    private final int[] rgb = new int[4096];
    private final float[] alpha = new float[4096];
    private final LegionFx[] meshes = {
        new LegionFx(this,0),new LegionFx(this,1),new LegionFx(this,2)
    };
    private int count;

    @Override public void vertex(LegionFx.V p,int color,double opacity) {
        if (count>=rgb.length || !Double.isFinite(p.x+p.y+p.z+opacity))
            throw new IllegalArgumentException("Invalid Legion FX mesh");
        int i=count++;
        xyz[i*3]=p.x;xyz[i*3+1]=p.y;xyz[i*3+2]=p.z;
        rgb[i]=color;alpha[i]=(float)opacity;
    }

    public AdditivePass.Path draw(VfxProgram program,boolean shaders,int quality,
            LegionFx.Cue[] cues,double tick,LegionFx.Pose pose,LegionFx.V camera) {
        count=0;
        meshes[quality].draw(cues,tick,pose);
        if(count==0)return AdditivePass.Path.SKIPPED;
        return AdditivePass.draw(program,shaders,active->{
            if(active!=null)active.scalar("ticks",(float)tick);
            glBegin(GL_TRIANGLES);
            try {
                for(int i=0;i<count;i++) {
                    int c=rgb[i];
                    glColor4f(((c>>16)&255)/255f,((c>>8)&255)/255f,(c&255)/255f,alpha[i]);
                    glVertex3d(xyz[3*i]-camera.x,xyz[3*i+1]-camera.y,xyz[3*i+2]-camera.z);
                }
            } finally { glEnd(); }
        });
    }
}
