package hollow.client;

import hollow.Raider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import software.bernie.geckolib3.core.util.Color;
import software.bernie.geckolib3.renderers.geo.GeoLayerRenderer;

final class VesperLight extends GeoLayerRenderer<Raider> {
    private static final ResourceLocation MASK=new ResourceLocation("projecthollow","textures/entity/vesper_glowmask.png");
    VesperLight(LegionRender renderer){super(renderer);}
    @Override public boolean shouldCombineTextures(){return false;}
    @Override public void render(Raider r,float limb,float swing,float partial,float age,float yaw,float pitch,Color color){
        if(r.isInvisible())return;
        float u=OpenGlHelper.lastBrightnessX,v=OpenGlHelper.lastBrightnessY;
        Minecraft.getMinecraft().getTextureManager().bindTexture(MASK);
        try {
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,240,240);
            GlStateManager.disableLighting();
            float pulse=.87f+.13f*(float)Math.sin((r.ticksExisted+partial)*(r.second()?.32:.13));
            getRenderer().render(getEntityModel().getModel(getEntityModel().getModelLocation(r)),r,partial,pulse,pulse,1,1);
        } finally {
            GlStateManager.enableLighting();
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,u,v);
            Minecraft.getMinecraft().getTextureManager().bindTexture(getEntityModel().getTextureLocation(r));
        }
    }
}
