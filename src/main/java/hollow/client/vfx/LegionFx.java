package hollow.client.vfx;
import static java.lang.Math.*;

/** Pure Java 8. Emit independent triangles in world blocks, no GL state here. */
public final class LegionFx {
 public static final class Cue {
  public String kind,node;
  public int start,end,rgb,lock;
  public double radius;
 }
 public static final class V {
  public final double x,y,z;
  public V(double x,double y,double z){this.x=x;this.y=y;this.z=z;}
  public V plus(double a,double b,double c){return new V(x+a,y+b,z+c);}
  V mix(V b,double u){return plus((b.x-x)*u,(b.y-y)*u,(b.z-z)*u);}
 }
 public interface Pose {
  V at(String socket,double tick);
  V ground(V point);
  V target(int tick);
  V projectile(double tick);
 }
 public interface Sink {void vertex(V v,int rgb,double alpha);}
 private final Sink sink;
 private final int n;
 private int color;
 private static final double TAU=2*PI;
 public LegionFx(Sink sink,int quality){
  this.sink=sink;n=quality<=0?12:quality==1?24:40;
 }
 private void v(V p,double a){sink.vertex(p,color,a);}
 private void band(V a,V b,V c,V d,double lo,double hi){
  v(a,lo);v(b,hi);v(c,lo);v(c,lo);v(b,hi);v(d,hi);
 }
 private V polar(V p,double a,double r,double y){return p.plus(cos(a)*r,y,sin(a)*r);}
 private void ring(V p,double r,double width,double alpha,double spin,int teeth){
  V a=null,b=null;
  for(int j=0;j<=n;j++){
   double t=TAU*j/n+spin;
   V c=polar(p,t,max(0,r-width),0),d=polar(p,t,r,teeth==0?.015:.05+teeth*(.5+.5*cos(6*t-spin))*.12);
   if(j>0)band(a,b,c,d,.035*alpha,alpha);
   a=c;b=d;
  }
 }
 private void gem(V p,double r,double h,double spin,double alpha){
  V top=p.plus(0,h,0),bottom=p.plus(0,-h,0);
  for(int j=0;j<4;j++){
   V a=polar(p,spin+PI*j/2,r,0),b=polar(p,spin+PI*(j+1)/2,r,0);
   v(top,.1*alpha);v(a,alpha);v(b,alpha);
   v(bottom,.1*alpha);v(b,alpha);v(a,alpha);
  }
 }
 private void coil(V p,double r,double h,double spin,double alpha){
  for(int s=0;s<2;s++){
   V a=null,b=null;
   for(int j=0;j<=n;j++){
    double u=(double)j/n,t=spin+s*PI+u*TAU*1.5;
    V c=polar(p,t,r*(.4+.6*sin(PI*u)),h*(u-.5)),d=c.plus(0,.08+.09*sin(PI*u),0);
    if(j>0)band(a,b,c,d,.02,alpha*sin(PI*u));
    a=c;b=d;
   }
  }
 }
 private void dome(V p,double r,double alpha,double spin){
  for(int i=0;i<n/2;i++){
   double t=spin+i*TAU/(n/2);
   V a=null,b=null;
   for(int j=0;j<=6;j++){
    double u=j*PI/12;
    V c=polar(p,t,r*cos(u),r*sin(u)),d=polar(p,t+.04,r*cos(u),r*sin(u));
    if(j>0)band(a,b,c,d,.04*alpha,.7*alpha);
    a=c;b=d;
   }
  }
  ring(p,r,.16,alpha,spin,0);
 }
 private void blade(Pose pose,double t,Cue c,double fade){
  int steps=n/2;
  V a=null,b=null;
  for(int j=0;j<=steps;j++){
   double f=(double)j/steps,time=max(c.start,t-(1-f)*4);
   V tip=pose.at(c.node,time),base=pose.at("socket_weapon",time);
   V inner=tip.mix(base,c.radius*f);
   if(j>0){
    band(a,b,inner,tip,.015*f*fade,.49*f*f*fade);
    band(b.mix(a,.08),b,tip.mix(inner,.08),tip,.15*f*fade,.88*f*fade);
   }
   a=inner;b=tip;
  }
 }
 public void draw(Cue[] score,double t,Pose pose){
  if(score==null)return;
  for(Cue c:score){
   if(t<c.start||t>=c.end)continue;
   double age=t-c.start,u=age/(c.end-c.start),r=c.radius,fade=min(1,(1-u)*3),spin=t*.28;
   V p=pose.at(c.node,c.lock<0?t:c.lock);
   color=c.rgb;
   switch(c.kind){
    case "trail":blade(pose,t,c,fade);break;
    case "charge":
     gem(p,r*(.35+.65*u),r*1.6,spin,.55);
     ring(p,r*(1.6-u),.09,.75,spin,1);break;
    case "ring":
     ring(pose.ground(p).plus(0,.04,0),r*(1-pow(1-u,2)),.12+.28*u,fade,spin,2);break;
    case "shards":
     for(int j=0;j<n/2;j++){
      double a=j*2.39996,d=r*u*(1.2+sin(j*13)*.5);
      gem(polar(p,a,d,r*(u*(2.8+cos(j*9))-3*u*u)),.045*fade,.19*fade,a+spin,.8*fade);
     }break;
    case "guard":dome(p.plus(0,-r*.45,0),r,.68*fade,spin*.2);break;
    case "helix":coil(p,r,r*2.4,spin,fade);break;
    case "lance":{
     V q=pose.projectile(t);
     if(q!=null){gem(q,r,.44,spin,.9);coil(q,r,.55,spin,.8);}
     break;}
    case "barrier":dome(pose.ground(p),r*min(1,u*4),fade,spin*.25);break;
    case "repel":dome(p,r*u,fade,spin);break;
    case "seal":case "blight":case "summon":{
     V q=pose.target(c.lock);
     if(q==null)break;
     q=pose.ground(q).plus(0,.05,0);
     if(c.kind.equals("seal")){
      ring(q,r,.13,fade*.75,spin,1);ring(q,r*.7,.06,fade*.7,-spin,0);
     }else if(c.kind.equals("summon")){
      coil(q.plus(0,1,0),r,2.3,spin,fade);
      for(int j=0;j<6;j++)gem(polar(q,j*TAU/6,r*.7,2*u),.12,.55,spin,fade);
     }else for(int j=0;j<n/2;j++){
      double h=(.4+.25*sin(spin+j))*fade;
      gem(polar(q,j*2.4,r*sqrt(2.*j/n),h),.18,h,spin,fade);
     }
     break;}
    case "spectral":{
     V tip=pose.at("socket_edge",t);
     for(int j=0;j<n/2;j++){
      double f=j*2./n;
      gem(p.mix(tip,f),r*(.7+.25*sin(3*j+spin)),r*(1.4+sin(spin+j)),spin,.58);
     }
     break;}
    default:throw new IllegalArgumentException(c.kind);
   }
  }
 }
}
