package hollow.client;
import hollow.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.*;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public class DodgeClient {
    static final Dilation.Gate gate=new Dilation.Gate();
    static int[] pending;
    static float gray;
    static final int[] remaining=new int[2],length=new int[2],active=new int[2];
    static void signal(int k,int t,int w){remaining[k]=length[k]=t;active[k]=w;}
    @SubscribeEvent public static void readiness(net.minecraftforge.client.event.RenderGameOverlayEvent.Post e){
        if(!HollowConfig.defenseHud||e.getType()!=net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.CROSSHAIRS)return;
        int x=e.getResolution().getScaledWidth()/2,y=e.getResolution().getScaledHeight()/2+12;
        for(int k=0;k<2;k++)if(remaining[k]>0){
            int left=x+(k==0?-15:2),age=length[k]-remaining[k];
            int color=k==0?0xff59ceff:0xffffbc4a;
            net.minecraft.client.gui.Gui.drawRect(left-1,y-1,left+14,y+3,0x99071118);
            net.minecraft.client.gui.Gui.drawRect(left,y,left+Math.max(1,13*remaining[k]/length[k]),y+2,age<active[k]?0xfffdfdff:color);
        }
    }
    static void receive(int[] ids,int ticks){
        Minecraft.getMinecraft().addScheduledTask(()->{pending=ids;if(ticks>0)gray=Math.min(1,ticks/6f);});
    }
    @SubscribeEvent public static void overlay(net.minecraftforge.client.event.RenderGameOverlayEvent.Pre e){
        if(e.getType()!=net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.ALL||gray<=0)return;
        int w=e.getResolution().getScaledWidth(),h=e.getResolution().getScaledHeight();
        net.minecraft.client.gui.Gui.drawRect(0,0,w,h,((int)(gray*53)<<24)|0x888c91);
    }
    static final KeyBinding key=new KeyBinding("Dash",org.lwjgl.input.Keyboard.KEY_LMENU,"Project: Ascension");
    static KeyBinding parry;
    static boolean held;
    static void init(){
        int code=org.lwjgl.input.Keyboard.KEY_R;
        for(KeyBinding k:Minecraft.getMinecraft().gameSettings.keyBindings)if(k.getKeyCode()==code)code=0;
        parry=new KeyBinding("Parry",code,"Project: Ascension");
        ClientRegistry.registerKeyBinding(parry);
        ClientRegistry.registerKeyBinding(key);}
    static int down(KeyBinding k){return k.isKeyDown()?1:0;}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        Minecraft mc=Minecraft.getMinecraft();
        GameSettings g=mc.gameSettings;
        gate.release();
        if(mc.world==null){pending=null;gray=0;remaining[0]=remaining[1]=0;}
        if(e.phase==TickEvent.Phase.START&&!mc.isGamePaused())
            for(int k=0;k<2;k++)if(remaining[k]>0)remaining[k]--;
        if(e.phase==TickEvent.Phase.START){
            if(pending!=null){for(int id:pending)gate.hold(mc.world.getEntityByID(id));pending=null;}
            else gray=Math.max(0,gray-.17f);
        }
        if(e.phase==TickEvent.Phase.END){
            boolean pressed=parry.isPressed();
            if((pressed||parry.isKeyDown())&&!held&&mc.currentScreen==null&&mc.inGameHasFocus&&mc.player!=null)
                Parry.request();
            held=parry.isKeyDown();
        }
        if(e.phase==TickEvent.Phase.END)while(key.isPressed()){
            if(mc.currentScreen==null&&mc.inGameHasFocus&&mc.player!=null&&mc.player.isEntityAlive()&&!mc.player.isSpectator())
                Dash.request(down(g.keyBindForward)-down(g.keyBindBack),down(g.keyBindRight)-down(g.keyBindLeft));
        }
    }
}
