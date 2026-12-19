package hollow;
import java.util.*;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.util.math.BlockPos;
import net.minecraft.init.Blocks;

/** Temporary FMLServerStartedEvent probe for an empty, normal-difficulty superflat world. */
public final class PaceProbe {
    static WorldServer world;
    static final int X=3208,Z=3208;
    static Ethereal mob(int i){
        Ethereal m=new Ethereal(world);
        m.select(i);
        m.getRNG().setSeed(215);
        m.setLocationAndAngles(X+.5,4,Z+.5,0,0);
        m.rotationYawHead=0;
        m.onGround=true;
        world.spawnEntity(m);
        return m;
    }
    static double step(Ethereal m){
        double x=m.posX,z=m.posZ;
        int time=m.ticksExisted;
        world.updateEntityWithOptionalForce(m,true);
        if(m.ticksExisted!=time+1)throw new AssertionError("not ticking");
        return Math.hypot(m.posX-x,m.posZ-z);
    }
    static void line(int i,String lane,int length){
        Ethereal m=mob(i);
        EntityCow target=new EntityCow(world);
        boolean wander=lane.equals("wander");
        if(!wander){m.setAttackTarget(target);m.nextRay=9999;}
        Map<String,Double> dist=new LinkedHashMap<>();
        Map<String,Integer> ticks=new LinkedHashMap<>();
        String last="";
        for(int t=0;t<length;t++){
            if(wander && t%12==0)m.getNavigator().tryMoveToXYZ(m.posX,4,m.posZ+30,.6);
            target.setPosition(m.posX,4,m.posZ+(lane.equals("far")?32:9));
            if(lane.equals("threshold"))target.setPosition(m.posX,4,m.posZ+(t%2==0?18:12));
            boolean turning=lane.equals("turn") && m.action.equals("charge");
            if(lane.equals("turn"))target.setPosition(m.posX+(turning?32:0),4,m.posZ+(turning?0:32));
            double x=m.posX,z=m.posZ;
            double d=step(m);
            if(turning){
                double angle=Math.toDegrees(Math.atan2(m.posX-x,m.posZ-z));
                System.out.printf(Locale.ROOT,"TURN %s %d %.6f%n",m.id(),t,angle);
            }
            if(lane.equals("threshold")&&!m.action.equals("walk"))throw new AssertionError("flapping");
            if(!last.equals(m.action)){
                if(m.role()==3)System.out.println("STATE "+m.id()+" "+lane+" "+t+" "+m.action);
                last=m.action;
            }
            if(wander&&t<8)continue;
            dist.merge(m.action,d,Double::sum);ticks.merge(m.action,1,Integer::sum);
        }
        for(String a:ticks.keySet())
            System.out.printf(Locale.ROOT,"PACE %s %s %s %d %.6f %.6f attr=%.4f%n",m.id(),lane,a,ticks.get(a),dist.get(a),
                20*dist.get(a)/ticks.get(a),m.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue());
        m.setDead();
    }
    public static void run(WorldServer w){
        world=w;
        w.getGameRules().setOrCreateGameRule("doMobSpawning","false");
        for(int x=197;x<=203;x++)for(int z=197;z<=211;z++)w.getChunk(x,z);
        for(int x=X-2;x<=X+2;x++)for(int z=Z-2;z<Z+145;z++){w.setBlockState(new BlockPos(x,3,z),Blocks.GRASS.getDefaultState(),18); for(int y=4;y<10;y++)w.setBlockState(new BlockPos(x,y,z),Blocks.AIR.getDefaultState(),18);}
        for(int i=0;i<10;i++){
            line(i,"wander",28);
            line(i,"near",40);
            if(i%5==3){line(i,"far",280);line(i,"threshold",140);line(i,"turn",120);}
        }
        System.out.println("PACE DONE");
    }
}
