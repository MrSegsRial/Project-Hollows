package hollow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.world.*;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.*;
import net.minecraft.util.EnumFacing;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import java.util.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class Gallery{
 static int tick;
 static boolean launched;
 static volatile Sanctuary site;
 static volatile Annaza judge;
 static volatile String capture="";
 @SubscribeEvent public static void test(TickEvent.ClientTickEvent ev){
    if(ev.phase!=TickEvent.Phase.END)return;
    Minecraft mc=Minecraft.getMinecraft();
    if(!launched&&mc.currentScreen instanceof GuiMainMenu){
      launched=true;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.hideGUI=true;mc.gameSettings.clouds=0;
      mc.launchIntegratedServer("J"+System.currentTimeMillis(),"judge",new WorldSettings(125,GameType.CREATIVE,false,false,WorldType.FLAT).enableCommands());
    }
    if(mc.player==null||mc.getIntegratedServer()==null)return;
    if(++tick==20)mc.getIntegratedServer().addScheduledTask(()->{
      WorldServer w=mc.getIntegratedServer().getWorld(0);
      EntityPlayerMP p=(EntityPlayerMP)w.playerEntities.get(0);
      w.getGameRules().setOrCreateGameRule("doMobSpawning","false");
      w.setWorldTime(11650);
      p.connection.setPlayerLocation(.5,5,5.7,180,-2);
      for(int x=-5;x<=5;x++)for(int z=-5;z<=5;z++)w.getChunk(x,z);
      try{
        HollowManager m=HollowManager.get(w);
        site=Sanctuary.start(m,new BlockPos(0,5,0));
        HollowConfig.palaceColumns=480;
      }catch(Exception ex){ex.printStackTrace();}
    });
    if(tick>20&&site!=null&&tick%40==0)System.out.println("SITE "+tick+" "+site);
    if(tick==130||tick==310||tick==458)mc.getIntegratedServer().addScheduledTask(()->{
        WorldServer w=mc.getIntegratedServer().getWorld(0);
        EntityPlayerMP p=(EntityPlayerMP)w.playerEntities.get(0);
        p.connection.setPlayerLocation(.5,5,5.7,180,-2);
        if(site!=null)judge=(Annaza)w.getEntityFromUuid(site.boss);
    });
    if(tick==380)capture="phase1";
    if(tick==400&&judge!=null)mc.getIntegratedServer().addScheduledTask(()->{System.out.println("MAXHP "+judge.getMaxHealth());judge.setHealth(judge.getMaxHealth()*.45f);});
    if(tick==520)capture="phase2";
    if(tick==560)mc.getIntegratedServer().addScheduledTask(()->{
        EntityPlayerMP p=(EntityPlayerMP)mc.getIntegratedServer().getWorld(0).playerEntities.get(0);
        p.capabilities.isFlying=true;p.sendPlayerAbilities();
        p.connection.setPlayerLocation(10,15,24,160,22);
    });
    if(tick>560)mc.player.capabilities.isFlying=true;
    if(tick==690)capture="court";
    if(tick==730)mc.shutdown();
 }
 @SubscribeEvent public static void shoot(TickEvent.RenderTickEvent e){
    if(e.phase!=TickEvent.Phase.END||capture.isEmpty())return;
    Minecraft mc=Minecraft.getMinecraft();
    try{javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new java.io.File("/workspace/work/"+capture+".png"));}catch(Exception ex){ex.printStackTrace();}
    capture="";
 }
}
