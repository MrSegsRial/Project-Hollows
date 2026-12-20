package hollow.client;

import hollow.*;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import static org.lwjgl.opengl.GL11.*;

public final class HollowRenderer extends ProjectHollow.Proxy {
    @Override public void system(hollow.SystemProfile p,boolean welcome){SystemClient.receive(p,welcome);}
    public void models() { SystemClient.init(); EtherealRender.install(); JudgeRender.install(); DodgeClient.init(); hollow.client.vfx.VfxProbe.install(); }
    public void defense(int k,int t,int w){Minecraft.getMinecraft().addScheduledTask(()->DodgeClient.signal(k,t,w));}
    public void slowed(int[] ids,int tint){DodgeClient.receive(ids,tint);}
    float shake;
    public void shake(Ethereal mob){ if(Minecraft.getMinecraft().player!=null) shake=(float)(HollowConfig.cameraShake*Math.max(0,1-mob.getDistance(Minecraft.getMinecraft().player)/18)); }
    @SubscribeEvent public void camera(net.minecraftforge.client.event.EntityViewRenderEvent.CameraSetup e){ e.setRoll(e.getRoll()+shake*(float)Math.sin(System.nanoTime()*5e-8));shake*=.92f; }
    final StainRenderer stains=new StainRenderer();
    public void stains(long[] data){Minecraft.getMinecraft().addScheduledTask(()->stains.sync(data));}
    final CrystalRenderer bundles=new CrystalRenderer();
    @Override public Crystal at(net.minecraft.util.math.BlockPos p) { return bundles.cells.get(p); }
    @Override public void crystals(long[] data) {
        Minecraft.getMinecraft().addScheduledTask(()->bundles.sync(data));
    }
    final Atmosphere atmosphere=new Atmosphere();
    @Override public void air(int state) {
        Minecraft.getMinecraft().addScheduledTask(()->atmosphere.set(state));
    }
    private long[] cracks=new long[0];
    @Override public void fractures(long[] data) {
        Minecraft.getMinecraft().addScheduledTask(()->{ cracks=data; });
    }
    private double[] view=new double[0];

    public HollowRenderer() { MinecraftForge.EVENT_BUS.register(this); MinecraftForge.EVENT_BUS.register(atmosphere); }

    @Override public void receive(double[] data) {
        Minecraft.getMinecraft().addScheduledTask(()->{ view=data; });
    }

    @SubscribeEvent public void unload(WorldEvent.Unload event) {
        if (event.getWorld().isRemote) { view=new double[0]; cracks=new long[0]; atmosphere.reset(); stains.sync(new long[0]); bundles.sync(new long[0]); }
    }

    @SubscribeEvent public void draw(RenderWorldLastEvent event) {
        Minecraft mc=Minecraft.getMinecraft();
        Entity e=mc.getRenderViewEntity();
        if(e!=null&&e.dimension==0)atmosphere.sky(mc.world.getTotalWorldTime()+event.getPartialTicks());
        if (e==null || e.dimension!=0 || (view.length==0 && cracks.length==0 && bundles.cells.isEmpty() && stains.batches.isEmpty())) return;
        float t=event.getPartialTicks();
        Vec3d camera=ActiveRenderInfo.projectViewFromEntity(e,t);
        double x=e.lastTickPosX+(e.posX-e.lastTickPosX)*t;
        double y=e.lastTickPosY+(e.posY-e.lastTickPosY)*t;
        double z=e.lastTickPosZ+(e.posZ-e.lastTickPosZ)*t;
        float phase=(mc.world.getTotalWorldTime()%160+t)/160f;
        // Raw compatibility GL calls stay inside the attribute stack to preserve Minecraft's cache.
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        try {
            glDisable(GL_TEXTURE_2D);
            glDisable(GL_LIGHTING);
            glDisable(GL_FOG);
            glDisable(GL_CULL_FACE);
            glDisable(GL_ALPHA_TEST);
            glEnable(GL_DEPTH_TEST);
            glEnable(GL_BLEND);
            glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            glShadeModel(GL_SMOOTH);
            for (int i=0;i<view.length;i+=4) {
                double r=view[i+3];
                Vec3d v=camera.subtract(view[i],view[i+1],view[i+2]);
                double d=v.length();
                if (r<=0 || d-r>HollowConfig.visibility) continue;
                glPushMatrix();
                try {
                    glTranslated(view[i]-x,view[i+1]-y,view[i+2]-z);
                    glRotated(Math.toDegrees(Math.atan2(v.x,v.z)),0,1,0);
                    glRotated(-Math.toDegrees(Math.atan2(v.y,Math.hypot(v.x,v.z))),1,0,0);
                    int n=d>4*r?Math.max(8,HollowConfig.segments/2):HollowConfig.segments;
                    sphere(r,d,n,phase);
                } finally { glPopMatrix(); }
            }
            stains.draw(x,y,z);
            bundles.draw(x,y,z);
            FractureRenderer.draw(cracks,x,y,z,camera,phase);
        } finally { glPopAttrib(); }
    }

    // Camera lies on local +Z. Outside, stop at the true tangent circle.
    private void sphere(double r,double d,int n,float phase) {
        boolean inside=d<=r;
        double end=inside?Math.PI:Math.acos(r/d);
        int bands=Math.max(4,(int)Math.ceil(n*end/(2*Math.PI)));
        glDepthMask(!inside);
        glColor4f(0,0,0,1);
        for (int j=0;j<bands;j++) {
            double a=end*j/bands,b=end*(j+1)/bands;
            double u=r*Math.sin(a),v=r*Math.sin(b),za=r*Math.cos(a),zb=r*Math.cos(b);
            glBegin(GL_QUAD_STRIP);
            for (int k=0;k<=n;k++) {
                double theta=k*2*Math.PI/n,c=Math.cos(theta),s=Math.sin(theta);
                if (inside) tint(phase+(float)k/n,.12f);
                glVertex3d(c*u,s*u,za);
                glVertex3d(c*v,s*v,zb);
            }
            glEnd();
        }
        if (inside) return;
        glDepthMask(false);
        double edge=r*Math.sin(end),z=r*Math.cos(end);
        for (int j=0;j<2;j++) {
            glBegin(GL_QUAD_STRIP);
            for (int k=0;k<=n;k++) {
                double theta=k*2*Math.PI/n,c=edge*Math.cos(theta),s=edge*Math.sin(theta);
                float hue=phase+(float)k/n;
                double width=.075+.018*Math.sin(6*theta+phase*4*Math.PI);
                tint(hue,j==0?1f:.84f);
                glVertex3d(c*(1+j*.012),s*(1+j*.012),z);
                tint(hue,j==0?.84f:0f);
                glVertex3d(c*(1+(j==0?.012:width)),s*(1+(j==0?.012:width)),z);
            }
            glEnd();
        }
    }

    private void tint(float hue,float alpha) {
        int rgb=Color.HSBtoRGB(hue,.83f,1);
        glColor4f((rgb>>16&255)/255f,(rgb>>8&255)/255f,(rgb&255)/255f,alpha);
    }
}
