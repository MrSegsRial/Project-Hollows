package hollow;
import java.util.*;
import java.io.*;
import net.minecraft.world.World;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public final class Roster {
    public static class Window {
        public int[] ticks;
        public String socket,base;
        public double radius_blocks;
    }
    public static class Clip {
        public int ticks;
        public boolean loop;
        public int[] physical;
        public Map<String,Integer> events;
        public Map<String,double[][]> tracks;
        public Window[] windows={},contacts={};
        public int event(String key){return events.getOrDefault(key,-1);}
    }
    public String id,rank;
    public int health,armor,xp,damage;
    public float speed,height;
    float resistance;
    static final float[][] KNOCK={{.15f,.2f,.25f,.3f,.4f,.5f},{.7f,.75f,.8f,.9f,.95f,1}};
    static float ordinary(String rank,boolean boss){return KNOCK[boss?1:0][Dungeon.rank(rank)];}
    public boolean boss,ash;
    public Map<String,Clip> clips;
    public List<String> phase1,phase2;
    public Class<? extends Raider> type;
    public static final Roster[] all=new com.google.gson.Gson().fromJson(new InputStreamReader(
        Roster.class.getResourceAsStream("/assets/projecthollow/roster.json")),Roster[].class);
    public static Roster find(String id){for(Roster r:all)if(r.id.equals(id))return r;throw new IllegalArgumentException(id);}
    public Raider create(World w){
        try{return type.getConstructor(World.class).newInstance(w);}
        catch(Exception e){throw new IllegalStateException(id,e);}
    }
    static void register(Object mod,Configuration c){
        int i=20;
        for(Roster r:all){
            String k="monsters."+r.id;
            r.resistance=c.getFloat("knockbackResistance",k,ordinary(r.rank,r.boss),0,1,"Ordinary knockback only");
            r.health=c.getInt("health",k,r.health,1,1024,"HP");
            r.damage=c.getInt("damage",k,r.damage,1,500,"Raw damage");
            r.armor=c.getInt("armor",k,r.armor,0,30,"Armor");
            r.speed=c.getFloat("speed",k,r.speed,.01f,1,"Movement");
            if(r.id.equals("goblin_king")){
                r.phase1=Arrays.asList("attack","edict","bulwark","quake");
                r.phase2=Arrays.asList("quake","onslaught","reversal","execution");
            }
            EntityRegistry.registerModEntity(new ResourceLocation("projecthollow",r.id),r.type,"projecthollow."+r.id,i++,mod,96,1,true);
        }
    }
    public static final class GoblinArcher extends Raider {public GoblinArcher(World w){super(w,"goblin_archer");}}
    static {find("goblin_archer").type=GoblinArcher.class;}
    public static final class GoblinAssassin extends Raider {public GoblinAssassin(World w){super(w,"goblin_assassin");}}
    static {find("goblin_assassin").type=GoblinAssassin.class;}
    public static final class GoblinChampion extends Raider {public GoblinChampion(World w){super(w,"goblin_champion");}}
    static {find("goblin_champion").type=GoblinChampion.class;}
    public static final class GoblinChieftain extends Raider {public GoblinChieftain(World w){super(w,"goblin_chieftain");}}
    static {find("goblin_chieftain").type=GoblinChieftain.class;}
    public static final class GoblinKing extends Raider {public GoblinKing(World w){super(w,"goblin_king");}}
    static {find("goblin_king").type=GoblinKing.class;}
    public static final class GoblinScout extends Raider {public GoblinScout(World w){super(w,"goblin_scout");}}
    static {find("goblin_scout").type=GoblinScout.class;}
    public static final class GoblinShaman extends Raider {public GoblinShaman(World w){super(w,"goblin_shaman");}}
    static {find("goblin_shaman").type=GoblinShaman.class;}
    public static final class GoblinFighter extends Raider {public GoblinFighter(World w){super(w,"goblin_fighter");}}
    static {find("goblin_fighter").type=GoblinFighter.class;}
    public static final class GoblinVeteran extends Raider {public GoblinVeteran(World w){super(w,"goblin_veteran");}}
    static {find("goblin_veteran").type=GoblinVeteran.class;}
    public static final class GoblinWarrior extends Raider {public GoblinWarrior(World w){super(w,"goblin_warrior");}}
    static {find("goblin_warrior").type=GoblinWarrior.class;}
    public static final class BoneMage extends Raider {public BoneMage(World w){super(w,"bone_mage");}}
    static {find("bone_mage").type=BoneMage.class;}
    public static final class GraveStalker extends Raider {public GraveStalker(World w){super(w,"grave_stalker");}}
    static {find("grave_stalker").type=GraveStalker.class;}
    public static final class RestlessSoldier extends Raider {public RestlessSoldier(World w){super(w,"restless_soldier");}}
    static {find("restless_soldier").type=RestlessSoldier.class;}
    public static final class Rotwalker extends Raider {public Rotwalker(World w){super(w,"rotwalker");}}
    static {find("rotwalker").type=Rotwalker.class;}
    public static final class SkeletonArcher extends Raider {public SkeletonArcher(World w){super(w,"skeleton_archer");}}
    static {find("skeleton_archer").type=SkeletonArcher.class;}
    public static final class UndeadKnight extends Raider {public UndeadKnight(World w){super(w,"undead_knight");}}
    static {find("undead_knight").type=UndeadKnight.class;}
    public static final class DeadCommander extends Raider {public DeadCommander(World w){super(w,"dead_commander");}}
    static {find("dead_commander").type=DeadCommander.class;}
    public static final class ForgottenExecutioner extends Raider {public ForgottenExecutioner(World w){super(w,"forgotten_executioner");}}
    static {find("forgotten_executioner").type=ForgottenExecutioner.class;}
    public static final class Gravekeeper extends Raider {public Gravekeeper(World w){super(w,"gravekeeper");}}
    static {find("gravekeeper").type=Gravekeeper.class;}
    public static final class MageMarrow extends Raider {public MageMarrow(World w){super(w,"mage_marrow");}}
    static {find("mage_marrow").type=MageMarrow.class;}
    public static final class RottenWarden extends Raider {public RottenWarden(World w){super(w,"rotten_warden");}}
    static {find("rotten_warden").type=RottenWarden.class;}
    public static final class UnyieldingKing extends Raider {public UnyieldingKing(World w){super(w,"unyielding_king");}}
    static {find("unyielding_king").type=UnyieldingKing.class;}
}
