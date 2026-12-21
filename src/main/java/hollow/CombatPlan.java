package hollow;
import java.util.*;
import net.minecraft.nbt.NBTTagCompound;

/** All timings are local entity ticks. Definitions are supplied by the asset adapter. */
public final class CombatPlan {
    static int countdown(int age,int[] hits){for(int hit:hits)if(hit>age&&hit-age<=8)return hit-age;return 0;}
    public static final class Phase {
        public final double threshold,damageTaken,attack,speed,tempo;
        public final boolean redCore;
        public Phase(double hp,double defense,double power,double movement,double pace,boolean red){
            threshold=hp;damageTaken=defense;attack=power;speed=movement;tempo=pace;redCore=red;
        }
    }
    public static final class Strike {
        public final String id;
        public final int duration;
        public final int[] hits;
        public final Parry.Cue cue;
        public final double damage,reach,arc,resistance;
        public final boolean fatal;
        public final String socket;
        public Strike(String id,int duration,int[] hits,Parry.Cue cue,double damage,double reach,double arc,
                      double resistance,boolean fatal,String socket){
            if(duration<1||fatal&&cue!=Parry.Cue.RED)throw new IllegalArgumentException(id);
            int prev=0;
            for(int hit:hits){
                if(hit<=prev||hit>duration)throw new IllegalArgumentException(id);
                prev=hit;
            }
            this.id=id;this.duration=duration;this.hits=hits.clone();this.cue=cue;
            this.damage=damage;this.reach=reach;this.arc=arc;this.fatal=fatal;
            this.resistance=resistance;this.socket=socket;
        }
        public int warning(int age){return CombatPlan.countdown(age,hits);}
        public boolean connects(int age){return Arrays.binarySearch(hits,age)>=0;}
    }
    public final List<Phase> phases=new ArrayList<>();
    public final Map<String,Strike> attacks=new LinkedHashMap<>();
    public int phase,age,recovery;
    public String action="",chain="";
    public boolean guarding;
    public CombatPlan(){phases.add(new Phase(1,1,1,1,1,false));}
    public Phase current(){return phases.get(phase);}
    public boolean transition(double hp){
        int old=phase;
        while(phase+1<phases.size()&&hp<=phases.get(phase+1).threshold)phase++;
        return old!=phase;
    }
    public void begin(String id){
        if(!attacks.containsKey(id))throw new IllegalArgumentException(id);
        action=id;age=0;guarding=false;chain="";
    }
    public void stop(int delay){action="";age=0;recovery=delay;guarding=false;}
    public void save(NBTTagCompound n){
        n.setInteger("Phase",phase);n.setString("Strike",action);n.setInteger("LocalAge",age);
        n.setInteger("Recovery",recovery);n.setBoolean("Guard",guarding);n.setString("Chain",chain);
    }
    public void load(NBTTagCompound n){
        phase=Math.min(phases.size()-1,Math.max(0,n.getInteger("Phase")));
        String id=n.getString("Strike");
        action=attacks.containsKey(id)?id:"";
        age=action.isEmpty()?0:Math.max(0,Math.min(attacks.get(id).duration,n.getInteger("LocalAge")));
        recovery=n.getInteger("Recovery");guarding=n.getBoolean("Guard");chain=n.getString("Chain");
    }
}
