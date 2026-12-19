package hollow;

import java.util.*;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.Entity;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.*;
import net.minecraft.nbt.*;
import net.minecraft.command.*;
import static net.minecraft.init.Blocks.*;

/** Deterministic column plan. Scan first, then write only to empty cells. */
public final class Sanctuary {
    static final int HALF=60,SIDE=121,COUNT=SIDE*SIDE;
    final UUID hollow,boss;
    final BlockPos center;
    int cursor;
    boolean spawned,defeated,rage;
    String blocked="";
    Sanctuary(BlockPos p,UUID h,UUID b){center=p;hollow=h;boss=b;}
    boolean protects(BlockPos p){
        return Math.abs(p.getX()-center.getX())<=HALF&&Math.abs(p.getZ()-center.getZ())<=HALF
            &&p.getY()>=center.getY()-1&&p.getY()<=center.getY()+29;
    }
    public static boolean tryGenerate(WorldServer w,BlockPos p,Random rng){
        if(w.provider.getDimension()!=0||rng.nextInt(HollowConfig.palaceRarity)!=0)return false;
        try{start(HollowManager.get(w),p);return true;}catch(CommandException ex){return false;}
    }
    static Sanctuary start(HollowManager m,BlockPos p)throws CommandException{
        if(p.getY()<2||p.getY()>224)throw new CommandException("Choose elevation 2–224");
        for(Sanctuary s:m.palaces.values())if(s.center.distanceSq(p)<256*256)throw new CommandException("Another sanctuary is nearby");
        for(Hollow h:m.sorted)if(h.distanceSquared(p.getX(),p.getY(),p.getZ())<Math.pow(h.radius+100,2))throw new CommandException("Choose an isolated site");
        WorldServer w=m.world;
        if(!w.getWorldBorder().contains(p.add(-61,0,-61))||!w.getWorldBorder().contains(p.add(61,0,61)))throw new CommandException("Outside border");
        Sanctuary s=new Sanctuary(p,UUID.randomUUID(),UUID.randomUUID());
        m.palaces.put(s.hollow,s);m.markDirty();return s;
    }
    static IBlockState tile(int x,int y,int z){
        int a=Math.abs(x),b=Math.abs(z),r=Math.max(a,b),d=x*x+z*z;
        int noise=Math.floorMod((x*73471^z*91237)*13,101);
        IBlockState red=CONCRETE.getStateFromMeta(14),wood=LOG2.getStateFromMeta(1),roof=NETHER_BRICK.getDefaultState();
        IBlockState stone=STONEBRICK.getStateFromMeta(noise%3);
        if(y==0){
            if(Math.abs(d-576)<25||Math.abs(d-484)<15||d<55&&a==b||r>29&&noise<3)return RED_NETHER_BRICK.getDefaultState();
            if(a==0||b==0||r==30||r==32||d>576&&a<6&&b%3==1)return POLISHED();
            if(d<625)return noise<13?STONE.getStateFromMeta(5):STONEBRICK.getStateFromMeta(noise<19?2:0);
            return noise<18?stone:CONCRETE.getStateFromMeta(noise%4==0?15:7);
        }
        // Dueling court and gate axis stay clear.
        if(d<625)return null;
        if(z>=31&&z<=33||z==54){
            int h=z==54?9:12;
            if(a==6&&y<h)return y<3?roof:red;
            if(a<=8&&y==h-3||a<=10&&y==h-1)return red;
            if(a<=11&&y==h+(a>=9?1:0))return roof;
            if(a<=1&&y==h-2)return GOLD_BLOCK.getDefaultState();
        }
        if(z<-30&&a<=25){
            int depth=Math.abs(z+45);
            if(y<=2&&a<=21||y==1&&a<10)return stone;
            // Double swept eaves and a fractured upper ridge.
            for(int layer=0;layer<2;layer++){
                int span=25-layer*6,over=14-layer*4;
                int h=10+layer*7+(over-depth)/2+Math.max(0,a-span+4)/2;
                if(a<=span&&depth<=over&&y==h&&!(x<-10&&z<-43&&noise<28))
                    return depth==0||a==span?RED_NETHER_BRICK.getDefaultState():roof;
            }
            if(a<=18&&x%6==0&&(depth==10||depth==0)&&y<=(x==-12?6:16))return y==3?roof:red;
            if(a<=18&&y>=10&&y<=16&&depth==7)return wood;
            if(a<=18&&y<=10&&(depth==10&&z<-45||a==18&&depth<=10))return noise<7?null:wood;
            if(z==-35&&y==10&&a<21)return roof;
            if(z==-34&&a%6==0&&y>=6+noise%3&&y<10)return WOOL.getStateFromMeta(14);
            if(z==-40&&a<4&&y<=4)return OBSIDIAN.getDefaultState();
        }
        if((r>=58||a==33&&b<34||b==33&&a>7)&&!(z>0&&a<9)){
            int h=r>=58?7:6;
            if(y<=h)return y<3?stone:(x+z)%6==0?wood:CONCRETE.getStateFromMeta(8);
            if(y==h+1)return roof;
        }
        if((a==27&&b%10==0&&b<=30)||(a==8&&z>34&&z%6==0)){
            if(y==1||y==4)return stone;
            if(y==2)return COBBLESTONE_WALL.getDefaultState();
            if(y==3)return noise<20?stone:GLOWSTONE.getDefaultState();
        }
        if(a==29&&b==22&&y<8)return wood;
        if(b==22&&a>=25&&a<=32&&y==4+Math.abs(a-29)/2)return LOG2.getStateFromMeta(5);
        if(a==29&&b>=19&&b<=25&&y==6+Math.abs(b-22)/2)return LOG2.getStateFromMeta(9);
        if(a>35&&a%7==0&&b%9==0&&y<=2+noise%6)return y==1?stone:wood;
        if(r>35&&a>13&&noise==7&&y==1)return IRON_BARS.getDefaultState();
        if(r>28&&noise==5&&y==1&&a>9)return RED_CARPET();
        return null;
    }
    static IBlockState POLISHED(){return STONE.getStateFromMeta(6);}
    static IBlockState RED_CARPET(){return CARPET.getStateFromMeta(14);}
    void tick(HollowManager m){
        if(spawned||defeated)return;
        WorldServer w=m.world;
        for(int n=0;n<HollowConfig.palaceColumns&&cursor<COUNT*2;n++){
            int i=cursor%COUNT,x=i%SIDE-HALF,z=i/SIDE-HALF;
            BlockPos p=center.add(x,-1,z);
            if(!w.isAreaLoaded(p.add(-1,0,-1),p.add(1,0,1))){blocked="waiting for "+p;return;}
            if(cursor<COUNT){
                BlockPos surface=w.getHeight(p).down();
                int ground=surface.getY()+1;
                net.minecraft.block.Block top=w.getBlockState(surface).getBlock();
                if(top!=GRASS&&top!=DIRT&&top!=STONE&&top!=SAND&&top!=GRAVEL&&top!=HARDENED_CLAY){
                    blocked="needs natural ground at "+surface;return;
                }
                for(int y=0;y<=26;y++){
                    BlockPos test=p.up(y);
                    if(!w.isAirBlock(test)||w.getTileEntity(test)!=null){blocked="occupied "+test;return;}
                }
                if(ground>p.getY()||ground<p.getY()-4||!w.getBlockState(w.getHeight(p).down()).isFullCube()){
                    blocked="needs clear dry level site at "+p;return;
                }
            }else{
                for(int y=0;y<=26;y++){
                    IBlockState want=tile(x,y,z);
                    if(want==null)continue;
                    BlockPos at=p.up(y);
                    if(w.getBlockState(at)==want)continue;
                    if(!w.isAirBlock(at)||w.getTileEntity(at)!=null||!w.checkNoEntityCollision(new AxisAlignedBB(at))){
                        blocked="obstruction "+at;return;
                    }
                    if(!w.setBlockState(at,want,18)){blocked="write failed "+at;return;}
                }
            }
            cursor++;blocked="";m.markDirty();
        }
        if(cursor==COUNT*2&&w.isAreaLoaded(center,5)){
            if(w.getDifficulty()==net.minecraft.world.EnumDifficulty.PEACEFUL){blocked="switch off Peaceful";return;}
            Entity old=w.getEntityFromUuid(boss);
            if(old==null){
                Annaza a=new Annaza(w);a.setUniqueId(boss);a.owner=hollow;a.anchor=center;
                a.setLocationAndAngles(center.getX()+.5,center.getY(),center.getZ()+.5,0,0);
                if(!clear(w,a)||!w.spawnEntity(a)){blocked="clear center";return;}
                a.play("spawn");
            }
            Hollow h=new Hollow(hollow,EtherVariant.BLACK_DEATH,center.getX()+.5,center.getY(),center.getZ()+.5,
                Math.max(HollowConfig.depletion+1,HollowConfig.zenlessLimit/3),HollowConfig.zenlessLimit);
            h.resize(96);h.required=Hollow.duration(m.random);
            m.all.put(hollow,h);spawned=true;m.changed();
        }
    }
    static boolean clear(WorldServer w,Annaza a){
        AxisAlignedBB box=a.getEntityBoundingBox();
        return w.isAreaLoaded(a.getPosition(),4)&&w.getWorldBorder().contains(a.getPosition())&&w.getBlockState(a.getPosition().down()).isTopSolid()
            &&w.getCollisionBoxes(a,box).isEmpty()&&!w.containsAnyLiquid(box)&&w.checkNoEntityCollision(box);
    }
    public String toString(){return center+" | Hollow "+hollow+" | Annaza "+boss+" | "+cursor+"/"+(COUNT*2)+" "+blocked+
        " | spawned "+spawned+" defeated "+defeated+" phase II "+rage;}
    NBTTagCompound save(){
        NBTTagCompound t=new NBTTagCompound();t.setUniqueId("h",hollow);t.setUniqueId("b",boss);t.setLong("p",center.toLong());
        t.setInteger("i",cursor);t.setBoolean("s",spawned);t.setBoolean("d",defeated);t.setBoolean("r",rage);return t;
    }
    static Sanctuary load(NBTTagCompound t){
        Sanctuary s=new Sanctuary(BlockPos.fromLong(t.getLong("p")),t.getUniqueId("h"),t.getUniqueId("b"));
        s.cursor=t.getInteger("i");s.spawned=t.getBoolean("s");s.defeated=t.getBoolean("d");s.rage=t.getBoolean("r");return s;
    }
}
