package hollow;

import java.util.*;
import maninthehouse.epicfight.animation.*;
import maninthehouse.epicfight.animation.types.*;
import maninthehouse.epicfight.animation.types.attack.AAAnimation;
import maninthehouse.epicfight.capabilities.*;
import maninthehouse.epicfight.capabilities.item.CapabilityItem;
import maninthehouse.epicfight.capabilities.entity.player.PlayerData;
import maninthehouse.epicfight.gamedata.Animations;
import maninthehouse.epicfight.utils.math.Vec3f;
import net.minecraft.entity.player.EntityPlayer;

/** Loaded only with Epic Fight 2.2.8. The same numeric clip IDs must exist on both sides. */
public final class MoltenEpic {
    private static StaticAnimation barrage,meteor;
    public static void install(){
        for(int i=27140;i<=27144;i++)if(Animations.animationTable.containsKey(i))
            throw new IllegalStateException("Molten Fist animation ID collision "+i);
        StaticAnimation jab=new AAAnimation(27140,.05f,.10f,.20f,.35f,2.4f,new maninthehouse.epicfight.physics.ColliderOBB(.51f,.51f,.55f,0,0,0),"111313","molten/brand");
        StaticAnimation cross=new AAAnimation(27141,.05f,.15f,.25f,.4f,2.4f,new maninthehouse.epicfight.physics.ColliderOBB(.51f,.51f,.55f,0,0,0),"111213","molten/cross");
        StaticAnimation rise=new AAAnimation(27142,.05f,.25f,.35f,.55f,2.4f,new maninthehouse.epicfight.physics.ColliderOBB(.51f,.51f,.55f,0,0,0),"111313","molten/uppercut");
        barrage=new ImmovableAnimation(27143,.05f,"molten/barrage");
        meteor=new ImmovableAnimation(27144,.05f,"molten/meteor");
        score(jab,guard(0),load(1,1),hit(3,1),hit(4,1),load(6,-1),guard(9));
        score(cross,guard(0),load(2,-1),hit(4,-1),hit(5,-1),load(7,1),guard(10));
        score(rise,guard(0),key(3,30,-36,16,68,41,89),key(5,22,-12,57,57,30,105),
            key(6,2,30,98,38,18,93),key(8,-12,46,130,32,11,72),key(10,-5,31,115,30,24,72),guard(14));
        List<float[]> burst=new ArrayList<>();
        for(int i=0;i<6;i++){
            int hand=i%2==0?1:-1,t=5*i;
            burst.add(load(t,hand));burst.add(hit(t+2,hand));burst.add(hit(t+3,hand));
        }
        burst.add(guard(31));score(barrage,burst.toArray(new float[0][]));
        score(meteor,guard(0),key(4,24,-25,12,69,34,72),key(9,-8,-42,100,50,65,31),
            key(14,-18,-30,168,17,78,12),key(16,-16,-23,173,9,66,25),
            key(18,19,11,104,14,8,47),key(19,52,31,20,7,-30,31),
            key(21,56,34,16,9,-39,26),key(23,40,23,12,33,-14,51),guard(27));
        final List<StaticAnimation> combo=Collections.unmodifiableList(Arrays.asList(jab,cross,rise,Animations.FIST_DASH));
        ProviderItem.addInstance(MoltenFist.ITEM,new CapabilityItem(CapabilityItem.WeaponCategory.FIST){
            @Override public List<StaticAnimation> getAutoAttckMotion(PlayerData<?> player){return combo;}
        });
    }
    public static void cast(EntityPlayer p,boolean slam){
        Object cap=p.getCapability(ModCapabilities.CAPABILITY_ENTITY,null);
        if(cap instanceof PlayerData)((PlayerData<?>)cap).playAnimationSynchronize(slam?meteor:barrage,0);
    }
    // Time in ticks, forward pitch, twist, and upper/lower arm flexion for each side.
    private static float[] key(float... k){return k;}
    private static float[] guard(int t){return key(t,8,-11,26,88,38,82);}
    private static float[] load(int t,int s){return s>0?key(t,15,-27,4,91,44,75):key(t,12,28,42,73,5,94);}
    private static float[] hit(int t,int s){return s>0?key(t,14,31,95,7,14,98):key(t,16,-34,17,88,98,6);}
    private static void score(StaticAnimation clip,float[]... keys){
        Map<String,List<JointKeyframe>> tracks=new LinkedHashMap<>();
        for(float[] k:keys){
            float t=k[0]/20,lean=k[1],turn=-k[2],bend=Math.max(0,lean-8);
            bone(tracks,"Root",t,0,turn*.23f,0,-.025f-bend*.0037f);
            bone(tracks,"Torso",t,lean*.56f,turn*.34f,0,0);
            bone(tracks,"Chest",t,lean*.44f,turn*.43f,turn*.12f,0);
            bone(tracks,"Head",t,-lean*.86f,-turn*.76f,0,0);
            for(int s:new int[]{1,-1}){
                String side=s==1?"_R":"_L";
                bone(tracks,"Thigh"+side,t,-14-bend*.65f-s*14,-turn*.2f,s*13,0);
                bone(tracks,"Leg"+side,t,23+bend*.97f,0,0,0);
                bone(tracks,"Knee"+side,t,0,0,0,0);
                bone(tracks,"Shoulder"+side,t,0,0,0,0);
                bone(tracks,"Arm"+side,t,-k[s==1?3:5],turn*.62f-s*2,s*10,0);
                bone(tracks,"Hand"+side,t,-k[s==1?4:6],0,0,0);
                bone(tracks,"Elbow"+side,t,0,0,0,0);
                bone(tracks,"Tool"+side,t,0,0,0,0);
            }
        }
        tracks.forEach((name,frames)->clip.addSheet(name,new TransformSheet(frames)));
        clip.setTotalTime(keys[keys.length-1][0]/20f);
    }
    private static void bone(Map<String,List<JointKeyframe>> tracks,String name,float t,float x,float y,float z,float drop){
        double a=Math.PI/360;
        double i=Math.sin(x*a),j=Math.sin(y*a),k=Math.sin(z*a),u=Math.cos(x*a),v=Math.cos(y*a),w=Math.cos(z*a);
        Quaternion q=new Quaternion((float)(i*v*w-u*j*k),(float)(u*j*w+i*v*k),(float)(u*v*k-i*j*w),(float)(u*v*w+i*j*k));
        tracks.computeIfAbsent(name,b->new ArrayList<>()).add(new JointKeyframe(t,new JointTransform(new Vec3f(0,drop,0),q,new Vec3f(1,1,1))));
    }
}
