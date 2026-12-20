package hollow;
import java.util.*;
import java.io.*;
import com.google.gson.*;
import static org.junit.Assert.*;
import org.junit.Test;
public class BossThemeTest {
 @Test public void allBosses(){
    JsonObject data=new JsonParser().parse(new InputStreamReader(getClass().getResourceAsStream("/assets/projecthollow/boss_bars.json"))).getAsJsonObject();
    Set<String> colors=new HashSet<>();
    List<String> ids=new ArrayList<>();ids.add("annaza");
    for(Roster r:Roster.all)if(r.boss)ids.add(r.id);
    for(String id:ids){
        JsonObject theme=data.getAsJsonObject(id);
        assertNotNull(id,theme);
        assertTrue(colors.add(theme.get("fill").getAsString()));
        Integer.decode(theme.get("frame").getAsString());
        assertTrue(theme.get("width").getAsInt()>=32);
    }
    assertEquals(12,colors.size());
 }
}
