package hollow;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class LayoutTest {
 @Test public void archivedRunRoundTrip(){
    Dungeon.Run r=new Dungeon.Run(7,net.minecraft.util.math.BlockPos.ORIGIN,5,false,new Random(42));
    UUID player=UUID.randomUUID(),enemy=UUID.randomUUID();
    r.returns.put(player,1929L);
    r.layout=Layout.generate(81444L,5,false);
    r.guards.put(enemy,3);r.active.add(enemy);
    r.layout.nodes.get(1).rewarded=true;
    r.layout.nodes.get(1).cleared=true;
    r.elapsed=86401;
    List<Layout.Tile> before=r.layout.tiles();
    r.archived=HollowManager.gson.toJson(r.layout);r.layout=null;
    HollowManager data=new HollowManager("test");data.runs.put(r.id,r);
    HollowManager loaded=new HollowManager("test");
    loaded.readFromNBT(data.writeToNBT(new net.minecraft.nbt.NBTTagCompound()));
    r=loaded.runs.get(7L);r.resume();
    assertTrue(r.layout.nodes.get(1).cleared&&r.layout.nodes.get(1).rewarded);
    assertEquals(86401L,r.elapsed);assertEquals(Long.valueOf(1929),r.returns.get(player));
    assertTrue(r.active.contains(enemy));assertEquals(Integer.valueOf(3),r.guards.get(enemy));
    List<Layout.Tile> after=r.layout.tiles();
    assertEquals(before.size(),after.size());
    for(int i=0;i<before.size();i++){
        Layout.Tile a=before.get(i),b=after.get(i);
        assertEquals(a.x,b.x);assertEquals(a.z,b.z);assertEquals(a.y,b.y);
    }
 }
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
