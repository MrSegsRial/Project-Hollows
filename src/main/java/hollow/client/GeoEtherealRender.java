package hollow.client;

import hollow.GeoEthereal;
import hollow.Prism;
import hollow.client.vfx.AdditivePass;
import hollow.client.vfx.DynamicStrip;
import javax.vecmath.Point3f;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import software.bernie.geckolib3.geo.render.built.GeoBone;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;
import static org.lwjgl.opengl.GL11.*;

class GeoEtherealRender<T extends GeoEthereal> extends GeoEntityRenderer<T> {
    static void install(){
        RenderingRegistry.registerEntityRenderingHandler(Prism.class,PrismRender::new);
    }

    private static final class Model<E extends GeoEthereal> extends AnimatedGeoModel<E> {
        final ResourceLocation geometry,texture,animations;
        Model(String id){
            geometry=new ResourceLocation("projecthollow","geo/"+id+".geo.json");
            texture=new ResourceLocation("projecthollow","textures/entity/"+id+".png");
            animations=new ResourceLocation("projecthollow","animations/"+id+".animation.json");
        }
        public ResourceLocation getModelLocation(E entity){return geometry;}
        public ResourceLocation getTextureLocation(E entity){return texture;}
        public ResourceLocation getAnimationFileLocation(E entity){return animations;}
    }

    protected final Point3f weapon=new Point3f(),core=new Point3f(),element=new Point3f();

    GeoEtherealRender(RenderManager manager,String id){
        super(manager,new Model<T>(id));
    }

    @Override public void renderEarly(T entity,float partial,float r,float g,float b,float a){
        super.renderEarly(entity,partial,r,g,b,a);
        weapon.x=core.x=element.x=Float.NaN;
    }

    @Override public void renderRecursively(BufferBuilder buffer,GeoBone bone,float r,float g,float b,float a){
        if(!bone.isHidden()){
            switch(bone.getName()){
                case "socket_weapon": capture(weapon,bone); break;
                case "socket_core": capture(core,bone); break;
                case "socket_element": capture(element,bone); break;
            }
        }
        super.renderRecursively(buffer,bone,r,g,b,a);
    }

    // The parent transform is already on GeckoLib's stack. Local rotation/scale fix the pivot.
    private void capture(Point3f out,GeoBone bone){
        out.set((bone.rotationPointX-bone.getPositionX())/16,
                (bone.rotationPointY+bone.getPositionY())/16,
                (bone.rotationPointZ+bone.getPositionZ())/16);
        MATRIX_STACK.getModelMatrix().transform(out);
    }

    private static final class PrismRender extends GeoEtherealRender<Prism> {
        private float radius;
        private final DynamicStrip.Station ring=f->{
            double angle=f*Math.PI*2;
            double x=Math.cos(angle),y=Math.sin(angle);
            glColor4f(.2f,1,1,.95f);
            glVertex3d(radius*x,radius*y,0);
            glColor4f(.4f,.25f,1,0);
            glVertex3d((radius+.09)*x,(radius+.09)*y,0);
        };
        private final AdditivePass.Draw glow=program->{
            glTranslatef(element.x,element.y,element.z);
            DynamicStrip.draw(24,ring);
        };

        PrismRender(RenderManager manager){super(manager,Prism.ASSET);}

        @Override public void renderAfter(Prism entity,float partial,float r,float g,float b,float a){
            super.renderAfter(entity,partial,r,g,b,a);
            if(Float.isNaN(element.x) || entity.isInvisible())return;
            float age=entity.actionAge()+partial;
            radius=.09f;
            if(entity.action()==GeoEthereal.Pose.ATTACK && age>=10 && age<15)
                radius+=.055f*(age-10);
            AdditivePass.draw(null,false,glow);
        }
    }
}
