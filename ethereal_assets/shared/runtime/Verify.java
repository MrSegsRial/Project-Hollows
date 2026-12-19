package projecthollow.client.ethereal;
import java.io.FileReader;
import java.util.*;

public class Verify {
    public static void main(String[] args) throws Exception {
        for(String n:args) {
            try(FileReader r=new FileReader(n+"/models/rig.json"); FileReader m=new FileReader(n+"/animations/motion.json")) {
                EtherealMesh model=new EtherealMesh(r,m);
                Set<String> ids=new HashSet<>();
                ids.add("");
                for(EtherealMesh.Bone b:model.bones) {
                    if(!ids.contains(b.parent)||!ids.add(b.name)) throw new AssertionError();
                }
                for(String key:model.clips.keySet()) {
                    EtherealMesh.Clip c=model.clips.get(key);
                    if(c.contacts.length>0) {
                        if(c.speed_bps.length!=2) throw new AssertionError(key);
                        for(EtherealMesh.Contact event:c.contacts)
                            if(event.tick<0 || event.tick>=c.ticks || !ids.contains("leg"+event.foot+"Foot"))
                                throw new AssertionError(key);
                    }
                    for(EtherealMesh.Key k:c.keys)
                        if(!ids.containsAll(k.pose.keySet())) throw new AssertionError(n+key);
                    for(float t=0;t<=c.ticks+1;t+=.25f)
                        for(float[] v:model.sample(key,t,0,0))
                            for(float f:v) if(!Float.isFinite(f)) throw new AssertionError();
                }
                System.out.println(n+" "+model.clips.size()+" clips");
            }
        }
    }
}
