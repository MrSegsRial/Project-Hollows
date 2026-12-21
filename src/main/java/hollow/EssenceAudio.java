package hollow;

import java.util.*;
import java.io.InputStreamReader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.util.*;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Server cues only. Per-source cooldowns and per-listener admission budgets. */
@Mod.EventBusSubscriber(modid="projecthollow")
public final class EssenceAudio {
    private static final class Cue {
        float volume;
        int cooldown,distance;
        transient SoundEvent sound;
    }
    private static final Map<String,Cue> catalog=new TreeMap<>();
    private static final Map<Entity,Map<String,Long>> next=new WeakHashMap<>();
    private static final Map<EntityPlayerMP,Deque<Long>> budget=new WeakHashMap<>();
    static void init(Configuration cfg){
        try(InputStreamReader in=new InputStreamReader(EssenceAudio.class.getResourceAsStream("/ascension/audio.json"),"UTF-8")){
            catalog.putAll(new com.google.gson.Gson().fromJson(in,new com.google.gson.reflect.TypeToken<TreeMap<String,Cue>>(){}.getType()));
        }catch(java.io.IOException e){throw new IllegalStateException(e);}
        catalog.forEach((id,c)->{
            ResourceLocation key=new ResourceLocation("projecthollow","essence."+id);
            c.sound=new SoundEvent(key).setRegistryName(key);
            String group="essenceaudio."+id;
            c.volume=cfg.getFloat("volume",group,c.volume,0,1,"Gain");
            c.cooldown=cfg.getInt("cooldown",group,c.cooldown,1,72000,"Ticks per emitter");
            c.distance=cfg.getInt("distance",group,Math.min(c.distance,16),1,16,"Fade radius in blocks");
        });
    }
    @SubscribeEvent public static void register(RegistryEvent.Register<SoundEvent> e){
        for(Cue c:catalog.values())e.getRegistry().register(c.sound);
    }
    public static Set<String> ids(){return Collections.unmodifiableSet(catalog.keySet());}
    public static boolean play(Entity source,String id){
        return playAt(source,id,source.posX,source.posY,source.posZ);
    }
    public static boolean playAt(Entity source,String id,double x,double y,double z){
        Cue c=catalog.get(id);
        if(source.world.isRemote||c==null||!(c.volume>0)||!source.getServer().isCallingFromMinecraftThread())return false;
        long now=source.world.getTotalWorldTime();
        Map<String,Long> times=next.computeIfAbsent(source,k->new HashMap<>());
        if(times.getOrDefault(id,0L)>now)return false;
        times.put(id,now+c.cooldown);
        boolean ambient=id.startsWith("tribal_")||id.startsWith("crypt_");
        boolean sent=false;
        for(net.minecraft.entity.player.EntityPlayer player:source.world.playerEntities){
            if(!(player instanceof EntityPlayerMP))continue;
            EntityPlayerMP p=(EntityPlayerMP)player;
            if(p.connection==null)continue;
            double d=p.getDistance(x,y,z);
            if(!(d<c.distance))continue;
            Deque<Long> q=budget.computeIfAbsent(p,k->new ArrayDeque<>());
            while(!q.isEmpty()&&q.peekFirst()<=now)q.removeFirst();
            if(q.size()>=12)continue;
            if(ambient){
                Map<String,Long> listener=next.computeIfAbsent(p,k->new HashMap<>());
                if(listener.getOrDefault("ambient",0L)>now)continue;
                listener.put("ambient",now+160);
            }
            q.addLast(now+20);
            float gain=(float)(c.volume*(1-d/c.distance)/(1-d/16));
            p.connection.sendPacket(new SPacketSoundEffect(c.sound,ambient?SoundCategory.AMBIENT:SoundCategory.HOSTILE,
                x,y,z,gain,.94f+source.world.rand.nextFloat()*.12f));
            sent=true;
        }
        return sent;
    }
}
