package hollow.client;
import hollow.*;
import maninthehouse.epicfight.client.ClientEngine;
import maninthehouse.epicfight.capabilities.ModCapabilities;
import maninthehouse.epicfight.capabilities.entity.player.PlayerData;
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
  final int n=tick;mc.gameSettings.thirdPersonView=1;
  if(n==24){
   net.minecraft.entity.item.EntityArmorStand camera=new net.minecraft.entity.item.EntityArmorStand(mc.world,.5,3.3,-2.1);
   camera.setLocationAndAngles(.5,3.3,-2.1,-75,6);camera.prevRotationYaw=-75;camera.prevRotationPitch=6;
   camera.lastTickPosX=.5;camera.lastTickPosY=3.3;camera.lastTickPosZ=-2.1;
   mc.setRenderViewEntity(camera);mc.gameSettings.hideGUI=true;
  }
  if(n==20&&!ClientEngine.INSTANCE.isBattleMode())ClientEngine.INSTANCE.toggleActingMode();
  if(n==10)server(p->{
   p.world.setWorldTime(6000);p.world.getGameRules().setOrCreateGameRule("doMobSpawning","false");
   p.connection.setPlayerLocation(.5,4,-3.2,0,9);
   p.world.getChunk(0,0);
   v=new Vesper(p.world);v.setNoAI(true);v.renderYawOffset=v.rotationYawHead=180;v.setLocationAndAngles(.5,4,-1.64,180,0);p.world.spawnEntity(v);
   p.setHeldItem(net.minecraft.util.EnumHand.MAIN_HAND,new net.minecraft.item.ItemStack(MoltenFist.ITEM));
  });
  if(n==32||n==48||n==64)server(p->{
   PlayerData<?> data=(PlayerData<?>)p.getCapability(ModCapabilities.CAPABILITY_ENTITY,null);
   maninthehouse.epicfight.capabilities.item.CapabilityItem item=p.getHeldItemMainhand().getCapability(ModCapabilities.CAPABILITY_ITEM,null);
   int id=item.getAutoAttckMotion(data).get((n-32)/16).getId();
   System.out.println("COMBO "+id);
   data.playAnimationSynchronize(id,0);
  });
  if(n==80)server(p->v.setPositionAndUpdate(.5,4,.5));
  if(n==80||n==95||n==110||n==125||n==140||n==150||n==190)server(p->{
   p.rotationYaw=0;p.rotationPitch=26;
   if(n<=140)v.attackEntityFrom(IExtendedDamageSource.causePlayerDamage(p,IExtendedDamageSource.StunType.SHORT,IExtendedDamageSource.DamageType.PHYSICAL,0),15);
   if(n==150||n==190){
    p.setSneaking(n==190);
    for(int i=0;i<2;i++)System.out.println("CAST "+n+" "+MoltenFist.ITEM.onItemRightClick(p.world,p,net.minecraft.util.EnumHand.MAIN_HAND).getType());
   }
  });
  if(n%10==0&&n>=20)server(p->System.out.println("MOLTEN "+n+" "+v.getHealth()+" heat "+MoltenFist.heat(p.getHeldItemMainhand(),p.world.getTotalWorldTime())));
  if(n>=28&&n<245)save("epunch"+n);
  if(n==245){images.shutdown();images.awaitTermination(12,java.util.concurrent.TimeUnit.SECONDS);mc.shutdown();}
 }
 // The local player is normally culled when a detached camera is active.
 @SubscribeEvent(priority=net.minecraftforge.fml.common.eventhandler.EventPriority.HIGHEST)
 public static void film(net.minecraftforge.client.event.RenderWorldLastEvent e){
  if(mc.player==null||tick<24||mc.getRenderViewEntity()==mc.player)return;
  float f=e.getPartialTicks();
  net.minecraft.util.math.Vec3d pos=mc.player.getPositionEyes(f).subtract(mc.getRenderViewEntity().getPositionEyes(f));
  maninthehouse.epicfight.client.events.engine.RenderEngine engine=ClientEngine.INSTANCE.renderEngine;
  engine.renderEntityArmatureModel(mc.player,ClientEngine.INSTANCE.getPlayerData(),
    (net.minecraft.client.renderer.entity.RenderLivingBase<?>)mc.getRenderManager().getEntityRenderObject(mc.player),
    engine.getEntityRenderer(mc.player),pos.x,pos.y+mc.getRenderViewEntity().getEyeHeight()-mc.player.getEyeHeight(),pos.z,f);
 }
 static Vesper v;
 static final java.util.concurrent.ExecutorService images=java.util.concurrent.Executors.newFixedThreadPool(2);
 static void server(java.util.function.Consumer<net.minecraft.entity.player.EntityPlayerMP> f){
  mc.getIntegratedServer().addScheduledTask(()->{
   try{f.accept(mc.getIntegratedServer().getPlayerList().getPlayers().get(0));}
   catch(Throwable t){System.err.println("MOLTEN FAILED");t.printStackTrace();}
  });
 }
 static void save(String name)throws Exception{
  java.awt.image.BufferedImage frame=net.minecraft.util.ScreenShotHelper.createScreenshot(mc.displayWidth,mc.displayHeight,mc.getFramebuffer());
  images.execute(()->{try{javax.imageio.ImageIO.write(frame,"png",new File(name+".png"));}catch(Exception e){throw new RuntimeException(e);}});
 }
}
