package hollow;

import java.util.*;
import java.io.*;
import org.junit.Test;
import static org.junit.Assert.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.Vec3d;
import com.google.gson.*;

public class EtherealTest {
    private Reader read(String name){
        InputStream stream=getClass().getResourceAsStream(name);
        assertNotNull(name,stream);
        return new InputStreamReader(stream,java.nio.charset.StandardCharsets.UTF_8);
    }

    @Test public void motionAndNuclei()throws Exception{
        assertEquals(30,Species.roster.size());
        for(String id:Species.roster.keySet()){
            Species s=Species.roster.get(id);
            String root="/assets/projecthollow/ethereal_assets/"+id.replace('_','/')+"/";
            try(Reader a=read(root+"models/rig.json"); Reader b=read(root+"animations/motion.json")){
                Skeleton rig=new Skeleton(a,b);
                assertEquals(s.clips.keySet(),rig.clips.keySet());
                assertEquals(id.startsWith("irradiant"),s.clips.containsKey("radiance"));
                for(String clip:s.clips.keySet()){
                    Species.Clip c=s.clips.get(clip);
                    assertEquals(rig.clips.get(clip).ticks,c.duration_ticks);
                    for(int at:c.impact_ticks)assertTrue(at>0&&at<c.duration_ticks);
                    for(float t=0;t<c.duration_ticks;t+=.5f){
                        Vec3d v=rig.transform(new Vec3d(s.center[0],s.center[1],s.center[2]),rig.sample(clip,t,0,0));
                        assertTrue(id+" "+clip,Double.isFinite(v.lengthSquared()));
                    }
                }
            }
        }
    }

    @Test public void soundBank()throws Exception{
        try(Reader r=read("/assets/projecthollow/sounds.json")){
            JsonObject bank=new JsonParser().parse(r).getAsJsonObject();
            Set<String> files=new HashSet<>();
            for(String id:Species.roster.keySet())for(String key:Species.roster.get(id).levels.keySet()){
                for(JsonElement take:bank.getAsJsonObject(id+"."+key).getAsJsonArray("sounds")){
                    String path="/assets/projecthollow/sounds/"+take.getAsString().split(":")[1]+".ogg";
                    assertNotNull(path,getClass().getResource(path));
                    files.add(path);
                }
            }
            assertEquals(1534,files.size());
        }
    }

    @Test public void populationSave(){
        HollowManager m=new HollowManager("fixture");
        Hollow h=new Hollow(EtherVariant.PETRA,0,4,0,100000,m.random);
        Population.Group g=m.population.group(h);
        g.age=44;g.next=101;g.pending=0;g.live.add(UUID.randomUUID());
        NBTTagCompound n=new NBTTagCompound();
        m.population.write(n);
        m.population.read(n);
        Population.Group loaded=m.population.group(h);
        assertEquals(g.live,loaded.live);
        assertEquals(0,loaded.pending);
        assertEquals(101,loaded.next);
        assertEquals(44,loaded.age);
        for(EtherVariant v:EtherVariant.values()){
            Hollow other=new Hollow(v,0,4,0,100000,m.random);
            assertEquals(v==EtherVariant.PETRA||v==EtherVariant.NILAK||v==EtherVariant.MIASMA||v==EtherVariant.CACOPHONY||v==EtherVariant.INVERTO||v==EtherVariant.IRRADIANT,Population.offset(other)>=0);
        }
    }
}
