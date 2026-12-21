package hollow.client.vfx;

import hollow.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import static java.lang.Math.*;
import static org.lwjgl.opengl.GL11.*;
import static hollow.CrimsonField.*;
import static hollow.JudgeRig.*;

/** Compatibility-profile port of Flow. One reusable station buffer for all actors. */
public final class Flow implements JudgeVfx.Layer,DynamicStrip.Station {
    private final VfxProgram shader=new VfxProgram("flow");
    private final Map<Annaza,History> actors=new WeakHashMap<>();
    private static final class History {
        final double[][][] world=new double[2][10][9];
        int rows,serial;
        String pose;
        double last,x,y,z;
    }
    private final double[] buffer=new double[257*14];
    private final double[][] local=new double[10][9];
    private final double[] edge=new double[3],old=new double[3];
    private int segments,q,n,budget;
    private boolean packed;
    private double t,x,y,z,cs,sn;
    private static final Vec3d[][] REST={
        {new Vec3d(-.397,1.307,-.219),new Vec3d(-.397,1.33975,-.964),new Vec3d(-.397,1.438,-1.709)},
        {new Vec3d(.397,1.307,-.219),new Vec3d(.397,1.33975,-1.064),new Vec3d(.397,1.438,-1.909)}};

    public static void install(){
        Flow f=new Flow();
        ((IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener(r->{
            f.shader.close();f.actors.clear();JudgeVfx.install(f.shader,f);
        });
        MinecraftForge.EVENT_BUS.register(f);
    }
    @SubscribeEvent public void unload(WorldEvent.Unload e){
        if(e.getWorld().isRemote){actors.clear();shader.close();}
    }
    private void vertex(int i,double x,double y,double z,double heat,double flex,double seed,double alpha){
        int k=i*7;
        buffer[k++]=x;buffer[k++]=y;buffer[k++]=z;
        if(packed){buffer[k++]=heat;buffer[k++]=flex;buffer[k++]=seed;}
        else{
            double a=min(1,max(0,(heat-.3)*4)),b=min(1,max(0,(heat-.55)*4)),c=min(1,max(0,(heat-.8)*5));
            buffer[k++]=.39+.61*a;buffer[k++]=.002+.023*a+.285*b+.62*c;buffer[k++]=.025+.02*a+.655*c;
        }
        buffer[k]=min(1,max(0,alpha));
    }
    private void strip(int count){segments=count;DynamicStrip.draw(count,this);}
    public void pair(float f){
        int k=round(f*segments)*14;
        for(int j=0;j<2;j++,k+=7){
            glColor4d(buffer[k+3],buffer[k+4],buffer[k+5],buffer[k+6]);
            glVertex3d(buffer[k],buffer[k+1],buffer[k+2]);
        }
    }
    static void curve(double[] p,double u,double[] out){
        for(int k=0;k<3;k++)out[k]=p[k]+(p[k+6]-p[k])*u+4*u*(1-u)*(p[k+3]-(p[k]+p[k+6])*.5);
    }
    private void sparks(double x,double y,double z,double age,int count){
        if(age<0||age>=4)return;
        for(int j=0;j<count&&budget>0;j++,budget--){
            double r=.21+.16*pow(sin(j*19),2),a=cos(j*2.4)*r,b=sin(j*2.4)*r,c=.47*sin(j*7)*r;
            for(int i=0;i<2;i++){
                double d=i==0?max(0,age-.45):age+.22;
                for(int k=0;k<2;k++)vertex(2*i+k,x+d*a-b*.14*k*(1-i),y+d*b+a*.14*k*(1-i),z+d*c,1,0,.3,.93*(1-age/4));
            }
            strip(1);
        }
    }
    private void sword(History h,int hand,double power,double flash){
        for(int j=0;j<h.rows;j++)for(int k=0;k<9;k+=3){
            double[] w=h.world[hand][j];
            double dx=w[k]-x,dz=w[k+2]-z;
            local[j][k]=-dx*cs-dz*sn;local[j][k+1]=w[k+1]-y;local[j][k+2]=dx*sn-dz*cs;
        }
        double[] p=local[0];
        double ax=p[6]-p[0],ay=p[7]-p[1],az=p[8]-p[2],len=max(.001,sqrt(ax*ax+ay*ay+az*az));
        ax/=len;ay/=len;az/=len;
        double lx=-az,ly=0,lz=ax;
        if(abs(ay)>.94){lx=0;ly=az;lz=-ay;}
        len=max(.001,sqrt(lx*lx+ly*ly+lz*lz));lx/=len;ly/=len;lz/=len;
        double seed=.21+.45*hand;
        for(int j=0;j<2+2*q;j++){
            double a=j*PI/(q+1),sx=lx*cos(a)+(ly*az-lz*ay)*sin(a),
                sy=ly*cos(a)+(lz*ax-lx*az)*sin(a),sz=lz*cos(a)+(lx*ay-ly*ax)*sin(a);
            for(int layer=0;layer<2;layer++){
                for(int i=0;i<=n;i++){
                    double u=(double)i/n,taper=pow(max(0,sin(PI*u)),.38);
                    curve(p,u,edge);curve(local[min(1,h.rows-1)],u,old);
                    double dx=old[0]-edge[0],dy=old[1]-edge[1],dz=old[2]-edge[2];
                    double f=31*u-1.14*t+j*1.9,l=.53+.25*sin(f+1.5*sin(f*.41+t))+.14*sin(f*2.45-t)+.08*sin(f*5);
                    double drag=.42*(.35+l)/(.34+sqrt(dx*dx+dy*dy+dz*dz)),push=.07+.14*l;
                    double rx=edge[0]+sx*.043*taper,ry=edge[1]+sy*.043*taper,rz=edge[2]+sz*.043*taper,m=power*taper;
                    if(layer==0){
                        vertex(2*i,edge[0],edge[1],edge[2],1,0,seed,m*.55);
                        vertex(2*i+1,rx,ry,rz,.79,.06,seed,m*.55);
                    }else{
                        vertex(2*i,rx,ry,rz,.71,.02*taper,seed,m*.67);
                        vertex(2*i+1,rx+m*(sx*.09+ax*push+dx*drag),ry+m*(sy*.09+ay*push+dy*drag+.57*l),
                            rz+m*(sz*.09+az*push+dz*drag),.21,.82*taper,seed,m*.045);
                    }
                }
                strip(n);
            }
        }
        for(int j=1;j<h.rows;j++){
            for(int i=0;i<=n;i++){
                double u=(double)i/n;
                for(int k=0;k<2;k++){
                    double age=(j-1+k)/9.;
                    curve(local[j-1+k],.5+(u-.5)*(1-.33*age*age),edge);
                    vertex(2*i+k,edge[0],edge[1],edge[2],.28+.44*exp(-pow((u-.93)*12,2)),.12,seed,power*.48*pow(1-age,1.6)*sin(PI*u));
                }
            }
            strip(n);
        }
        sparks(p[3],p[4],p[5],flash,HollowConfig.vfxQuality.sparks);
    }
    private void ring(double radius,double age,double strength){
        int count=n*2;
        for(int i=0;i<=count;i++){
            double a=i*2*PI/count,r=radius+.035*sin(14*a-age);
            vertex(2*i,r*cos(a),.06,r*sin(a),.86,0,.37,strength);
            vertex(2*i+1,(r+.19)*cos(a),.19+.18*pow(sin(11*a+age),2),(r+.19)*sin(a),.18,.55,.37,0);
        }
        strip(count);
    }
    private void site(Site s,double age){
        Cast c=s.cast;
        if(s.kind==RING){ring(age<0?c.max_radius:s.radius(age),age,age<0?.38:.93);return;}
        if(s.kind==JET && age<0){ring(c.footprint_radius,age,.88);return;}
        int count=s.kind==JET?max(8,n/2):n;
        boolean cross="cross".equals(c.shape);
        if(s.kind==SHOT){
            glTranslated(0,0,-s.travel(age));
            glRotated(c.roll_deg,0,0,1);
        }
        for(int sign=-1;sign<=1;sign+=2){
            for(int j=0;j<2+q;j++)for(int b=0;b<4+2*q;b++){
                double angle=2*PI*b/(4+2*q);
                for(int i=0;i<=count;i++){
                    double u=(double)i/count,v=2*u-1;
                    double px,py,pz,r,alpha;
                    if(s.kind==JET){
                        double a=j*2.4+u*5-age*.53,lift=min(1,(age+.4)/2.3)*min(1,(14-age)/7);
                        px=cos(a)*(.09+.24*j)*u; pz=sin(a)*(.09+.24*j)*u;
                        py=u*(c.height-.66*j)*lift*(.89+.11*sin(age+j));
                        r=(.81-.13*j)*(1-pow(u,1.6))*(.84+.16*sin(18*u-age*1.6+j));
                        alpha=lift*(1-u*.58)*(j==0?.74:.39);
                    }else{
                        double taper=pow(max(0,1-v*v),.65),a=10*v+age*1.4+j*2.1;
                        px=v*c.span/2+sin(a)*.16*taper;py=(cross?sign*v*c.span/2:0)+cos(a)*.16*taper;
                        pz=.16*c.span*v*v+(.4*sin(a*3)+j*1.55)*.16*taper;
                        r=(cross?.49:.29)*taper*(s.action.equals(Annaza.FINAL)?1.32:1);
                        alpha=min(1,(c.range_blocks-s.travel(age))/c.speed_blocks_per_tick/2)*(j==0?1:.42);
                    }
                    double a=r*cos(angle),d=r*sin(angle);
                    vertex(i*2,px,py,pz,.94,.01,.33+j*.13,alpha*1.12/(2+q));
                    vertex(i*2+1,px+(s.kind==JET?a:cross?-sign*a:0),py+(s.kind==JET?0:a),pz+d,.08,.8,.33+j*.13,.005);
                }
                strip(count);
            }
            if(!cross)break;
        }
        if(s.kind==JET)sparks(0,.2,0,age,2+q*2);
        else if(cross)sparks(0,0,0,age%4,8);
    }
    private static double envelope(double d){
        if(d< -6||d>5)return 0;
        if(d< -2)return .54*(d+6)/4;
        if(d<0)return 1+.23*d;
        return d<1?1-.08*d:.92*(5-d)/4;
    }
    public void draw(JudgeVfx.Frame f,VfxProgram active){
        Annaza e=f.actor;
        if("death".equals(f.pose)){actors.remove(e);return;}
        packed=active!=null;
        t=f.poseTime;
        q=packed?HollowConfig.vfxQuality.ordinal():0;
        n=min(HollowConfig.vfxSegments,packed?HollowConfig.vfxQuality.segments:16);
        budget=min(HollowConfig.vfxParticles*2,32*(1+q*2));
        if(packed){
            active.scalar("clock",(float)t);active.scalar("gain",1);active.scalar("erosion",0);active.integer("quality",q);
        }
        x=e.lastTickPosX+f.partial*(e.posX-e.lastTickPosX);
        y=e.lastTickPosY+f.partial*(e.posY-e.lastTickPosY);
        z=e.lastTickPosZ+f.partial*(e.posZ-e.lastTickPosZ);
        cs=cos(toRadians(f.yaw));sn=sin(toRadians(f.yaw));
        History h=actors.computeIfAbsent(e,key->new History());
        if(h.serial!=e.sequence()||!f.pose.equals(h.pose)||t<h.last||t-h.last>2||
           abs(x-h.x)+abs(y-h.y)+abs(z-h.z)>4)h.rows=0;
        if(h.rows==0||t-h.last>=.45){
            h.rows=min(q==0?6:10,h.rows+1);
            for(int side=0;side<2;side++)for(int j=h.rows-1;j>0;j--)
                System.arraycopy(h.world[side][j-1],0,h.world[side][j],0,9);
            h.last=t;
        }
        h.pose=f.pose;h.serial=e.sequence();h.x=x;h.y=y;h.z=z;
        Clip clip=clips.get(f.pose);
        for(int hand=0;hand<2;hand++){
            String bone=hand==0?"swordL":"swordR",side=hand==0?"L":"R";
            double[] live=h.world[hand][0];
            for(int j=0;j<3;j++){
                Vec3d v=f.socket(bone,REST[hand][j]);
                live[3*j]=x-v.x*cs+v.z*sn;live[3*j+1]=y+v.y;live[3*j+2]=z-v.x*sn-v.z*cs;
            }
            double power=f.second?.55:clip.strikes.length>0||clip.pillars.length>0?.16:0,flash=10;
            for(int i=0;i<clip.strikes.length;i++){
                Hit hit=clip.strikes[i];
                if(!hit.blades.contains(side))continue;
                double d=t-hit.impact;
                com.google.gson.JsonObject peaks=materials.getAsJsonObject("peaks");
                double peak=f.pose.equals(Annaza.FINAL)?materials.getAsJsonArray("verdict").get(i).getAsDouble():
                    peaks.has(hit.style)?peaks.get(hit.style).getAsDouble():.88;
                power=max(power,peak*envelope(d));
                if(d>=0&&d<4)flash=d;
            }
            if(f.pose.equals(Annaza.CHANGE)&&t>=28&&t<42)power=max(power,min(1,(t-27)*.12));
            if(f.pose.equals("twin_crimson")&&t>=6&&t<=19)power=max(power,.67);
            if(clip.markers!=null&&clip.markers.has("ignite")&&t>=clip.markers.get("ignite").getAsDouble())power=max(.7,power);
            if(clip.parry!=null&&side.equals(clip.parry.blade)){power=max(.5,power);flash=t-clip.parry.contact;}
            if(f.pose.equals("burning_judgement")){
                power=t<2?.08+.13*t:t<3?.34+.92*(t-2):t<6?1.26-.26*(t-3)/3:1-.34*(t-6)/4;
                flash=t-3;
            }
            if(power>0){
                sword(h,hand,power,flash);
                for(Fx fx:clip.effects)if("trail".equals(fx.sprite)&&bone.equals(fx.anchor)&&t>=fx.start&&t<fx.end+1)f.replace(fx);
            }
        }
        if(f.action.equals(Annaza.CHANGE)&&t>=42)ring((t-42)*.73,t,max(0,1-(t-42)/13));
        if(f.action.equals(Annaza.FINAL)&&f.tick>=86)ring((f.tick-86+f.partial)*1.25,t,.85);
        for(Site s:e.field.sites){
            glPushMatrix();
            try{
                glRotatef(f.yaw-180,0,1,0);
                glTranslated(s.origin.x-x,s.origin.y-y,s.origin.z-z);
                glRotatef(180-s.yaw,0,1,0);
                site(s,time(e)-s.start+f.partial);
            }finally{glPopMatrix();}
        }
    }
}
