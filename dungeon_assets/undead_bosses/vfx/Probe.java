import hollow.client.vfx.LegionFx;
import hollow.client.vfx.LegionFx.*;
import com.google.gson.Gson;
import java.io.*;
import java.util.*;
public class Probe implements Pose {
 Map<String,V[]> paths=new HashMap<>();
 public V at(String name,double t){return paths.get(name)[(int)Math.round(4*t)];}
 public V ground(V p){return new V(p.x,0,p.z);}
 public V target(int t){return new V(0,0,-1.65);}
 public V projectile(double t){return at("socket_projectile",18).plus(0,0,-.25*(t-18));}
 public static void main(String[] args)throws Exception{
  Gson gson=new Gson();
  Map<String,Cue[]> scores=gson.fromJson(new FileReader("legion_fx.json"),new com.google.gson.reflect.TypeToken<Map<String,Cue[]>>(){}.getType());
  int[] vertices={0};
  int[] peak=new int[3];
  DataOutputStream out=new DataOutputStream(new BufferedOutputStream(System.out));
  for(String key:scores.keySet()){
   Probe p=new Probe();
   for(Cue c:scores.get(key))for(String name:new String[]{c.node,"socket_edge","socket_weapon"}){
    V[] path=new V[500];Arrays.fill(path,new V(0,1,0));p.paths.put(name,path);
   }
   for(int q=0;q<3;q++){
    LegionFx mesh=new LegionFx((v,r,a)->{
     if(!Double.isFinite(v.x+v.y+v.z+a)||a<0||a>1)throw new AssertionError();
     vertices[0]++;
    },q);
    for(double t=0;t<90;t+=.5){
     vertices[0]=0;mesh.draw(scores.get(key),t,p);
     if(vertices[0]%3!=0)throw new AssertionError();
     peak[q]=Math.max(peak[q],vertices[0]/3);
    }
   }
  }
  System.err.println("Peak triangles "+Arrays.toString(peak));
  BufferedReader in=new BufferedReader(new InputStreamReader(System.in));
  for(String line;(line=in.readLine())!=null;){
   Probe p=gson.fromJson(line,Probe.class);
   String key=in.readLine();int ticks=Integer.parseInt(in.readLine());
   for(int t=0;t<ticks;t++){
    LegionFx mesh=new LegionFx((v,r,a)->{
     try{out.writeFloat((float)v.x);out.writeFloat((float)v.y);out.writeFloat((float)v.z);out.writeInt(r);out.writeFloat((float)a);}
     catch(IOException ex){throw new UncheckedIOException(ex);}
    },1);
    mesh.draw(scores.get(key),t,p);out.writeFloat(Float.NaN);
   }
   out.flush();
  }
 }
}
