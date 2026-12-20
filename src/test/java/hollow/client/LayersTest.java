package hollow.client;
import org.junit.Test;
import static org.junit.Assert.*;
public class LayersTest {
 @Test public void boundaries(){
  for(int width:new int[]{320,427,640,1280})assertEquals(width/2-91,Layers.left(width));
  for(boolean armor:new boolean[]{false,true}){
   for(long tier:new long[]{0,1,2,50,50000,1000000000L}){
    long n=tier*20;
    assertEquals(tier,Layers.layer(n));
    assertEquals(tier+1,Layers.layer(n+1));
    for(int half=0;half<20;half++){
     assertEquals(Layers.tint(tier,armor),Layers.color(n,half,armor));
     assertEquals(Layers.tint(tier+(half==0?1:0),armor),Layers.color(n+1,half,armor));
     if(n>0)assertEquals(Layers.tint(tier-(half==19?1:0),armor),Layers.color(n-1,half,armor));
    }
   }
  }
 }
 @Test public void vanillaAtlas(){
  java.util.List<String> draws=new java.util.ArrayList<>();
  Layers.Sprite sprite=(x,y,u,v,w,c)->draws.add(x+":"+u+":"+v+":"+w);
  Layers.row(sprite,0,0,1,false,0);
  assertEquals(11,draws.size());
  assertEquals("0:61:0:9",draws.get(1));
  draws.clear();
  Layers.row(sprite,0,0,21,true,0);
  assertEquals(21,draws.size());
  assertEquals("0:34:9:9",draws.get(1));
  assertEquals("0:25:9:5",draws.get(2));
  draws.clear();
  Layers.row(sprite,0,0,21,false,4);
  assertEquals("0:52:45:9",draws.get(1));
  assertEquals("0:79:45:9",draws.get(2));
  draws.clear();
  Layers.row(sprite,0,0,20,false,1);
  assertEquals("0:88:0:9",draws.get(1));
  draws.clear();
  Layers.row(sprite,0,0,20,false,2);
  assertEquals("0:124:0:9",draws.get(1));
 }
}
