package hollow;

import com.google.gson.*;
import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class Integration91Test {
    Reader resource(String path){
        return new InputStreamReader(getClass().getResourceAsStream(path),java.nio.charset.StandardCharsets.UTF_8);
    }
    @Test public void importSavedDesigns(){
        Map<String,Artifacts.Definition> defs=new HashMap<>();
        for(Artifacts.Definition d:Artifacts.defaults())defs.put(d.id,d);
        assertEquals(142,defs.size());
        Random rng=new Random(91);
        for(Artifacts.Definition old:new Gson().fromJson(resource("/catalog009.json"),Artifacts.Definition[].class)){
            Artifacts.Definition now=defs.remove(old.id);
            assertEquals(old.name,now.name);
            assertEquals(old.rank,now.rank);
            for(int i=0;i<32;i++)assertTrue(old.id,now.validRoll(old.roll(rng,i==0)));
        }
        assertTrue(defs.isEmpty());
    }
    @Test public void everyPursuitRoute(){
        for(int rank=0;rank<6;rank++)for(int seed=0;seed<64;seed++){
            Layout l=Layout.generate(seed,rank,seed%2==0);
            int count=l.nodes.size();
            for(int from=0;from<count;from++)for(int to=0;to<count;to++){
                int a=from;
                for(int i=0;a!=to&&i<count;i++){
                    int b=l.nextRoom(a,to);
                    assertTrue(l.nodes.get(b).parent==a||l.nodes.get(a).parent==b);
                    a=b;
                }
                assertEquals(to,a);
            }
        }
    }
    @Test public void resistanceAndMarkers(){
        for(boolean boss:new boolean[]{false,true}){
            float[] defaults=boss?new float[]{70,75,80,90,95,100}:new float[]{15,20,25,30,40,50};
            for(int i=0;i<6;i++)assertEquals(defaults[i],100*Roster.ordinary(Dungeon.RANK[i],boss),.001);
        }
        for(Roster r:Roster.all)for(Roster.Clip c:r.clips.values()){
            if(c.physical.length>0)assertNotNull(r.id,Raider.contact(c));
        }
        Roster.Clip shot=Roster.find("skeleton_archer").clips.get("shoot");
        assertEquals(16,shot.event("draw"));
        assertEquals(21,shot.event("release"));
        for(int i=6;i<=19;i++){
            double y=0,vy=Raider.lift(i,0)*1.5/i,x=0,vx=1.5;
            while(x<i){
                y+=vy*Math.min(1,(i-x)/vx);
                x+=vx;vx*=.99;vy=vy*.99-.05;
            }
            assertEquals(0,y,.3);
        }
    }
    @Test public void oldAndNewRewards(){
        Gson gson=new Gson();
        Dungeon.Run r=gson.fromJson("{id:1,stage:2,layout:{nodes:[{cleared:true,rewarded:true}]}}",Dungeon.Run.class);
        Layout.Node n=r.layout.nodes.get(0);
        assertTrue(n.stones.isEmpty());
        Loot.reward(r,n,null,null);
        Loot.complete(r,null);assertFalse(r.paid);
        n.stones.add("{Count:1b}");
        r.stage=4;Loot.complete(r,null);assertTrue(r.paid);
        UUID id=UUID.randomUUID();r.contributors.add(id);
        r=gson.fromJson(gson.toJson(r),Dungeon.Run.class);
        assertTrue(r.contributors.contains(id));
        assertEquals(n.stones,r.layout.nodes.get(0).stones);
        Loot.complete(r,null);
        Loot.reward(r,r.layout.nodes.get(0),null,null);
    }
    @Test public void soundBank(){
        JsonObject bank=new JsonParser().parse(resource("/ascension/audio.json")).getAsJsonObject();
        JsonObject sounds=new JsonParser().parse(resource("/assets/projecthollow/sounds.json")).getAsJsonObject();
        Set<String> files=new HashSet<>();
        for(Map.Entry<String,JsonElement> entry:bank.entrySet()){
            for(JsonElement name:sounds.getAsJsonObject("essence."+entry.getKey()).getAsJsonArray("sounds")){
                String path="/assets/projecthollow/sounds/"+name.getAsString().split(":")[1]+".ogg";
                assertNotNull(path,getClass().getResource(path));
                assertTrue(files.add(path));
            }
        }
        assertEquals(122,files.size());
        for(Roster r:Roster.all)if(r.boss)for(String suffix:new String[]{"_cry","_stomp"})assertTrue(bank.has(r.id+suffix));
    }
}
