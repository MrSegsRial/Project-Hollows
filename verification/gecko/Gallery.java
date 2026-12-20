package hollow;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.*;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import java.io.File;
import java.util.Arrays;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class Gallery {
    static boolean launched;
    static int tick,frame;
    static long[][] samples=new long[2][120];
    static Ethereal baseline;
    static boolean windup,impact;
    static volatile Prism[] group;

    @SubscribeEvent public static void client(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getMinecraft();
        if(!launched && mc.currentScreen instanceof net.minecraft.client.gui.GuiMainMenu){
            launched=true;
            mc.gameSettings.pauseOnLostFocus=false;
            mc.gameSettings.hideGUI=true;
            mc.gameSettings.renderDistanceChunks=3;
            mc.gameSettings.enableVsync=false;
            mc.launchIntegratedServer("prism"+System.currentTimeMillis(),"gallery",
                new WorldSettings(125,GameType.CREATIVE,false,false,WorldType.FLAT).enableCommands());
        }
        if(mc.player==null || mc.getIntegratedServer()==null)return;
        tick++;
        if(tick==20)mc.getIntegratedServer().addScheduledTask(()->{
            EntityPlayerMP player=mc.getIntegratedServer().getPlayerList().getPlayers().get(0);
            player.connection.setPlayerLocation(8,4,3,0,6);
            Prism[] mobs=new Prism[4];
            for(int i=0;i<mobs.length;i++){
                Prism p=mobs[i]=new Prism(player.world);
                p.setLocationAndAngles(8+(i-1.5)*2,4,9,180,0);
                p.rotationYawHead=p.renderYawOffset=180;
                p.forceSpawn=true;
                p.setNoAI(true);
                player.world.spawnEntity(p);
            }
            group=mobs;
        });
        if(tick%40==0 && group!=null)mc.getIntegratedServer().addScheduledTask(()->{
            group[1].begin(GeoEthereal.Pose.ATTACK);
            group[2].begin(GeoEthereal.Pose.PHASE);
            group[3].begin(GeoEthereal.Pose.STAGGER);
        });
        if((frame>=120 && windup && impact) || tick>300)mc.shutdown();
    }

    @SubscribeEvent public static void render(TickEvent.RenderTickEvent event)throws Exception{
        Minecraft mc=Minecraft.getMinecraft();
        if(event.phase!=TickEvent.Phase.END || tick<55 || mc.world==null)return;
        Entity prism=mc.world.getEntityByID(group[0].getEntityId());
        if(prism==null)return;
        if(frame==0)baseline=new Ethereal(mc.world);
        Prism attacker=(Prism)mc.world.getEntityByID(group[1].getEntityId());
        String shot=null;
        if(attacker!=null && attacker.action()==GeoEthereal.Pose.ATTACK){
            int age=attacker.actionAge();
            if(!windup && age>=6 && age<=8){shot="windup";windup=true;}
            if(!impact && age>=12 && age<=14){shot="impact";impact=true;}
        }
        if(shot!=null)
            javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(
                mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new File(shot+".png"));
        if(frame>=120)return;
        for(int j=0;j<2;j++){
            int index=(frame+j)%2;
            Entity mob=index==0?baseline:prism;
            mob.ticksExisted=prism.ticksExisted;
            long start=System.nanoTime();
            mc.getRenderManager().renderEntity(mob,0,0,-6,0,event.renderTickTime,false);
            samples[index][frame]=System.nanoTime()-start;
        }
        if(++frame==120)for(int i=0;i<2;i++){
            long[] s=Arrays.copyOfRange(samples[i],20,120);
            Arrays.sort(s);
            System.out.println("GALLERY "+i+" median ns "+s[50]+" p95 "+s[94]);
        }
    }
}
