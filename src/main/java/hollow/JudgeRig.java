package hollow;

import java.io.*;
import java.util.*;
import com.google.gson.Gson;
import net.minecraft.util.math.*;

public final class JudgeRig {
    public static final String ROOT="ethereal_assets/black_death/annaza/";
    public static Reader read(String path){
        return new InputStreamReader(JudgeRig.class.getResourceAsStream("/assets/projecthollow/"+ROOT+path),java.nio.charset.StandardCharsets.UTF_8);
    }
    static <T> T load(String path,Class<T> type){
        try(Reader r=read(path)){return new Gson().fromJson(r,type);}
        catch(IOException ex){throw new IllegalStateException(ex);}
    }
    public static class Hit {
        public int warning,bright,impact;
        public String blades,indicator,style;
        public boolean fatal,parryable;
    }
    public static class Fx {
        public String sprite,anchor;
        public int start,end,count;
        public float width;
    }
    public static class Clip {
        public int duration;
        public Hit[] strikes=new Hit[0];
        public double[][] root_curve;
        public int[] hide_ticks;
        public Map<String,double[]> sound_cues;
        public Fx[] effects=new Fx[0];
        public Hit at(int age){
            for(Hit h:strikes)if(h.impact==age)return h;
            return null;
        }
        public Hit next(int age){
            for(Hit h:strikes)if(age>=h.warning&&age<h.impact)return h;
            return null;
        }
        public boolean hidden(int age){return hide_ticks!=null&&age>=hide_ticks[0]&&age<=hide_ticks[1];}
        public double offset(double age,int axis){
            if(root_curve==null)return 0;
            double[] a=root_curve[0];
            for(double[] b:root_curve){
                if(b[0]>age)return a[axis]+(age-a[0])*(b[axis]-a[axis])/(b[0]-a[0]);
                a=b;
            }
            return a[axis];
        }
    }
    static class Bank {Map<String,Clip> clips;}
    static class Tracks {Map<String,double[][][][]> samples;}
    static class Levels extends HashMap<String,Float>{}
    public static final Map<String,Clip> clips=load("animations/combat.json",Bank.class).clips;
    public static final Map<String,double[][][][]> tracks=load("animations/blades.json",Tracks.class).samples;
    static final Levels levels=load("levels.json",Levels.class);
    public static Skeleton rig(String model){
        try(Reader r=read("models/"+model+".json");Reader m=read("animations/motion.json")){return new Skeleton(r,m);}
        catch(IOException ex){throw new IllegalStateException(ex);}
    }
    static final Skeleton base=rig("rig");
    public static Vec3d point(double[] v){return new Vec3d(v[0],v[1],v[2]);}
    public static int bind(int age){return age>=35&&age<=68&&(age-35)%11==0?1+(age-35)/11:0;}
}
