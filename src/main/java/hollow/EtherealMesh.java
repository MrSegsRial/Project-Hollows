package hollow;
import java.io.Reader;
import org.lwjgl.opengl.GL11;

public final class EtherealMesh extends Skeleton {
    public EtherealMesh(Reader rig,Reader motion){super(rig,motion);}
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
