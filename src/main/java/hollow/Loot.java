package hollow;
import java.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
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
    static ItemStack stone(Raider mob){
        String name=mob.spec.id.replace('_',' ');
        StringBuilder title=new StringBuilder();
        for(String part:name.split(" ")){
            if(title.length()>0)title.append(' ');
            title.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return Stones.roll(mob.spec.rank,mob.spec.boss,title.toString(),mob.world.rand);
    }
    static void complete(Dungeon.Run r,WorldServer w){
        if(r.stage!=4||r.paid)return;
        r.paid=true;
        for(UUID id:r.contributors){
            net.minecraft.entity.player.EntityPlayerMP p=w.getMinecraftServer().getPlayerList().getPlayerByUUID(id);
            if(p!=null&&p.world==w&&p.isEntityAlive()&&!p.isSpectator()&&Portal.current(p)==r.id)
                MonsterXP.completeGate(p,Dungeon.RANK[r.rank]);
        }
    }
    // The chest only materializes after unlock. Vanilla saves the remaining inventory.
    static void reward(Dungeon.Run r,Layout.Node n,WorldServer w,BlockPos center){
        if(n.rewarded||!n.cleared)return;
        BlockPos p=null;
        // Older cells or operator changes can obstruct the normal pedestal.
        for(int side=0;side<4;side++){
            BlockPos candidate=center.add((side&1)==0?3:-3,0,(side&2)==0?2:-2);
            w.getChunk(candidate);
            if(w.isAirBlock(candidate)&&w.isAirBlock(candidate.up())&&
                w.setBlockState(candidate,net.minecraft.init.Blocks.CHEST.getDefaultState(),3)){
                p=candidate;
                break;
            }
        }
        if(p==null)return;
        net.minecraft.tileentity.TileEntityChest chest=(net.minecraft.tileentity.TileEntityChest)w.getTileEntity(p);
        chest.setCustomName(n.role==Layout.Role.BOSS?"Gate spoils":n.role==Layout.Role.CACHE?"Hidden treasure":"Encounter spoils");
        n.rewarded=true;
        Random rng=new Random(r.layout.seed^Long.rotateLeft(p.toLong(),17));
        chest.setInventorySlotContents(0,n.role==Layout.Role.BOSS?
            new ItemStack(net.minecraft.init.Items.DIAMOND,HollowConfig.lootBase+r.rank):
            new ItemStack(n.role==Layout.Role.CACHE?net.minecraft.init.Items.GOLD_INGOT:net.minecraft.init.Items.IRON_NUGGET,r.rank+1));
        int slot=2;
        for(String text:n.stones)try{
            chest.setInventorySlotContents(slot++,new ItemStack(net.minecraft.nbt.JsonToNBT.getTagFromJson(text)));
        }catch(net.minecraft.nbt.NBTException bad){throw new IllegalStateException(bad);}
        n.stones.clear();
        if(rng.nextInt(100)<chances[n.role.ordinal()]){
            List<String> ids=pools.get(tier(r.rank,n.role,rng));
            if(!ids.isEmpty())chest.setInventorySlotContents(1,Artifacts.create(ids.get(rng.nextInt(ids.size())),rng,false));
        }
        chest.markDirty();
    }
}
