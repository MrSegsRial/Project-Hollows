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
    public DimensionType getDimensionType(){return type;}
    public int getRespawnDimension(EntityPlayerMP player){return 0;}
    public boolean canRespawnHere(){return false;}
    public IChunkGenerator createChunkGenerator(){return new ChunkGeneratorFlat(world,world.getSeed(),false,"3;minecraft:bedrock;127;");}
    static final String[] RANK={"F","F+","E","E+","D","D+"};
    static int rank(String s){return Arrays.asList(RANK).indexOf(s.toUpperCase(Locale.ROOT));}
    static int center(long id){return (int)(id%50000)*512;}
    static int row(long id){return (int)(id/50000)*512;}
    static int room(int x,int z){
        if(Math.abs(x)<=4 && Math.abs(z)<=4)return 1;
        if(Math.abs(x)<=7 && Math.abs(z-15)<=6)return 2;
        if(Math.abs(x)<=9 && Math.abs(z-33)<=8)return 3;
        if(Math.abs(x-14)<=4 && Math.abs(z-15)<=4)return 4;
        if(Math.abs(x+14)<=4 && Math.abs(z-15)<=4)return 5;
        if(Math.abs(x)<=2&&z>=0&&z<=33||Math.abs(z-15)<=1&&Math.abs(x)<=14)return 6;
        return 0;
    }
    static class Run {
        long id,gate;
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
        void build(WorldServer w){
            if(built)return;
            Random rng=new Random(gate);
            for(int x=-19;x<=19;x++)for(int z=-5;z<=42;z++){
                int room=room(x,z);
                if(room==0 && room(x-1,z)+room(x+1,z)+room(x,z-1)+room(x,z+1)==0)continue;
                BlockPos p=at(x,z);
                Block stone=ash?Blocks.COBBLESTONE:Blocks.STONEBRICK;
                w.setBlockState(p.down(),(ash?Blocks.GRAVEL:Blocks.STONEBRICK).getDefaultState(),2);
                w.setBlockState(p.down(2),Blocks.BEDROCK.getDefaultState(),2);
                w.setBlockState(p.up(7),(x%6==0&&z%6==0?Blocks.GLOWSTONE:stone).getDefaultState(),2);
                if(room==0){
                    for(int y=0;y<7;y++){
                        Block b=ash?(z%4==0||x%6==0?Blocks.LOG:rng.nextBoolean()?Blocks.STONE:stone):
                            y==2&&z%3==0?Blocks.QUARTZ_BLOCK:y==5?Blocks.NETHER_BRICK:stone;
                        w.setBlockState(p.up(y),b.getDefaultState(),2);
                    }
                }else if(Math.abs(x)>=11 && Math.abs(z-15)==3){
                    w.setBlockState(p,(ash?Blocks.PLANKS:Blocks.STONE_SLAB).getDefaultState(),2);
                    if(x%4==0)w.setBlockState(p.up(),(ash?Blocks.OAK_FENCE:Blocks.COBBLESTONE_WALL).getDefaultState(),2);
                }else if(Math.abs(x)==8&&z%4==0&&room==3){
                    for(int y=0;y<7;y++)w.setBlockState(p.up(y),(ash?Blocks.LOG:Blocks.QUARTZ_BLOCK).getDefaultState(),2);
                }
            }
            for(int side:new int[]{-1,1}){
                for(int z:new int[]{10,20,27,39}){
                    BlockPos post=at(side*6,z);
                    for(int y=0;y<3;y++)w.setBlockState(post.up(y),(ash?Blocks.LOG:Blocks.NETHER_BRICK).getDefaultState(),2);
                    w.setBlockState(post.up(3),Blocks.GLOWSTONE.getDefaultState(),2);
                }
                for(int x=11;x<=17;x++)for(int z:new int[]{12,18}){
                    BlockPos wall=at(side*x,z);
                    if(ash){
                        w.setBlockState(wall.up(3),Blocks.PLANKS.getDefaultState(),2);
                        if(x%3==2)for(int y=0;y<3;y++)w.setBlockState(wall.up(y),Blocks.LOG.getDefaultState(),2);
                        for(int k=1;k<=2;k++)w.setBlockState(wall.up(3+k).add(0,0,z<15?k:-k),Blocks.PLANKS.getDefaultState(),2);
                    }else if(x%2==1){
                        w.setBlockState(wall,Blocks.COBBLESTONE_WALL.getDefaultState(),2);
                        w.setBlockState(wall.add(0,0,z<15?1:-1),Blocks.STONE_SLAB.getDefaultState(),2);
                    }
                }
            }
            if(rng.nextBoolean()){
                BlockPos p=at(-15,15);
                w.setBlockState(p,Blocks.CHEST.getDefaultState(),2);
                ((net.minecraft.tileentity.TileEntityChest)w.getTileEntity(p)).setInventorySlotContents(0,new ItemStack(Items.GOLD_INGOT,rank+1));
            }
            door(w,Blocks.IRON_BARS);
            Portal.spawn(w,at(0,-2),this,true);built=true;
        }
        void door(WorldServer w,Block block){
            for(int x=-2;x<=2;x++)for(int y=0;y<7;y++)w.setBlockState(at(x,23).up(y),block.getDefaultState(),2);
        }
        void visit(EntityPlayerMP p,HollowManager m){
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
