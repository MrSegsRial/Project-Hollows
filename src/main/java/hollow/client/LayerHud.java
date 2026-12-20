package hollow.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import static net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.*;
import static org.lwjgl.opengl.GL11.*;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class LayerHud {
    static final Layers.Sprite ink=(x,y,u,v,w,c)->{
        glColor3ub((byte)(c>>16),(byte)(c>>8),(byte)c);
        glTexCoord2f(u/256f,v/256f);glVertex2i(x,y);
        glTexCoord2f(u/256f,(v+9)/256f);glVertex2i(x,y+9);
        glTexCoord2f((u+w)/256f,(v+9)/256f);glVertex2i(x+w,y+9);
        glTexCoord2f((u+w)/256f,v/256f);glVertex2i(x+w,y);
    };
    private static long oldHp=-1,oldMax=-1,oldArmor=-1,oldGold=-1;
    private static int oldFlags=-1,oldDash=-1;
    private static String health,defense,flags,dash;
    private static void label(Minecraft mc,String s,int x,int y,int color){
        double scale=Math.min(.85,90./Math.max(1,mc.fontRenderer.getStringWidth(s)));
        glPushMatrix();
        glTranslated(x,y,0);glScaled(scale,scale,1);
        mc.fontRenderer.drawStringWithShadow(s,0,0,color);
        glPopMatrix();
    }
    @SubscribeEvent public static void render(RenderGameOverlayEvent.Pre e){
        if(SystemClient.profile==null||e.getType()!=ARMOR&&e.getType()!=HEALTH)return;
        Minecraft mc=Minecraft.getMinecraft();
        EntityPlayerSP p=mc.player;
        if(p==null||p.isSpectator()||p.capabilities.isCreativeMode||mc.getRenderViewEntity()!=p)return;
        e.setCanceled(true);
        if(e.getType()==ARMOR)return;
        NBTTagCompound v=SystemClient.profile.view;
        long hp=Layers.points(p.getHealth()+(p.isEntityAlive()?v.getDouble("reserve"):0));
        long max=Layers.points(p.getMaxHealth()+v.getDouble("capacity"));
        long armor=Layers.points(v.getDouble("armor")),gold=Layers.points(p.getAbsorptionAmount());
        int status=(p.isPotionActive(MobEffects.POISON)?1:0)|(p.isPotionActive(MobEffects.WITHER)?2:0)
            |(p.world.getWorldInfo().isHardcoreModeEnabled()?4:0);
        if(hp!=oldHp||oldMax!=max){
            health=hp+"/"+max+" HP  L"+Layers.layer(hp);oldHp=hp;oldMax=max;
        }
        if(armor!=oldArmor){defense=armor+" ARM  L"+Layers.layer(armor);oldArmor=armor;}
        if(oldGold!=gold||oldFlags!=status){
            flags=(gold>0?"+"+gold+" ABS ":"")+((status&1)>0?"PSN ":"")+((status&2)>0?"WTH ":"")+((status&4)>0?"HC":"");
            oldGold=gold;oldFlags=status;
        }
        int x=Layers.left(e.getResolution().getScaledWidth()),y=e.getResolution().getScaledHeight()-GuiIngameForge.left_height;
        GuiIngameForge.left_height+=flags.isEmpty()?36:46;
        mc.getTextureManager().bindTexture(net.minecraft.client.gui.Gui.ICONS);
        glPushAttrib(GL_CURRENT_BIT|GL_ENABLE_BIT);
        glEnable(GL_TEXTURE_2D);glDisable(GL_LIGHTING);glDisable(GL_CULL_FACE);glDisable(GL_DEPTH_TEST);
        glBegin(GL_QUADS);
        Layers.row(ink,x,y,hp,false,status);Layers.row(ink,x,y-18,armor,true,status);
        glEnd();glPopAttrib();
        label(mc,health,x,y-9,0xffffff);label(mc,defense,x,y-27,0x91dcff);
        if(!flags.isEmpty())label(mc,flags,x,y-37,0xffdb60);
        mc.getTextureManager().bindTexture(net.minecraft.client.gui.Gui.ICONS);
        net.minecraft.client.renderer.GlStateManager.color(1,1,1,1);
    }
    @SubscribeEvent public static void timer(RenderGameOverlayEvent.Post e){
        if(e.getType()!=CROSSHAIRS||DodgeClient.remaining[0]<=0)return;
        int d=(DodgeClient.remaining[0]+1)/2;
        if(d!=oldDash){dash="Dash "+d/10+"."+d%10+"s";oldDash=d;}
        label(Minecraft.getMinecraft(),dash,e.getResolution().getScaledWidth()/2-20,e.getResolution().getScaledHeight()/2+17,0x75dcff);
    }
}
