package hollow;

import com.google.gson.*;
import java.io.*;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class GeoEtherealTest {
    private JsonObject read(String path)throws IOException{
        try(Reader in=new FileReader("src/main/resources/assets/projecthollow/"+path)){
            return new JsonParser().parse(in).getAsJsonObject();
        }
    }

    @Test public void prismContract()throws IOException{
        JsonObject geometry=read("geo/prism.geo.json").getAsJsonArray("minecraft:geometry")
                .get(0).getAsJsonObject();
        Set<String> bones=new HashSet<>();
        for(JsonElement element:geometry.getAsJsonArray("bones")){
            JsonObject bone=element.getAsJsonObject();
            if(bone.has("parent"))assertTrue(bones.contains(bone.get("parent").getAsString()));
            assertTrue(bones.add(bone.get("name").getAsString()));
            assertEquals(3,bone.getAsJsonArray("pivot").size());
        }
        assertTrue(bones.containsAll(Arrays.asList("socket_weapon","socket_core","socket_element")));
        JsonObject clips=read("animations/prism.animation.json").getAsJsonObject("animations");
        for(GeoEthereal.Pose pose:GeoEthereal.Pose.values()){
            assertTrue(pose.ordinal()<8);
            JsonObject clip=clips.getAsJsonObject("animation.prism."+pose.clip);
            assertEquals(pose.ticks==0,clip.get("loop").getAsBoolean());
            if(pose.ticks>0)assertEquals(pose.ticks-2,20*clip.get("animation_length").getAsDouble(),.001);
            for(Map.Entry<String,JsonElement> track:clip.getAsJsonObject("bones").entrySet())
                assertTrue(bones.contains(track.getKey()));
        }
    }
}
