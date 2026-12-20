package hollow;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class LayoutTest {
 @Test public void sweep(){
    for(int rank=0;rank<6;rank++)for(boolean ash:new boolean[]{false,true}){
        Set<String> paths=new HashSet<>();boolean treasure=false,noTreasure=false;
        for(int seed=0;seed<32;seed++){
            Layout l=Layout.generate(seed,rank,ash);
            String json=HollowManager.gson.toJson(l);
            assertEquals(json,HollowManager.gson.toJson(Layout.generate(seed,rank,ash)));
            l=HollowManager.gson.fromJson(json,Layout.class);
            Map<Integer,Integer> heights=new HashMap<>();
            for(Layout.Tile t:l.tiles())if(!t.wall)heights.put(Layout.key(t.x,t.z),2*t.y+(t.slab?1:0));
            Queue<Integer> q=new ArrayDeque<>();Set<Integer> seen=new HashSet<>();
            q.add(Layout.key(0,0));
            while(!q.isEmpty()){
                int k=q.remove();if(!seen.add(k))continue;
                for(int delta:new int[]{1,-1,512,-512})if(heights.containsKey(k+delta)&&Math.abs(heights.get(k+delta)-heights.get(k))<=1)q.add(k+delta);
            }
            assertEquals(heights.size(),seen.size());
            boolean chest=false;StringBuilder path=new StringBuilder();
            for(Layout.Node n:l.nodes){
                path.append(n.rotation);chest|=n.role==Layout.Role.CACHE;
                assertTrue(seen.contains(Layout.key(n.x,n.z)));
                for(Layout.Node m:l.nodes)if(n!=m)assertTrue(Math.abs(n.x-m.x)>=26||Math.abs(n.z-m.z)>=26);
                if(n.parent>=0)assertTrue((l.nodes.get(n.parent).sockets&(1<<n.rotation))!=0);
            }
            assertEquals(Layout.Role.BOSS,l.nodes.get(l.end).role);
            assertTrue(l.nodes.size()>l.end+1);
            paths.add(path.toString());treasure|=chest;noTreasure|=!chest;
        }
        assertTrue(paths.size()>5&&treasure&&noTreasure);
    }
 }
}
