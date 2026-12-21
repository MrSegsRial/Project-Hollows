package hollow.client;

import hollow.*;
import hollow.client.vfx.LegionFx;
import hollow.client.vfx.LegionFx.*;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class FurnaceEffects implements LegionFx.Pose {
    static Cue effect(String shape,int start,int end,double size,int color){
        Cue c=new Cue();c.kind=shape;c.start=start;c.end=end;c.radius=size;c.rgb=color;c.lock=-1;c.node="fire";return c;
    }
    private static final Cue[] METEOR={
        effect("seal",0,20,1,0xff450b),effect("guard",0,20,.65,0xff2900),
        effect("charge",0,20,.55,0xffc347),effect("helix",0,20,.7,0xff3e06),
        effect("ring",20,27,1,0xff5706),effect("shards",20,27,2.4,0xffb929)
    };
    private static final Cue[] FISTS={
        effect("lance",0,5,.21,0xff4314),effect("charge",0,5,.14,0xffd275)
    };
    private final V mark;
    private final Vec3d origin,dir;
    private final int side;
    private FurnaceEffects(EntityPlayer p,NBTTagCompound fx,float partial,double age){
        mark=new V(fx.getDouble("X"),fx.getDouble("Y"),fx.getDouble("Z"));
        origin=p.getPositionEyes(partial);dir=p.getLook(partial);
        side=((int)age/5)%2==0?1:-1;
    }
    public V target(int t){return mark;}
    public V ground(V v){return mark;}
    public V at(String node,double t){return meteor?mark.plus(0,9*(1-t*t/400.),0):projectile(t);}
    private boolean meteor;
    public V projectile(double t){
        double f=Math.min(1,t/5),distance=1.2+f*2.7,off=side*(1-f)*.54;
        return new V(origin.x+dir.x*distance+dir.z*off,origin.y+dir.y*distance-.24,origin.z+dir.z*distance-dir.x*off);
    }
    @SubscribeEvent public static void draw(RenderWorldLastEvent e){
        Minecraft mc=Minecraft.getMinecraft();
        Entity view=mc.getRenderViewEntity();
        if(view==null||mc.world==null)return;
        float f=e.getPartialTicks();
        for(EntityPlayer p:mc.world.playerEntities){
            if(p.getHeldItemMainhand().getItem()!=MoltenFist.ITEM||p.getDistanceSq(view)>4096)continue;
            V camera=new V(view.lastTickPosX+(view.posX-view.lastTickPosX)*f,
                view.lastTickPosY+(view.posY-view.lastTickPosY)*f,view.lastTickPosZ+(view.posZ-view.lastTickPosZ)*f);
            if(net.minecraftforge.fml.common.Loader.isModLoaded("epicfight")&&(view!=p||mc.gameSettings.thirdPersonView!=0))
                KnuckleTrace.draw(p,f,camera);
            NBTTagCompound fx=p.getHeldItemMainhand().getSubCompound("MoltenCast");
            if(fx==null||fx.getInteger("Owner")!=p.getEntityId())continue;
            double t=mc.world.getTotalWorldTime()-fx.getLong("Start")+f;
            if(t<0||t>=30)continue;
            FurnaceEffects pose=new FurnaceEffects(p,fx,f,t);
            pose.meteor=fx.getBoolean("Meteor");
            METEOR[0].radius=METEOR[4].radius=3+Math.min(100,Math.max(0,fx.getInteger("Power")))*.02;
            LegionRender.pass.draw(LegionRender.shader,HollowConfig.vfxShaders,HollowConfig.vfxQuality.ordinal(),
                pose.meteor?METEOR:FISTS,pose.meteor?t:t%5,pose,camera);
        }
    }
}
