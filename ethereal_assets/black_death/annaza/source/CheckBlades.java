package projecthollow.client.ethereal;

import com.google.gson.*;
import java.io.*;
import java.util.*;

/** Check the exported samples against the unmodified Java pose interpolator.
 * Apply transforms from child to root, independently of the Python matrix baker. */
public final class CheckBlades {
    private static void rotate(double[] v,int i,int j,float angle){
        double a=Math.toRadians(angle),x=v[i],y=v[j];
        v[i]=x*Math.cos(a)-y*Math.sin(a);
        v[j]=x*Math.sin(a)+y*Math.cos(a);
    }
    public static void main(String[] args)throws Exception{
        String d=args[0]+"/";
        EtherealMesh model=new EtherealMesh(new FileReader(d+"models/rig.json"),new FileReader(d+"animations/motion.json"));
        JsonObject tracks=new JsonParser().parse(new FileReader(d+"animations/blades.json")).getAsJsonObject().getAsJsonObject("samples");
        Map<String,Integer> ids=new HashMap<>();
        for(int i=0;i<model.bones.length;i++)ids.put(model.bones[i].name,i);
        int count=0;
        double error=0;
        for(Map.Entry<String,JsonElement> e:tracks.entrySet()){
            JsonArray keys=e.getValue().getAsJsonArray();
            if(keys.size()!=model.clips.get(e.getKey()).ticks*2+1)throw new AssertionError();
            for(int frame=0;frame<keys.size();frame++){
                float[][] pose=model.sample(e.getKey(),frame*.5f,0,0);
                for(int side=0;side<2;side++){
                    String blade=side==0?"swordL":"swordR";
                    float[] grip=model.bones[ids.get(blade)].pivot;
                    for(int point=0;point<3;point++){
                        double h=.5*point;
                        double[] v={grip[0],grip[1]+.131*h*h,grip[2]-.219-h*(side==0?1.49:1.69)};
                        String id=blade;
                        while(!id.isEmpty()){
                            int b=ids.get(id);
                            float[] pivot=model.bones[b].pivot,p=pose[b];
                            for(int j=0;j<3;j++)v[j]-=pivot[j];
                            rotate(v,1,2,p[0]);rotate(v,2,0,p[1]);rotate(v,0,1,p[2]);
                            for(int j=0;j<3;j++)v[j]+=pivot[j]+p[j+3];
                            id=model.bones[b].parent;
                        }
                        JsonArray xyz=keys.get(frame).getAsJsonArray().get(side).getAsJsonArray().get(point).getAsJsonArray();
                        for(int j=0;j<3;j++)error=Math.max(error,Math.abs(v[j]-xyz.get(j).getAsDouble()));
                        count++;
                    }
                }
            }
        }
        if(!(error<.00001))throw new AssertionError(error);
        System.out.println(count+" points, max axis error "+error+" blocks");
    }
}
