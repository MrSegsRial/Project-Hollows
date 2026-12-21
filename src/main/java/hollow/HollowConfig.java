package hollow;

import net.minecraftforge.common.config.Config;

@Config(modid = "projecthollow")
public class HollowConfig {
    public enum Detail {
        LOW(16,4), HIGH(48,12), ULTRA(96,24);
        public final int segments,sparks;
        Detail(int segments,int sparks){this.segments=segments;this.sparks=sparks;}
    }
    @Config.Comment("Client procedural Crimson effects. LOW, HIGH or ULTRA.")
    public static Detail vfxQuality=Detail.HIGH;
    @Config.Comment("Allow custom GLSL in new VFX passes. Disable when using shader packs.")
    public static boolean vfxShaders=true;
    @Config.Comment("Maximum segments per strip. The preset may use fewer.")
    @Config.RangeInt(min=8,max=256) public static int vfxSegments=96;
    @Config.Comment("Maximum procedural spark points per frame. Zero disables.")
    @Config.RangeInt(min=0,max=256) public static int vfxParticles=24;
    public static boolean defenseHud=true;
    @Config.RangeInt(min=1,max=512) public static int palaceColumns=96;
    @Config.RangeInt(min=1,max=10000000) public static int palaceRarity=100000;
    @Config.RangeDouble(min=1,max=100000) public static double judgeHealth=1200;
    @Config.RangeDouble(min=.1,max=40) public static double judgeWalk=3,judgePursuit=6,judgeSprint=12,judgeRageSpeed=1.5,judgeRageAttack=2;
    @Config.RangeDouble(min=0,max=1) public static double judgeDefense=.25,judgeRageDefense=.6,judgeResistance=.8;
    @Config.RangeInt(min=4,max=96) public static int judgeDetect=28,judgeLeash=40;
    @Config.RangeInt(min=0,max=1000) public static int judgeProjectile=16,judgePillar=24,judgeWave=18,judgeBurnSeconds=2;
    @Config.RangeInt(min=1,max=128) public static int huntRange=32,huntInterval=10;
    @Config.RangeInt(min=1,max=20) public static int parryWindow=3,failedCooldown=12,successRecovery=3;
    @Config.RangeInt(min=10,max=180) public static int parryArc=120;
    @Config.RangeInt(min=1,max=12000) public static int dilationCooldown=80,dilationTicks=40;
    @Config.RangeDouble(min=1,max=256) public static double dilationRadius=100;
    @Config.RangeDouble(min=.01,max=1) public static double dilationRate=.15;
    @Config.RangeDouble(min=.1,max=12) public static double dashDistance=4;
    @Config.RangeDouble(min=1,max=60) public static double dashSpeed=20;
    @Config.RangeInt(min=1,max=1200) public static int dashCooldown=10,dashProtection=4;
    public static boolean allowSummons=true;
    @Config.RangeInt(min=0,max=8) public static int summonLimit=2;
    @Config.RangeInt(min=8,max=256) public static int buildColumns=64;
    @Config.RangeInt(min=30,max=86400) public static int idleSeconds=300;
    @Config.RangeInt(min=32,max=512) public static int gateHudRadius=160;
    @Config.RangeInt(min=0,max=4096) public static int gateAnnouncementRadius=512;
    @Config.RangeInt(min=0,max=8) public static int extraThreat=2;
    public static int dungeonDimension=88;
    @Config.RangeInt(min=1,max=100000) public static int gateFrequency=160;
    @Config.RangeInt(min=1,max=12) public static int baseThreat=2,rankThreat=2,lootBase=1;
}
