package projecthollow.client.ethereal;

import com.google.gson.Gson;
import java.io.Reader;
import java.util.Map;
import org.lwjgl.opengl.GL11;

/** Client only. Supply a bound atlas and a modelview in block units. */
public final class EtherealMesh {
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

    public EtherealMesh(Reader rig, Reader motion) {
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
        return pose;
    }
    private static void add(float[] dst,float[] src,float weight) {
        if (src!=null) for(int i=0;i<src.length;i++) dst[i]+=weight*src[i];
    }

    public void draw(float[][] pose) { drawChildren("",pose,0); }

    // Pass 0 draws the full base, 1 excludes the nucleus, 2 draws only it.
    public void drawBodyLight(float[][] pose) { drawChildren("",pose,1); }
    public void drawCoreLight(float[][] pose) { drawChildren("",pose,2); }
    public static float pulse(float ageTicks) {
        return 0.60f + 0.40f*(float)Math.cos(ageTicks*Math.PI/16.0);
    }

    private void drawChildren(String parent,float[][] pose,int pass) {
        for(int i=0;i<bones.length;i++) {
            Bone b=bones[i];
            if (!parent.equals(b.parent)) continue;
            float[] o=b.pivot, a=pose[i];
            GL11.glPushMatrix();
            GL11.glTranslatef(o[0]+a[3],o[1]+a[4],o[2]+a[5]);
            GL11.glRotatef(a[2],0,0,1);
            GL11.glRotatef(a[1],0,1,0);
            GL11.glRotatef(a[0],1,0,0);
            GL11.glTranslatef(-o[0],-o[1],-o[2]);
            boolean nucleus = "nucleus".equals(b.name);
            if (pass == 0 || (pass == 2) == nucleus) {
            GL11.glBegin(GL11.GL_TRIANGLES);
            for(Part p:b.parts) for(int[] face:p.faces) {
                float[] v=p.vertices[face[0]], w=p.vertices[face[1]], x=p.vertices[face[2]];
                float ax=w[0]-v[0], ay=w[1]-v[1], az=w[2]-v[2];
                float bx=x[0]-v[0], by=x[1]-v[1], bz=x[2]-v[2];
                float nx=ay*bz-az*by, ny=az*bx-ax*bz, nz=ax*by-ay*bx;
                float len=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);
                GL11.glNormal3f(nx/len,ny/len,nz/len);
                for(int k=0;k<3;k++) {
                    float[] point=p.vertices[face[k]];
                    GL11.glTexCoord2f((p.tile%3*64+(k==1?62:2))/192f,
                                      (p.tile/3*64+(k==2?62:2))/128f);
                    GL11.glVertex3f(point[0],point[1],point[2]);
                }
            }
            GL11.glEnd();
            }
            drawChildren(b.name,pose,pass);
            GL11.glPopMatrix();
        }
    }
}
