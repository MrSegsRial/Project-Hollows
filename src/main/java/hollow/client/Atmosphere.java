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
    float rage;boolean palace,angry;
    void sky(float time){HollowSky.draw(variant,Math.min(1,level),rage,time);}
    private final Random random=new Random();

    void reset() { target=level=rage=0;angry=palace=false; }
    void set(int state) {
        target=(state%64)/16;
        palace=state>=64;angry=state>=128;
        if(target>0){variant=state%16;color=EtherVariant.values()[variant].fogColor();}
    }

    @SubscribeEvent public void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END) return;
        Minecraft mc=Minecraft.getMinecraft();
        Entity e=mc.player;
        if(e==null || e.dimension!=0) { reset(); return; }
        if(mc.isGamePaused()) return;
        rage+=Math.max(-.05f,Math.min(.05f,(angry?1:0)-rage));
        level+=Math.max(-.06f,Math.min(.06f,target-level));
        if(level<=0) return;
        double amount=HollowConfig.particles*level*.45;
        for(int i=0;i<(int)(amount+random.nextDouble());i++) {
            if(palace){
                double x=e.posX+random.nextGaussian()*5,y=e.posY+random.nextDouble()*5,z=e.posZ+random.nextGaussian()*5;
                if(random.nextFloat()<.15+.42*rage)mc.world.spawnParticle(EnumParticleTypes.REDSTONE,x,y,z,.95,.025,.04);
                else mc.world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL,x,y,z,0,.025+.06*rage,0);
                continue;
            }
            mc.world.spawnParticle(EnumParticleTypes.SPELL_MOB,e.posX+random.nextGaussian()*5,
                e.posY+1+random.nextGaussian()*2,e.posZ+random.nextGaussian()*5,((color>>16)&255)/255.,((color>>8)&255)/255.,(color&255)/255.);
        }
    }

    @SubscribeEvent public void color(EntityViewRenderEvent.FogColors e) {
        float f=level*HollowConfig.atmosphere*.0038f;
        if(f<=0) return;
        if(palace)f=Math.min(.82f,f*2+.11f*rage);
        e.setRed(e.getRed()*(1-f)+f*((color>>16&255)/255f+.22f*rage));
        e.setGreen(e.getGreen()*(1-f)+f*(color>>8&255)/255f);
        e.setBlue(e.getBlue()*(1-f)+f*(color&255)/255f);
    }

    @SubscribeEvent public void fog(EntityViewRenderEvent.RenderFogEvent e) {
        float f=level*HollowConfig.atmosphere*.003f;
        if(f<=0 || e.getFogMode()!=0 || e.getState().getMaterial().isLiquid()
            || Minecraft.getMinecraft().player.isPotionActive(net.minecraft.init.MobEffects.BLINDNESS)) return;
        float far=e.getFarPlaneDistance()*(palace?.91f-.12f*rage:1);
        GlStateManager.setFogStart(far*Math.max(.08f,.75f-1.3f*f));
        GlStateManager.setFogEnd(far*(1-.55f*f));
    }
}
