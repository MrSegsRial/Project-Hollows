package hollow;
import java.util.*;
import net.minecraft.world.*;
import net.minecraft.block.Block;
import net.minecraft.util.math.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import static net.minecraft.init.Blocks.*;
import static hollow.Layout.*;
import static hollow.Layout.Role.*;
import hollow.Dungeon.Run;

/** One bounded construction queue per Overworld. Only waiting players advance it. */
final class Depths {
    final Map<Long,Set<UUID>> queue=new LinkedHashMap<>();
    // Retire only derived runtime state. Forge unloads the terrain and entities.
    final Map<Long,Long> leases=new HashMap<>();
    void touch(Run r,HollowManager data){
        if(r.layout!=null)leases.put(r.id,data.world.getTotalWorldTime()+20L*HollowConfig.idleSeconds);
    }
    void retire(HollowManager data){
        long now=data.world.getTotalWorldTime();
        if(now%100!=0||leases.isEmpty())return;
        WorldServer dim=net.minecraftforge.common.DimensionManager.getWorld(HollowConfig.dungeonDimension);
        for(Iterator<Map.Entry<Long,Long>> it=leases.entrySet().iterator();it.hasNext();){
            Map.Entry<Long,Long> lease=it.next();
            if(lease.getValue()>now||queue.containsKey(lease.getKey()))continue;
            Run r=data.runs.get(lease.getKey());
            if(dim!=null){
                boolean occupied=false;
                for(net.minecraft.entity.player.EntityPlayer p:dim.playerEntities)if(Portal.current(p)==r.id)occupied=true;
                if(occupied||!r.active.isEmpty()&&r.active.stream().anyMatch(id->dim.getEntityFromUuid(id)!=null))continue;
            }
            if(r.layout!=null){
                r.archived=HollowManager.gson.toJson(r.layout);
                r.layout=null;
                data.markDirty();
            }
            it.remove();break;
        }
    }
    List<Tile> columns;
    long building;
    void request(Run r,EntityPlayerMP p,HollowManager data){
        if(r.layout==null){
            long seed=p.world.getSeed()^Long.rotateLeft(r.gate,23)^r.rank;
            r.layout=Layout.generate(seed,r.rank,r.ash);
            Random rng=new Random(seed);
            List<Node> main=new ArrayList<>();
            for(Node n:r.layout.nodes){
                if(n.role==FIGHT)main.add(n);
                if(n.role==BOSS)n.enemies.add(r.boss);
                if(n.role==ELITE){
                    int tier=-1;
                    for(Roster mob:Roster.all)if(mob.ash==r.ash&&!mob.boss){
                        int k=Dungeon.rank(mob.rank);
                        if(k>Math.min(5,r.rank+1)||k<tier)continue;
                        if(k>tier)n.enemies.clear();
                        tier=k;n.enemies.add(mob.id);
                    }
                    String pick=n.enemies.get(rng.nextInt(n.enemies.size()));
                    n.enemies.clear();n.enemies.add(pick);
                }
            }
            for(int i=0;i<r.pack.size();i++)main.get(i%main.size()).enemies.add(r.pack.get(i));
            for(Node n:main)if(n.enemies.isEmpty())n.role=JUNCTION;
            data.markDirty();
        }
        touch(r,data);
        if(queue.computeIfAbsent(r.id,id->new LinkedHashSet<>()).add(p.getUniqueID()))
            p.sendStatusMessage(new TextComponentString("Opening Gate • Stay close while the dungeon forms"),true);
    }
    void tick(HollowManager data){
        retire(data);
        if(queue.isEmpty())return;
        long id=queue.keySet().iterator().next();
        Run r=data.runs.get(id);
        Set<UUID> party=queue.get(id);
        WorldServer w=data.world;
        party.removeIf(uuid->{
            EntityPlayerMP p=w.getMinecraftServer().getPlayerList().getPlayerByUUID(uuid);
            return p==null||p.world!=w||!p.isEntityAlive()||p.getDistanceSqToCenter(BlockPos.fromLong(r.gate))>36;
        });
        if(party.isEmpty()){queue.remove(id);columns=null;return;}
        if(columns==null||building!=id){columns=r.layout.tiles();building=id;}
        WorldServer world=w.getMinecraftServer().getWorld(HollowConfig.dungeonDimension);
        int chunk=-1;
        long deadline=System.nanoTime()+3000000L;
        for(int i=0;i<HollowConfig.buildColumns&&r.cursor<columns.size();i++){
            Tile t=columns.get(r.cursor);
            int k=key(t.x>>4,t.z>>4);
            if(i>0&&(chunk!=k||System.nanoTime()>deadline))break;
            chunk=k;
            place(world,r,t);
            r.cursor++;
        }
        data.markDirty();
        if(r.cursor<columns.size())return;
        seal(world,r,IRON_BARS);
        world.getChunk(r.at(0,-2));
        Portal.spawn(world,r.at(0,-2),r,true);
        r.built=true;
        queue.remove(id);columns=null;
        for(UUID u:party)Portal.travel(w.getMinecraftServer().getPlayerList().getPlayerByUUID(u),id,false);
    }
    static void put(WorldServer w,BlockPos p,Block b){w.setBlockState(p,b.getDefaultState(),18);}
    static void place(WorldServer w,Run r,Tile t){
        BlockPos p=r.at(t.x,t.z).up(t.y);
        int hash=Objects.hash(t.x,t.z,r.layout.seed)&Integer.MAX_VALUE;
        if(t.wall){
            for(int y=-2;y<=10;y++){
                Block b=r.ash?(hash%5==0?LOG:hash%3==0?COBBLESTONE:STONE):
                    y==0||y==5?NETHER_BRICK:y==3&&hash%9==0?SEA_LANTERN:STONEBRICK;
                put(w,p.up(y),b);
            }
            return;
        }
        Node n=t.room<0?null:r.layout.nodes.get(t.room);
        int u=n==null?0:Math.abs(n.u(t.x,t.z)),v=n==null?0:Math.abs(n.v(t.x,t.z));
        int roof=n==null?5:r.ash?7+hash%3:Math.max(6,10-u/2);
        Block floor=r.ash?(hash%4==0?COBBLESTONE:DIRT):u==2?QUARTZ_BLOCK:STONEBRICK;
        if(n!=null&&n.style==Style.LODGE)floor=PLANKS;
        if(n!=null&&r.ash&&n.role==BOSS&&u*u+v*v<45)floor=HARDENED_CLAY;
        if(n!=null&&!r.ash&&(v==2||v%5==0&&u==0))floor=QUARTZ_BLOCK;
        if(n==null&&((t.x+t.z)%7==0))floor=r.ash?LOG:QUARTZ_BLOCK;
        if(n!=null&&n.role==BOSS&&Math.abs(u*u+v*v-49)<7)floor=r.ash?RED_SANDSTONE:SEA_LANTERN;
        put(w,p.down(),floor);
        if(t.slab)put(w,p,STONE_SLAB);
        put(w,p.up(roof),hash%15==0?(r.ash?GLOWSTONE:SEA_LANTERN):r.ash?STONE:STONEBRICK);
        // A solid backing seals the gaps above stepped vaults and uneven rock.
        for(int y=roof+1;y<=10;y++)put(w,p.up(y),r.ash?STONE:STONEBRICK);
        if(n==null){
            if(Math.floorMod(t.x+t.z,6)==0)put(w,p.up(5),r.ash?GLOWSTONE:SEA_LANTERN);
            return;
        }
        if(r.ash){
            if(v==3&&u<=n.w-3)put(w,p.up(5),LOG);
            if(u==n.w-3&&v<3)put(w,p.up(5),PLANKS);
            if(n.role==BOSS&&v==6&&u<4){
                put(w,p.up(6),LOG);
                if(u>1)for(int y=4;y<6;y++)w.setBlockState(p.up(y),WOOL.getStateFromMeta(14),18);
            }
            if(n.role==BOSS&&u==5&&v==5){
                for(int y=0;y<5;y++)put(w,p.up(y),y%2==0?LOG:RED_SANDSTONE);
                put(w,p.up(5),GLOWSTONE);put(w,p.up(6),OAK_FENCE);
            }
        }else{
            if(v%4==3&&u<n.w-3){
                int rise=Math.max(5,8-u/2);
                for(int y=rise;y<roof;y++)put(w,p.up(y),y==rise?QUARTZ_BLOCK:NETHER_BRICK);
            }
            if(u==3&&v%4==0)put(w,p.down(),SEA_LANTERN);
        }
        if(u==0&&v==0)put(w,p.up(roof-1),r.ash?GLOWSTONE:SEA_LANTERN);
        if(n.role==CACHE&&u==3&&v==2)put(w,p.down(),GOLD_BLOCK);
        if(!r.ash&&u==n.w-2&&v==1){
            put(w,p,QUARTZ_BLOCK);put(w,p.up(),SEA_LANTERN);put(w,p.up(2),STONE_SLAB);
        }
        if(r.ash&&n.w>=7&&u==n.w-2&&v==2){
            put(w,p,LOG);put(w,p.up(),OAK_FENCE);put(w,p.up(2),TORCH);
        }
        if(u<4||v<3)return;
        if(r.ash){
            if(u==n.w-3&&v==3){
                for(int y=0;y<4;y++)put(w,p.up(y),LOG);
                put(w,p.up(4),GLOWSTONE);
            }else if(n.style==Style.LODGE||n.style==Style.WAR_CAMP){
                put(w,p.up(3+Math.max(0,n.w-u-1)),PLANKS);
                if(v==n.h-2)put(w,p,OAK_FENCE);
            }else if(u+v>=n.w+2){
                put(w,p,COBBLESTONE);
                if(hash%3==0)put(w,p.up(),COBBLESTONE_WALL);
            }
        }else if(v%4==3&&u==n.w-3){
            for(int y=0;y<roof;y++)put(w,p.up(y),y==3?SEA_LANTERN:QUARTZ_BLOCK);
        }else if(n.style==Style.OSSUARY||n.style==Style.MAUSOLEUM){
            if(v%3==0){put(w,p,NETHER_BRICK);put(w,p.up(),STONE_SLAB);}
        }else if(v%4==3)put(w,p.up(5),QUARTZ_BLOCK);
    }
    static void seal(WorldServer w,Run r,Block block){
        Node n=r.layout.nodes.get(r.layout.end);int d=n.rotation;
        for(int a=-2;a<=2;a++)for(int y=0;y<5;y++)
            put(w,r.at(n.x-12*DX[d]+a*DZ[d],n.z-12*DZ[d]-a*DX[d]).up(n.y+y),block);
    }
    static final String[] TRIBAL={"tribal_drums","tribal_wind","tribal_chatter","tribal_pebbles"};
    static final String[] CRYPT={"crypt_draft","crypt_whispers","crypt_chains","crypt_drone","crypt_bones"};
    static void visit(Run r,EntityPlayerMP p,HollowManager data){
        WorldServer w=p.getServerWorld();
        int x=p.getPosition().getX()-Dungeon.center(r.id),z=p.getPosition().getZ()-Dungeon.row(r.id);
        if(Math.abs(x)>223||Math.abs(z)>223||p.posY<52||p.posY>86){
            p.connection.setPlayerLocation(Dungeon.center(r.id)+.5,64,Dungeon.row(r.id)+.5,0,0);return;
        }
        if(!p.isEntityAlive()||p.isSpectator()||w.getDifficulty()==EnumDifficulty.PEACEFUL)return;
        for(int i=0;i<r.layout.nodes.size();i++){
            Node n=r.layout.nodes.get(i);
            if(!n.contains(x,z))continue;
            if(r.stage==4&&(!n.cleared||n.rewarded))return;
            if(w.getTotalWorldTime()>=n.soundAt){
                n.soundAt=w.getTotalWorldTime()+180+w.rand.nextInt(121);
                String[] ambient=r.ash?TRIBAL:CRYPT;
                BlockPos source=r.at(n.x,n.z).up(n.y+2);
                EssenceAudio.playAt(p,ambient[w.rand.nextInt(ambient.length)],source.getX(),source.getY(),source.getZ());
            }
            if(n.cleared){
                if(!n.rewarded){Loot.reward(r,n,w,r.at(n.x,n.z).up(n.y));data.markDirty();}
                return;
            }
            if(n.role==CACHE){
                n.cleared=true;data.markDirty();
                Loot.reward(r,n,w,r.at(n.x,n.z).up(n.y));return;
            }
            if(n.enemies.isEmpty()||n.role==BOSS&&r.stage<2)return;
            // An absent UUID may live in an unloaded corridor. Only confirmed death removes it.
            if(r.guards.containsValue(i))return;
            int j=0;
            for(String name:n.enemies){
                Raider mob=Roster.find(name).create(w);
                mob.instance=r.id;mob.room=i;
                BlockPos pos=r.at(n.x+(j%3-1)*2,n.z+(j/3-1)*2).up(n.y);
                mob.setPosition(pos.getX()+.5,pos.getY(),pos.getZ()+.5);
                if(w.spawnEntity(mob)){r.active.add(mob.getUniqueID());r.guards.put(mob.getUniqueID(),i);}
                j++;
            }
            if(n.role==BOSS)r.stage=3;
            else if(r.stage==0)r.stage=1;
            data.markDirty();return;
        }
    }
    static void died(Run r,Raider mob,WorldServer w,HollowManager data){
        UUID uuid=mob.getUniqueID();
        Integer idx=r.guards.remove(uuid);
        if(idx==null||!r.active.remove(uuid))return;
        data.markDirty();
        net.minecraft.item.ItemStack stone=Loot.stone(mob);
        if(!stone.isEmpty())r.layout.nodes.get(idx).stones.add(stone.serializeNBT().toString());
        if(r.guards.containsValue(idx))return;
        Node n=r.layout.nodes.get(idx);
        if(n.cleared)return;
        n.cleared=true;
        BlockPos center=r.at(n.x,n.z).up(n.y);
        Loot.reward(r,n,w,center);
        if(n.role==BOSS){
            r.stage=4;
            // Any unfinished optional room is retired with the cleared cell.
            r.guards.clear();r.active.clear();
            Portal.spawn(w,center.south(3),r,true);
            Loot.complete(r,w);
        }else if(r.stage<2){
            for(Node room:r.layout.nodes)if(room.role==FIGHT&&!room.cleared)return;
            r.stage=2;seal(w,r,AIR);
        }
    }
}
