package hollow.client;

import hollow.*;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class Atmosphere {
    private float level,target;
    private int color,variant;
    float rage;
    void sky(float time){HollowSky.draw(variant,Math.min(1,level),rage,time);}
    private final Random random=new Random();

    void reset() { target=level=0; }
    void set(int state) {
        target=state/16;
        if(target>0){variant=state%16;color=EtherVariant.values()[variant].fogColor();}
    }

    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.getMinecraft();
        Entity e=mc.player;
        if(e==null || e.dimension!=0) { reset(); return; }
        if(mc.isGamePaused()) return;
        level+=Math.max(-.06f,Math.min(.06f,target-level));
        if(level<=0) return;
        double amount=HollowConfig.particles*level*.45;
        for(int i=0;i<(int)(amount+random.nextDouble());i++) {
            mc.world.spawnParticle(EnumParticleTypes.SPELL_MOB,e.posX+random.nextGaussian()*5,
                e.posY+1+random.nextGaussian()*2,e.posZ+random.nextGaussian()*5,((color>>16)&255)/255.,((color>>8)&255)/255.,(color&255)/255.);
        }
    }

    @SubscribeEvent public void color(EntityViewRenderEvent.FogColors e) {
        float f=level*HollowConfig.atmosphere*.0038f;
        if(f<=0) return;
        e.setRed(e.getRed()*(1-f)+f*(color>>16&255)/255f);
        e.setGreen(e.getGreen()*(1-f)+f*(color>>8&255)/255f);
        e.setBlue(e.getBlue()*(1-f)+f*(color&255)/255f);
    }

    @SubscribeEvent public void fog(EntityViewRenderEvent.RenderFogEvent e) {
        float f=level*HollowConfig.atmosphere*.003f;
        if(f<=0 || e.getFogMode()!=0 || e.getState().getMaterial().isLiquid()
            || Minecraft.getMinecraft().player.isPotionActive(net.minecraft.init.MobEffects.BLINDNESS)) return;
        float far=e.getFarPlaneDistance();
        GlStateManager.setFogStart(far*Math.max(.08f,.75f-1.3f*f));
        GlStateManager.setFogEnd(far*(1-.55f*f));
    }
}
