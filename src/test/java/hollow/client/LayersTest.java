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
}
