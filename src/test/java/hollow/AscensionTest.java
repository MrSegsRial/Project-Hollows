package hollow;
import org.junit.Test;
import static org.junit.Assert.*;
public class AscensionTest {
    @Test public void roster(){
        int count=0;
        assertEquals(30,Ethereal.IDS.length);
        for(int i=0;i<30;i++){
            String id=Ethereal.IDS[i];
            assertEquals(new String[]{"petra","irradiant","inverto","cacophony","miasma","nilak"}[i/5]+"_"+
                new String[]{"humanoid","quadruped","hunter","heavy","avian"}[i%5],id);
            Species s=Species.roster.get(id);
            String base="/assets/projecthollow/ethereal_assets/"+id.replace('_','/')+"/textures/";
            for(String name:new String[]{"skin","light","core_emissive"})assertNotNull(getClass().getResource(base+name+".png"));
            count+=s.clips.size();
            if(i>=15)for(String clip:(i<20?Signature.sonic:i<25?Signature.organic:Signature.ice)[i%5]){
                Species.Clip c=s.clips.get(clip);
                for(int hit:c.impact_ticks)assertEquals(id+" "+clip,1,c.warning(hit-1));
            }
        }
        assertEquals(540,count);
    }
}
