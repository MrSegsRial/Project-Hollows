package hollow.client;
import hollow.*;
import hollow.client.vfx.*;
import hollow.client.vfx.LegionFx.V;
import java.util.*;
import java.io.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.resources.*;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import software.bernie.geckolib3.model.AnimatedGeoModel;
import software.bernie.geckolib3.renderers.geo.GeoEntityRenderer;

final class LegionRender extends GeoEntityRenderer<Raider> implements LegionFx.Pose {
    static final VfxProgram shader=new VfxProgram("legion");
    static final LegionPass pass=new LegionPass();
    static Map<String,LegionFx.Cue[]> scores;
    static class Model extends AnimatedGeoModel<Raider>{
        final ResourceLocation geo,skin,anim;
        Model(String id){
            geo=new ResourceLocation("projecthollow","geo/"+id+".geo.json");
            skin=new ResourceLocation("projecthollow","textures/entity/"+id+".png");
            anim=new ResourceLocation("projecthollow","animations/"+id+".animation.json");
        }
        public ResourceLocation getModelLocation(Raider r){return geo;}
        public ResourceLocation getTextureLocation(Raider r){return skin;}
        public ResourceLocation getAnimationFileLocation(Raider r){return anim;}
    }
    private Raider actor;
    private V origin;
    final Map<String,LegionFx.Cue[]> actions=new HashMap<>();
    LegionRender(RenderManager m,Roster r){
        super(m,new Model(r.id));
        if(r.type==Vesper.class)addLayer(new VesperLight(this));
        for(String k:r.clips.keySet())actions.put(k,scores.get(r.id+"/"+k));
    }
    static void install(){
        IReloadableResourceManager rm=(IReloadableResourceManager)Minecraft.getMinecraft().getResourceManager();
        rm.registerReloadListener(shader);
        scores=new com.google.gson.Gson().fromJson(new InputStreamReader(LegionRender.class.getResourceAsStream("/assets/projecthollow/legion_fx.json")),
            new com.google.gson.reflect.TypeToken<Map<String,LegionFx.Cue[]>>(){}.getType());
        for(Roster r:Roster.all)RenderingRegistry.registerEntityRenderingHandler(r.type,m->new LegionRender(m,r));
    }
    public void doRender(Raider r,double x,double y,double z,float yaw,float partial){
        super.doRender(r,x,y,z,yaw,partial);
        LegionFx.Cue[] cues=actions.get(r.action());
        if(cues==null)return;
        actor=r;
        origin=new V(r.lastTickPosX+(r.posX-r.lastTickPosX)*partial,r.lastTickPosY+(r.posY-r.lastTickPosY)*partial,r.lastTickPosZ+(r.posZ-r.lastTickPosZ)*partial);
        try{pass.draw(shader,HollowConfig.vfxShaders,HollowConfig.vfxQuality.ordinal(),cues,r.age()+partial,this,origin.plus(-x,-y,-z));}
        finally{actor=null;}
    }
    public V at(String node,double t){
        Vec3d v=actor.socket(node,t);
        return origin.plus(v.x,v.y,v.z);
    }
    public V ground(V p){return new V(p.x,origin.y,p.z);}
    public V target(int t){return new V(actor.target().getX()+.5,origin.y,actor.target().getZ()+.5);}
    public V projectile(double t){
        V p=at("socket_weapon",actor.clip().event("release")),q=target(0);
        double f=Math.max(0,t-actor.clip().event("release"))*1.5/Math.max(.1,Math.hypot(q.x-p.x,q.z-p.z));
        return p.plus((q.x-p.x)*f,(q.y+1-p.y)*f,(q.z-p.z)*f);
    }
}
