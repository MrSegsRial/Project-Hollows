package hollow.client;
import hollow.*;
import maninthehouse.epicfight.utils.game.IExtendedDamageSource;
import net.minecraft.world.*;
import java.io.File;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import static hollow.client.SystemClient.*;
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class Capture {
 static boolean launched,granted;
 static int tick;
 @SubscribeEvent public static void run(TickEvent.ClientTickEvent e)throws Exception{
  if(e.phase!=TickEvent.Phase.END)return;
  if(!launched&&mc.currentScreen instanceof net.minecraft.client.gui.GuiMainMenu){
   launched=true;mc.gameSettings.pauseOnLostFocus=false;mc.gameSettings.enableVsync=false;
   mc.gameSettings.renderDistanceChunks=5;mc.gameSettings.guiScale=2;
   mc.launchIntegratedServer("attr"+System.currentTimeMillis(),"Demo",new WorldSettings(125,GameType.SURVIVAL,false,false,WorldType.FLAT).enableCommands());
  }
  if(mc.player==null||mc.getIntegratedServer()==null)return;
  if(mc.currentScreen instanceof net.minecraft.client.gui.GuiGameOver){mc.player.respawnPlayer();mc.displayGuiScreen(null);return;}
  if(mc.currentScreen!=null)return;
  mc.inGameHasFocus=true;
  ++tick;
  if(tick==5)mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
  final int n=tick;
  if(n==10)server(p->{
   p.world.getGameRules().setOrCreateGameRule("doMobSpawning","false");
   p.connection.setPlayerLocation(.5,4,-3.2,0,9);
   p.world.getChunk(0,0);
   v=new Vesper(p.world);v.setNoAI(true);v.renderYawOffset=v.rotationYawHead=180;v.setLocationAndAngles(.5,4,.5,180,0);p.world.spawnEntity(v);
   p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND,new net.minecraft.item.ItemStack(MoltenFist.ITEM));
  });
  if(n==40||n==60||n==80||n==100||n==120||n==150||n==190)server(p->{
   p.rotationYaw=0;p.rotationPitch=26;
   if(n<=120)v.attackEntityFrom(IExtendedDamageSource.causePlayerDamage(p,IExtendedDamageSource.StunType.SHORT,IExtendedDamageSource.DamageType.PHYSICAL,0),15);
   if(n==150||n==190){
    p.setSneaking(n==190);
    for(int i=0;i<2;i++)System.out.println("CAST "+n+" "+MoltenFist.ITEM.onItemRightClick(p.world,p,net.minecraft.util.EnumHand.MAIN_HAND).getType());
   }
  });
  if(n%10==0&&n>=20)server(p->System.out.println("MOLTEN "+n+" "+v.getHealth()+" heat "+MoltenFist.heat(p.getHeldItemMainhand(),p.world.getTotalWorldTime())));
  if(n>=28&&n%4==0)save("fist"+n);
  if(n==245)mc.shutdown();
 }
 static Vesper v;
 static void server(java.util.function.Consumer<net.minecraft.entity.player.EntityPlayerMP> f){
  mc.getIntegratedServer().addScheduledTask(()->{
   try{f.accept(mc.getIntegratedServer().getPlayerList().getPlayers().get(0));}
   catch(Throwable t){System.err.println("MOLTEN FAILED");t.printStackTrace();}
  });
 }
 static void save(String name)throws Exception{
  javax.imageio.ImageIO.write(net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer()),"png",new File(name+".png"));
 }
}
