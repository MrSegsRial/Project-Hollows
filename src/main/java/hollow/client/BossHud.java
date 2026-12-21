package hollow.client;
import hollow.*;
import java.util.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.*;
import net.minecraft.entity.*;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** One scaled HUD stack below vanilla bars. Leaves Forge's boss overlay alone. */
@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class BossHud extends Gui {
    static int top=16;
    static GateStatus gate;
    static long expires;
    static void receive(GateStatus packet){
        gate=packet;expires=System.nanoTime()+1800000000L;
    }
    @SubscribeEvent public static void start(RenderGameOverlayEvent.Pre event){
        if(event.getType()==RenderGameOverlayEvent.ElementType.ALL)top=16;
    }
    @SubscribeEvent public static void vanilla(RenderGameOverlayEvent.BossInfo event){
        top=Math.max(top,event.getY()+event.getIncrement()+6);
    }
    static class Theme {
        int width,height,facets;
        String fill,frame,texture;
        boolean animated;
        transient int color,edge;
        transient ResourceLocation image;
        void prepare(){
            color=0xff000000|Integer.decode(fill);
            edge=0xff000000|Integer.decode(frame);
            if(texture!=null&&!texture.isEmpty())image=new ResourceLocation(texture);
            height=Math.max(3,Math.min(10,height));
            facets=Math.min(4,Math.max(0,facets));
        }
    }
    static Map<String,Theme> themes=Collections.emptyMap();
    static final WeakHashMap<EntityLivingBase,Meter> meters=new WeakHashMap<>();
    static void init(){
        ((IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager()).registerReloadListener(r->{
            try(IResource file=r.getResource(new ResourceLocation("projecthollow","boss_bars.json"));
                Reader in=new InputStreamReader(file.getInputStream(),java.nio.charset.StandardCharsets.UTF_8)){
                Map<String,Theme> next=new com.google.gson.Gson().fromJson(in,new com.google.gson.reflect.TypeToken<Map<String,Theme>>(){}.getType());
                for(Theme theme:next.values())theme.prepare();
                themes=next;
            }catch(IOException|RuntimeException ex){
                org.apache.logging.log4j.LogManager.getLogger("Ascension").warn("Cannot load boss themes",ex);
            }
        });
    }
    static class Meter {
        float health,chip,last,time,hold;
        String name,title;
        boolean phase;
        Meter(float value){health=chip=last=value;}
        void update(float value,float now){
            float dt=Math.min(6,Math.max(0,now-time));time=now;
            if(last>value)hold=now+9;
            last=value;
            health+=(value-health)*(1-Math.exp(-dt*.45));
            chip=Math.max(health,now<hold?chip:chip-dt*.022f);
        }
    }
    @SubscribeEvent public static void draw(RenderGameOverlayEvent.Post event){
        if(event.getType()!=RenderGameOverlayEvent.ElementType.ALL)return;
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.player==null||mc.gameSettings.hideGUI)return;
        int center=event.getResolution().getScaledWidth()/2,y=top;
        if(gate!=null&&gate.dimension==mc.player.dimension&&System.nanoTime()<expires){
            int w=Math.min(center-8,Math.max(104,mc.fontRenderer.getStringWidth(gate.label)/2+6));
            drawRect(center-w,y-12,center+w,y+5,0xd008101d);
            drawRect(center-w,y-1,center+w,y+4,0xff255066);
            drawRect(center-w,y-1,center-w+Math.round(2*w*gate.progress),y+4,0xff4aebff);
            mc.fontRenderer.drawStringWithShadow(gate.label,center-mc.fontRenderer.getStringWidth(gate.label)/2,y-11,0xffbdffff);
            y+=23;
        }
        for(Entity entity:mc.world.loadedEntityList){
            boolean judge=entity instanceof Annaza;
            if(!judge&&(!(entity instanceof Raider)||!((Raider)entity).spec.boss))continue;
            if(!entity.isEntityAlive()||entity.getDistanceSq(mc.player)>48*48)continue;
            EntityLivingBase boss=(EntityLivingBase)entity;
            Theme theme=themes.get(judge?"annaza":((Raider)entity).spec.id);
            if(theme==null)continue;
            boolean second=judge?((Annaza)entity).second():((Raider)entity).second();
            float fraction=Math.min(1,boss.getHealth()/boss.getMaxHealth());
            Meter meter=meters.get(boss);
            if(meter==null)meters.put(boss,meter=new Meter(fraction));
            float now=entity.ticksExisted+event.getPartialTicks();
            meter.update(fraction,now);
            if(meter.title==null||meter.phase!=second){
                meter.phase=second;
                meter.title=boss.getName()+(second?"  II":"  I");
            }
            int w=Math.max(32,Math.min(center*2-44,theme.width)),x=center-w/2,h=theme.height;
            drawRect(x-2,y-2,x+w+2,y+h+2,0xcf08090e);
            drawRect(x-1,y-1,x+w+1,y+h+1,theme.edge);
            drawRect(x,y,x+w,y+h,0xff201620);
            drawRect(x,y,x+Math.round(w*meter.chip),y+h,0xffffddbb);
            drawRect(x,y,x+Math.round(w*meter.health),y+h,theme.color);
            drawRect(x,y,x+Math.round(w*meter.health),y+1,0x55ffffff);
            if(theme.image!=null){
                GlStateManager.color(1,1,1,1);GlStateManager.enableBlend();
                mc.getTextureManager().bindTexture(theme.image);
                drawModalRectWithCustomSizedTexture(x-3,y-3,0,0,w+6,h+6,w+6,h+6);
                GlStateManager.disableBlend();
            }
            boolean low=HollowConfig.vfxQuality==HollowConfig.Detail.LOW;
            int pulse=!low&&theme.animated?(int)(1+Math.sin(now*.15)):0;
            for(int i=0;i<(low?1:theme.facets);i++)for(int side=-1;side<=1;side+=2){
                int end=center+side*(w/2+5+4*i);
                drawRect(end-1,y+i-pulse,end+1,y+h-i+pulse,theme.edge);
            }
            mc.fontRenderer.drawStringWithShadow(meter.title,center-mc.fontRenderer.getStringWidth(meter.title)/2,y-12,theme.edge);
            GlStateManager.color(1,1,1,1);
            y+=h+18;
            if(y>event.getResolution().getScaledHeight()-70)break;
        }
    }
}
