package hollow;
import net.minecraft.world.WorldServer;
public class LoadProbe{
 public static void run(WorldServer w){
    HollowManager m=HollowManager.get(w);m.random.setSeed(2026);
    for(int i=0;i<8;i++){
      Hollow h=new Hollow(EtherVariant.PETRA,i*16,4,0,100000,m.random);
      h.radius=i==0?1000:80;m.all.put(h.id,h);
    }
    m.changed();
    for(int j=0;j<3;j++){
      long g=0,l=0,c=0;int chunks=w.getChunkProvider().getLoadedChunkCount();
      for(int i=0;i<400;i++){
        long a=System.nanoTime();
        if(i%20==0||i%HollowConfig.corruptionInterval==0)m.corruption.process(w,i%20==0,i%HollowConfig.corruptionInterval==0);
        m.corruption.drain(w);
        long b=System.nanoTime();
        if(i%HollowConfig.localInterval==0)m.corruption.local(w);
        long d=System.nanoTime();
        if(i%20==0){m.crystals.reconcile();m.crystals.step();}
        long end=System.nanoTime();g+=b-a;l+=d-b;c+=end-d;
      }
      System.out.println("PROFILE "+j+" ns distributed "+g+" local "+l+" crystals "+c+" chunks "+chunks+"->"+w.getChunkProvider().getLoadedChunkCount()+" attempts "+m.sorted.stream().mapToLong(h->h.attempts).sum()+" changes "+m.sorted.stream().mapToLong(h->h.transformed).sum());
    }
 }
}
