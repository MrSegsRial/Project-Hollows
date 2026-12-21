package hollow.client;

import hollow.HollowConfig;
import hollow.MoltenFist;
import hollow.client.vfx.LegionFx;
import hollow.client.vfx.LegionFx.V;
import maninthehouse.epicfight.animation.*;
import maninthehouse.epicfight.animation.types.StaticAnimation;
import maninthehouse.epicfight.capabilities.ModCapabilities;
import maninthehouse.epicfight.capabilities.entity.player.PlayerData;
import maninthehouse.epicfight.client.model.ClientModels;
import maninthehouse.epicfight.model.Armature;
import maninthehouse.epicfight.utils.math.VisibleMatrix4f;
import net.minecraft.entity.player.EntityPlayer;

/** Reconstruct hand positions in the same joint order as Epic Fight's server collider. */
final class KnuckleTrace implements LegionFx.Pose {
    private static final String[][] CHAIN={
        {"Root","Torso","Chest","Shoulder_R","Arm_R","Hand_R","Tool_R"},
        {"Root","Torso","Chest","Shoulder_L","Arm_L","Hand_L","Tool_L"}
    };
    private static final LegionFx.Cue[] SCORE={
        FurnaceEffects.effect("trail",0,40,1,0xff3406),
        FurnaceEffects.effect("charge",0,40,.12,0xff8b22)
    };
    private final V[] centers=new V[9];
    private final double age,width;
    private KnuckleTrace(PlayerData<?> data,StaticAnimation clip,double age,int hand,float partial,double heat){
        this.age=age;
        width=.085+.07*heat;
        Armature rig=data.getEntityModel(ClientModels.LOGICAL_CLIENT).getArmature();
        VisibleMatrix4f world=data.getModelMatrix(partial);
        String[] names=CHAIN[hand];
        Joint[] joints=new Joint[names.length];
        for(int j=0;j<names.length;j++)joints[j]=rig.findJointByName(names[j]);
        for(int i=0;i<centers.length;i++){
            Pose pose=clip.getPoseByTime(data,(float)Math.max(0,age-i*.5)/20);
            VisibleMatrix4f m=new VisibleMatrix4f(world);
            for(Joint joint:joints){
                VisibleMatrix4f offset=pose.getTransformByName(joint.getName()).toTransformMatrix();
                VisibleMatrix4f.mul(joint.getLocalTrasnform(),offset,offset);
                VisibleMatrix4f.mul(m,offset,m);
            }
            centers[i]=new V(-m.m30,m.m31,-m.m32);
        }
    }
    public V at(String name,double tick){
        double n=Math.min(7.999,Math.max(0,2*(age-tick)));
        int i=(int)n;
        V a=centers[i],b=centers[i+1];
        double f=n-i;
        return a.plus((b.x-a.x)*f,(b.y-a.y)*f+("socket_weapon".equals(name)?-width:width),(b.z-a.z)*f);
    }
    public V target(int t){return centers[0];}
    public V projectile(double t){return centers[0];}
    public V ground(V p){return p;}
    static void draw(EntityPlayer p,float f,V camera){
        Object cap=p.getCapability(ModCapabilities.CAPABILITY_ENTITY,null);
        if(!(cap instanceof PlayerData))return;
        PlayerData<?> data=(PlayerData<?>)cap;
        AnimationPlayer player=data.getClientAnimator().getPlayer();
        if(!(player.getPlay() instanceof StaticAnimation))return;
        StaticAnimation clip=(StaticAnimation)player.getPlay();
        int id=clip.getId();
        if(id<27140||id>27144)return;
        double age=20*(player.getPrevElapsedTime()*(1-f)+player.getElapsedTime()*f);
        int hand=id==27141?1:id==27143?((int)age/5)%2:0;
        double heat=MoltenFist.heat(p.getHeldItemMainhand(),p.world.getTotalWorldTime())*.01;
        SCORE[1].radius=.085+.065*heat;
        LegionRender.pass.draw(LegionRender.shader,HollowConfig.vfxShaders,HollowConfig.vfxQuality.ordinal(),
            SCORE,age,new KnuckleTrace(data,clip,age,hand,f,heat),camera);
    }
}
