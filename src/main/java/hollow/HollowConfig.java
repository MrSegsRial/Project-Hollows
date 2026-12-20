package hollow;

import net.minecraftforge.common.config.Config;

@Config(modid = "projecthollow")
public class HollowConfig {
    public enum Detail {
        LOW(16,4), HIGH(48,12), ULTRA(96,24);
        public final int segments,sparks;
        Detail(int segments,int sparks){this.segments=segments;this.sparks=sparks;}
    }
    @Config.Comment("Client procedural VFX only. Currently used by /phvfx.")
    public static Detail vfxQuality=Detail.HIGH;
    @Config.Comment("Allow custom GLSL in new VFX passes. Disable when using shader packs.")
    public static boolean vfxShaders=true;
    @Config.Comment("Maximum segments per diagnostic strip. The preset may use fewer.")
    @Config.RangeInt(min=8,max=256) public static int vfxSegments=96;
    @Config.Comment("Maximum procedural spark points per diagnostic frame. Zero disables.")
    @Config.RangeInt(min=0,max=256) public static int vfxParticles=24;
    public static boolean defenseHud=true;
    @Config.RangeInt(min=1,max=512) public static int palaceColumns=96;
    @Config.RangeInt(min=1,max=10000000) public static int palaceRarity=100000;
    @Config.RangeDouble(min=1,max=100000) public static double judgeHealth=1200;
    @Config.RangeDouble(min=.1,max=40) public static double judgeWalk=3,judgePursuit=6,judgeSprint=12,judgeRageSpeed=1.5,judgeRageAttack=2;
    @Config.RangeDouble(min=0,max=1) public static double judgeDefense=.25,judgeRageDefense=.6,judgeResistance=.8;
    @Config.RangeInt(min=4,max=96) public static int judgeDetect=28,judgeLeash=40;
    @Config.RangeInt(min=0,max=1000) public static int judgeProjectile=16,judgePillar=24,judgeWave=18,judgeBurnSeconds=2;
    @Config.RangeInt(min=0,max=100) public static int guardChance=16;
    @Config.RangeInt(min=40,max=1200) public static int guardCooldown=120;
    @Config.RangeInt(min=1,max=128) public static int huntRange=32,huntInterval=10;
    @Config.RangeInt(min=1,max=20) public static int parryWindow=3,failedCooldown=12,successRecovery=3;
    @Config.RangeInt(min=10,max=180) public static int parryArc=120;
    @Config.RangeInt(min=1,max=400) public static int dischargeTicks=45;
    @Config.RangeInt(min=2,max=16) public static int waveRadius=7;
    @Config.RangeInt(min=1,max=12000) public static int dilationCooldown=80,dilationTicks=40;
    @Config.RangeDouble(min=1,max=256) public static double dilationRadius=100;
    @Config.RangeDouble(min=.01,max=1) public static double dilationRate=.15;
    @Config.RangeDouble(min=.1,max=12) public static double dashDistance=4;
    @Config.RangeDouble(min=1,max=60) public static double dashSpeed=20;
    @Config.RangeInt(min=1,max=1200) public static int dashCooldown=10,dashProtection=4;
    @Config.RangeInt(min=1,max=1200) public static int corruptionInterval=40;
    @Config.RangeInt(min=0,max=4096) public static int globalAttempts=32;
    @Config.RangeInt(min=1,max=512) public static int hollowAttempts=4;
    @Config.RangeInt(min=0,max=1000) public static int orePermille=35, formationPermille=18;
    @Config.RangeInt(min=0,max=100) public static int depthMin=15, depthMax=20, atmosphere=55, particles=3;
    public static String[] exclusions={"minecraft:bedrock","minecraft:command_block","minecraft:barrier"};
    public static int[] chancePercent={65,75,24,32,60,40,75,24,100};
    public static int[] reward={2,3,5,4,2,4,1,12,8};
    public static int[] milliEpcPerSecond={2,3,4,3,2,4,1,25,40};
    @Config.RangeInt(min=1,max=1200) public static int cooldownTicks=100;
    @Config.RangeInt(min=1,max=512) public static int fissureSpacing=48;
    @Config.RangeInt(min=0,max=2048) public static int maxFissures=256;
    @Config.RangeInt(min=1,max=100) public static int generationAttempts=8;
    @Config.RangeInt(min=8,max=128) public static int fractureDistance=80;
    @Config.RangeInt(min=1,max=200) public static int intervalTicks = 20;
    @Config.RangeInt(min=0) public static int passivePerSecond = 10;
    @Config.RangeInt(min=100) public static int zenlessLimit = 1000000;
    @Config.RangeInt(min=0) public static int depletion = 0;
    @Config.RangeInt(min=1,max=3600) public static int collapseSeconds = 30;
    @Config.RangeInt(min=8,max=96) public static int segments = 48;
    @Config.RangeInt(min=32,max=512) public static int visibility = 192;
    @Config.RangeInt(min=1,max=10000) public static int minLimitRadius = 200;
    @Config.RangeInt(min=1,max=10000) public static int maxLimitRadius = 1000;
    public static int[] expandedChance={25,25,25,25,25,25,25,25,25,60,60,60,60,60,60,80,80,80,80,80,80,40,40,40,40,40,75,75,75,75,75,40,40,40,40,40,40,25,25,25,25,25,25,25,25,15,15,15,15,15,15,15,14};
    public static int[] expandedReward={5,5,5,5,5,5,5,5,5,2,2,2,2,2,2,1,1,1,1,1,1,4,4,4,4,4,1,1,1,1,1,4,4,4,4,4,4,5,5,5,5,5,5,5,5,9,9,9,9,9,9,9,1};
    public static int[] expandedRate={4,4,4,4,4,4,4,4,4,2,2,2,2,2,2,1,1,1,1,1,1,4,4,4,4,4,1,1,1,1,1,4,4,4,4,4,4,4,4,4,4,4,4,4,4,8,8,8,8,8,8,8,1};
    @Config.RangeInt(min=1,max=1200) public static int localInterval=10;
    @Config.RangeInt(min=0,max=2048) public static int localBudget=64;
    @Config.RangeInt(min=1,max=8) public static int localRadius=2;
    @Config.RangeInt(min=0,max=1000) public static int mineralBonusPermille=40;
    @Config.RangeInt(min=0,max=1024) public static int growthBudget=48;
    @Config.RangeInt(min=0,max=64) public static int anchorsPerChunk=5;
    @Config.RangeInt(min=1,max=15) public static int maxHeight=15;
    @Config.RangeInt(min=1,max=6) public static int maxWidth=6;
    @Config.RangeInt(min=16,max=192) public static int crystalDistance=112;
    @Config.RangeInt(min=1,max=3) public static int crystalDetail=3;
    public static int[] crystalMinSeconds={0,300,1200,3600,10800};
    public static int[] growthSeconds={45,115,260,550};
    public static int[] potentialWeights={15,40,28,13,4};
    public static int[] stageReward={8,15,40,95,210};
    public static int[] stageRate={12,40,60,80,100};

    public static int[] ascHealth={40,50,35,155,25,40,55,35,150,30,50,60,40,165,30,45,55,40,170,30};
    public static int[] ascBasic={6,7,8,14,5,6,7,8,14,5,6,7,8,14,5,6,7,8,14,5};
    public static int[] ascSpecial={10,12,14,24,8,10,12,14,24,8,10,12,14,24,8,10,12,14,24,8};
    public static double[] ascSpeed={5,7,8,9,9,5,7,8,9,9,5,7,8,9,9,5,7,8,9,9};
    @Config.RangeInt(min=20,max=1200) public static int signatureCooldown=110;
    @Config.RangeInt(min=4,max=32) public static int signatureRange=14;
    public static int[] health={40,50,35,160,25,35,45,30,130,25};
    public static int[] basicDamage={6,7,8,14,5,6,7,9,12,5};
    public static int[] specialDamage={10,12,14,24,8,12,14,16,26,10};
    public static double[] walkSpeed={1.8,2.4,2.4,1.5,1.6,1.8,2.4,2.4,1.5,1.6};
    public static double[] heavyPursuit={2.8,3};
    public static double[] heavySprint={7,6.5};
    public static double[] speed={4.5,7,8,9,9,5,7.5,9,8,10};
    public static double armorScale=.5,bodyScale=1,coreScale=2,cameraShake=.32;
    public static int radianceDamage=9,radianceRange=16,radianceCooldown=160;
    public static int toleranceMin=90,toleranceMax=220,effectTicks=60;
    public static double exposure=1,playerThreshold=.65;
    public static String[] protectedEntities={"minecraft:armor_stand","minecraft:ender_dragon","minecraft:wither"};
    public static String[] mappings={"minecraft:villager=0","minecraft:zombie=0","minecraft:husk=0","minecraft:skeleton=0",
        "minecraft:cow=1","minecraft:pig=1","minecraft:sheep=1","minecraft:mooshroom=1","minecraft:donkey=1",
        "minecraft:wolf=2","minecraft:ocelot=2","minecraft:rabbit=2","minecraft:horse=2",
        "minecraft:polar_bear=3","minecraft:villager_golem=3","minecraft:chicken=4","minecraft:parrot=4"};
    public static int populationLimit=96,spawnBudget=12,firstDelay=20,spawnSeconds=75;
    public static int[] deathLoss={250,300,400,1200,180};
    public static String[] blockedMods={"projecthollow"};
    public static int universalChance=15,universalReward=4,universalRate=3;
}
