package hollow;

import com.google.gson.Gson;
import java.io.*;
import java.util.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;

final class Species {
    static class Index extends HashMap<String,Species> {}
    static final Index roster=new Gson().fromJson(new InputStreamReader(Species.class.getResourceAsStream("/ethereal.json")),Index.class);
    float[] body,center,size;
    Map<String,Clip> clips;
    Map<String,Float> levels;
    static final class Clip {
        int duration_ticks;
        boolean loop;
        int[] impact_ticks;
        int[] hide_ticks;
        static class Markers {int[] warning,blue_cue;}
        Markers markers;
        static class Guard {int contact,redirect,recovery;}
        Guard parry;
        int warning(int age){
            int left=Ethereal.countdown(age,impact_ticks);
            if(left==0||markers==null)return left;
            int[] cues=markers.warning!=null?markers.warning:markers.blue_cue;
            if(cues!=null)for(int i=0;i<impact_ticks.length&&i<cues.length;i++)
                if(impact_ticks[i]==age+left&&age<cues[i])return 0;
            return left;
        }
        Map<String,int[]> audio;
    }
    void sound(Ethereal mob,String cue){
        if(!levels.containsKey(cue)||mob.world.isRemote||mob.isSilent())return;
        SoundEvent event=SoundEvent.REGISTRY.getObject(new ResourceLocation("projecthollow",mob.id()+"."+cue));
        if(event!=null)mob.world.playSound(null,mob.posX,mob.posY+mob.height*.55,mob.posZ,event,SoundCategory.HOSTILE,
            Math.min(.85f,levels.get(cue)*.85f),1);
    }
    void sounds(Ethereal mob,int age,float from,float to){
        Clip c=clips.get(mob.action);
        boolean gait=Gait.reference(mob.type(),mob.action)>0;
        if(!gait&&age==0&&!c.loop)return; // play() emits entry cues even between updates
        int t=c.loop?age%c.duration_ticks:age;
        for(Map.Entry<String,int[]> e:c.audio.entrySet()){
            String key=e.getKey();
            if(key.equals("charge")&&age>0 || key.equals("idle")&&mob.ticksExisted<mob.nextIdle)continue;
            for(int at:e.getValue())if(gait?Gait.crossed(age==0?-1:from,to,at,c.duration_ticks):at==t){
                sound(mob,key);
                if(key.equals("idle"))mob.nextIdle=mob.ticksExisted+130+mob.getRNG().nextInt(110);
            }
        }
    }
}
