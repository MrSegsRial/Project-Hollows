package hollow;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.config.Configuration;

final class Loot {
    static final String[] tiers={"F","F+","E","E+","D","D+","C","C+"};
    static final List<List<String>> pools=new ArrayList<>();
    static final int[] chances=new int[Layout.Role.values().length];
    static int upgrade;
    static void init(Configuration cfg){
        for(Layout.Role role:Layout.Role.values()){
            int pct=role==Layout.Role.BOSS?100:role==Layout.Role.ELITE?55:role==Layout.Role.CACHE?75:role==Layout.Role.FIGHT?15:0;
            if(pct>0)chances[role.ordinal()]=cfg.getInt(role.name(),"artifactloot",pct,0,100,"Drop chance per cleared room (%)");
        }
        upgrade=cfg.getInt("upgrade","artifactloot",20,0,100,"Boss or elite chance for one higher tier (%)");
        for(String tier:tiers){
            List<String> defaults=new ArrayList<>();
            for(Artifacts.Ring ring:Artifacts.all())if(tier.equals(ring.def.rank))defaults.add(ring.def.id);
            List<String> pool=new ArrayList<>(Arrays.asList(cfg.getStringList(tier,"artifactloot",defaults.toArray(new String[0]),"Allowed designs at this rank")));
            pool.retainAll(defaults);
            pools.add(pool);
        }
        if(cfg.hasChanged())cfg.save();
    }
    static int tier(int rank,Layout.Role role,Random rng){
        if(role==Layout.Role.BOSS||role==Layout.Role.ELITE){
            if(rng.nextInt(100)<upgrade)return rank+1;
            if(role==Layout.Role.BOSS)return rank;
        }
        return Math.max(0,rank-rng.nextInt(role==Layout.Role.FIGHT?3:2));
    }
    static void reward(Dungeon.Run r,Layout.Node n,WorldServer w,BlockPos p){
        if(n.rewarded)return;
        n.rewarded=true;
        Random rng=new Random(r.layout.seed^Long.rotateLeft(p.toLong(),17));
        if(n.role==Layout.Role.CACHE)w.spawnEntity(new EntityItem(w,p.getX()+.5,p.getY()+.5,p.getZ()+.5,
            new ItemStack(net.minecraft.init.Items.GOLD_INGOT,r.rank+1)));
        if(rng.nextInt(100)>=chances[n.role.ordinal()])return;
        List<String> ids=pools.get(tier(r.rank,n.role,rng));
        if(ids.isEmpty())return;
        ItemStack item=Artifacts.create(ids.get(rng.nextInt(ids.size())),rng,false);
        w.spawnEntity(new EntityItem(w,p.getX()+.5,p.getY()+.5,p.getZ()+.5,item));
    }
}
