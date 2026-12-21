package hollow;

import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class MonsterXP {
    private static final Map<String,Integer> rewards=new HashMap<>();
    private static final Map<EntityLivingBase,Ledger> fights=new WeakHashMap<>();
    static int window=600;
    static double minimum=1;

    static final List<String> ranks=Collections.unmodifiableList(Arrays.asList("F F+ E E+ D D+ C C+ B B+ A A+ S S+ SS SS+ SSS SSS+".split(" ")));
    private static final int[][] xp=new int[3][18];
    public static int reward(String rank,boolean boss){return xp[boss?1:0][ranks.indexOf(rank)];}
    public static boolean completeGate(EntityPlayerMP player,String rank){
        return PlayerSystem.grantXP(player,xp[2][ranks.indexOf(rank)]);
    }
    static void configure(Configuration cfg){
        int[] normal={25,38,55,80,125,190,280,400,575,800,1100,1450,1900,2500,3200,4000,5100,6500};
        for(int i=0;i<18;i++){
            String rank=ranks.get(i).replace("+","p");
            xp[0][i]=cfg.getInt(rank,"essence.normal",normal[i],0,10000000,"Combat XP");
            xp[1][i]=cfg.getInt(rank,"essence.boss",normal[i]*8,0,10000000,"Boss XP");
            xp[2][i]=cfg.getInt(rank,"essence.gate",normal[i]*4,0,10000000,"Completion XP");
        }
        window=cfg.getInt("participationTicks","system",600,1,72000,"Max ticks since last damage");
        minimum=cfg.getFloat("minimumDamage","system",1,.01f,100000,"Minimum total HP damage");
        rewards.put("projecthollow:annaza",cfg.getInt("annaza","essence",52000,0,10000000,"Annaza XP"));
        for(Roster r:Roster.all)rewards.put("projecthollow:"+r.id,reward(r.rank,r.boss));
        entry(cfg,"minecraft:zombie",25);
        entry(cfg,"minecraft:skeleton",30);
        entry(cfg,"minecraft:creeper",35);
        entry(cfg,"minecraft:spider",20);
        entry(cfg,"minecraft:enderman",65);
        entry(cfg,"minecraft:wither",1200);
        entry(cfg,"minecraft:ender_dragon",1800);
        entry(cfg,"other_hostile",25);
        entry(cfg,"other_exceptional",500);
        for(String key:new ArrayList<>(cfg.getCategory("monsterxp").keySet()))if(!rewards.containsKey(key))entry(cfg,key,0);
    }

    private static void entry(Configuration cfg,String key,int value){
        rewards.put(key,cfg.getInt(key,"monsterxp",value,0,10000000,"System XP per kill"));
    }

    static final class Hit {
        long last;
        double damage;
    }
    static final class Ledger {
        final Map<UUID,Hit> hits=new TreeMap<>();
        void add(UUID id,long tick,double damage){
            if(!Double.isFinite(damage)||damage<=0)return;
            Hit h=hits.computeIfAbsent(id,k->new Hit());
            if(tick-h.last>window)h.damage=0;
            h.last=tick;
            h.damage+=damage;
        }
        void expire(long tick){
            hits.values().removeIf(h->tick-h.last>window || tick<h.last);
        }
        List<UUID> eligible(long tick){
            expire(tick);
            List<UUID> ids=new ArrayList<>();
            hits.forEach((id,h)->{if(h.damage>=minimum)ids.add(id);});
            return ids;
        }
    }

    static int share(int reward,int count,int index){
        return reward/count+(index<reward%count?1:0);
    }

    private static boolean eligible(EntityPlayerMP p,EntityLivingBase mob){
        return p!=null && !(p instanceof FakePlayer) && p.world==mob.world && !p.hasDisconnected()
            && !p.isSpectator() && PlayerSystem.load(p).awake;
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void hit(LivingDamageEvent event){
        EntityLivingBase mob=event.getEntityLiving();
        if(mob.world.isRemote || !(mob instanceof IMob) || mob.getHealth()<=0)return;
        Entity owner=event.getSource().getTrueSource();
        if(!(owner instanceof EntityPlayerMP) || !eligible((EntityPlayerMP)owner,mob))return;
        float amount=Math.min(event.getAmount(),mob.getHealth());
        if(amount>0)fights.computeIfAbsent(mob,m->new Ledger()).add(owner.getUniqueID(),mob.world.getTotalWorldTime(),amount);
    }

    // Forge calls this after the death veto, even with mob loot disabled.
    @SubscribeEvent(priority=EventPriority.HIGH,receiveCanceled=true)
    public static void died(LivingDropsEvent event){
        EntityLivingBase mob=event.getEntityLiving();
        if(mob.world.isRemote || mob.getHealth()>0)return;
        Ledger ledger=fights.remove(mob);
        if(ledger==null)return;
        ResourceLocation key=EntityList.getKey(mob);
        String id=String.valueOf(key);
        int total=rewards.getOrDefault(id,rewards.get(mob instanceof HighEthereal?"other_exceptional":"other_hostile"));
        List<EntityPlayerMP> players=new ArrayList<>();
        for(UUID uuid:ledger.eligible(mob.world.getTotalWorldTime())){
            EntityPlayerMP p=mob.getServer().getPlayerList().getPlayerByUUID(uuid);
            if(eligible(p,mob))players.add(p);
        }
        if(mob instanceof Raider&&!players.isEmpty()){
            Raider actor=(Raider)mob;
            if(actor.instance!=0){
                HollowManager m=Portal.manager((net.minecraft.world.WorldServer)mob.world);
                Dungeon.Run r=m.runs.get(actor.instance);
                if(r!=null&&r.active.contains(actor.getUniqueID())){
                    for(EntityPlayerMP p:players)r.contributors.add(p.getUniqueID());
                    m.markDirty();
                }
            }
        }
        for(int i=0;i<players.size();i++)PlayerSystem.grantXP(players.get(i),share(total,players.size(),i));
    }

    @SubscribeEvent public static void cleanup(TickEvent.ServerTickEvent e){
        if(e.phase!=TickEvent.Phase.END || fights.isEmpty())return;
        fights.entrySet().removeIf(entry->{
            EntityLivingBase mob=entry.getKey();
            if(mob==null || mob.isDead)return true;
            if(mob.ticksExisted%100==0)entry.getValue().expire(mob.world.getTotalWorldTime());
            return entry.getValue().hits.isEmpty();
        });
    }
}
