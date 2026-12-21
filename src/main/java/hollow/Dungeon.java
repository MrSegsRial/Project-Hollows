package hollow;
import java.util.*;
import net.minecraft.world.*;
import net.minecraft.world.gen.*;
import net.minecraft.util.math.*;
import net.minecraft.init.Blocks;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;

/** A flat, empty dimension. Only player visits create cells, 512 blocks apart. */
public class Dungeon extends WorldProviderSurface {
    static DimensionType type;
    // Chunks at the edge of a small cell may lack the neighbors required for
    // vanilla block-light propagation. Keep a dim ambient floor in this dimension.
    @Override protected void generateLightBrightnessTable(){
        super.generateLightBrightnessTable();
        for(int i=0;i<lightBrightnessTable.length;i++)
            lightBrightnessTable[i]=.27f+.73f*lightBrightnessTable[i];
    }
    public DimensionType getDimensionType(){return type;}
    public int getRespawnDimension(EntityPlayerMP player){return 0;}
    public boolean canRespawnHere(){return false;}
    public IChunkGenerator createChunkGenerator(){return new ChunkGeneratorFlat(world,world.getSeed(),false,"3;minecraft:bedrock;127;");}
    static final String[] RANK={"F","F+","E","E+","D","D+"};
    static int rank(String s){return Arrays.asList(RANK).indexOf(s.toUpperCase(Locale.ROOT));}
    static int center(long id){return (int)(id%50000)*512;}
    static int row(long id){return (int)(id/50000)*512;}
    static class Run {
        long id,gate,elapsed;
        int cursor;
        transient long lastClock=-1;
        Layout layout;
        String archived;
        void resume(){
            if(archived!=null){
                layout=HollowManager.gson.fromJson(archived,Layout.class);
                archived=null;
            }
        }
        Map<UUID,Integer> guards=new HashMap<>();
        Map<UUID,Long> returns=new HashMap<>();
        Run(){} // Gson defaults for legacy saves
        
        int rank,stage,summoned;
        boolean ash,built;
        String boss;
        List<String> pack=new ArrayList<>();
        Set<UUID> active=new HashSet<>();
        Run(long id,BlockPos gate,int rank,boolean ash,Random rng){
            this.id=id;this.gate=gate.toLong();this.rank=rank;this.ash=ash;
            List<Roster> choices=new ArrayList<>(),bosses=new ArrayList<>();
            int cap=Math.min(5,rank+1),tier=Math.min(ash?4:5,rank+2);
            for(Roster r:Roster.all)if(r.ash==ash){
                if(r.boss && rank(r.rank)>=rank-(rank==5&&ash?1:0)&&rank(r.rank)<=Math.min(5,tier+1))bosses.add(r);
                if(!r.boss&&rank(r.rank)<=cap)choices.add(r);
            }
            boss=bosses.get(rng.nextInt(bosses.size())).id;
            int budget=HollowConfig.baseThreat+rank*HollowConfig.rankThreat;
            while(budget>0&&pack.size()<12){
                final int remaining=budget;
                choices.removeIf(r->rank(r.rank)+1>remaining);
                if(choices.isEmpty())break;
                Roster pick=choices.get(rng.nextInt(choices.size()));
                pack.add(pick.id);budget-=rank(pick.rank)+1;
            }
        }
        BlockPos at(int x,int z){return new BlockPos(center(id)+x,64,row(id)+z);}
        void door(WorldServer w,Block block){
            for(int x=-2;x<=2;x++)for(int y=0;y<7;y++)w.setBlockState(at(x,23).up(y),block.getDefaultState(),2);
        }
        void visit(EntityPlayerMP p,HollowManager m){
            if(archived!=null)resume();
            if(layout!=null){Depths.visit(this,p,m);return;}
            WorldServer w=p.getServerWorld();
            int x=p.getPosition().getX()-center(id),z=p.getPosition().getZ()-row(id);
            if(stage<2&&z>=23||Math.abs(x)>20||z< -6||z>43||p.posY<62||p.posY>71){
                p.connection.setPlayerLocation(center(id)+.5,64,row(id)+.5,0,0);return;
            }
            if(!p.isEntityAlive()||p.isSpectator())return;
            if(w.getDifficulty()==EnumDifficulty.PEACEFUL)return;
            if(stage==1||stage==3){
                if(w.getTotalWorldTime()%100==0&&w.isAreaLoaded(at(0,18),24)){
                    if(active.removeIf(uuid->w.getEntityFromUuid(uuid)==null)){
                        if(active.isEmpty())stage--;
                        m.markDirty();
                    }
                }
                return;
            }
            if((stage==0&&z>=6)||(stage==2&&z>=24)){
                boolean bossRoom=stage==2;
                int count=bossRoom?1:pack.size();
                for(int i=0;i<count;i++){
                    Raider r=Roster.find(bossRoom?boss:pack.get(i)).create(w);
                    r.instance=id;r.room=stage;
                    BlockPos spot=bossRoom?at(0,34):at((i%4)*3-4,14+i/4*2);
                    r.setPosition(spot.getX()+.5,64,spot.getZ()+.5);
                    if(w.spawnEntity(r))active.add(r.getUniqueID());
                }
                if(!active.isEmpty()){stage++;m.markDirty();}
            }
        }
        boolean defeated(UUID mob){
            if(!active.remove(mob))return false;
            if(active.isEmpty())stage++;
            return true;
        }
        public String toString(){return "#"+id+" "+RANK[rank]+" "+(ash?"Ashjaw":"Undead")+" "+BlockPos.fromLong(gate)+" stage="+stage+" remaining="+active.size()+" boss="+boss;}
    }
}
