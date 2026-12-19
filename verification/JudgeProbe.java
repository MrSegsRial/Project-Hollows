package hollow;
import java.util.*;
import net.minecraft.world.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.init.*;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.FakePlayer;

public class JudgeProbe {
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);System.out.println("CHECK "+s);}
 static class Dummy extends FakePlayer{
    Dummy(WorldServer w){super(w,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"Fencer"));setHealth(20);}
    public boolean isEntityInvulnerable(DamageSource s){return false;}
    public boolean attackEntityFrom(DamageSource src,float amount){
        net.minecraftforge.event.entity.living.LivingAttackEvent hit=new net.minecraftforge.event.entity.living.LivingAttackEvent(this,src,amount);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(hit);
        if(hit.isCanceled())return false;
        damageEntity(src,amount);return true;
    }
 }
 public static void run(WorldServer w)throws Exception{
    HollowManager m=HollowManager.get(w);BlockPos p=new BlockPos(0,5,0);
    for(int i=-5;i<=5;i++)for(int j=-5;j<=5;j++)w.getChunk(i,j);
    for(int x=-61;x<=61;x++)for(int z=-61;z<=61;z++){
        w.setBlockState(new BlockPos(x,3,z),Blocks.GRASS.getDefaultState(),18);
        for(int y=4;y<10;y++)w.setBlockState(new BlockPos(x,y,z),Blocks.AIR.getDefaultState(),18);
    }
    Sanctuary s=Sanctuary.start(m,p);
    for(int i=0;i<190;i++)s.tick(m);
    System.out.println("CHECK progress "+s);
    s=Sanctuary.load(s.save());m.palaces.put(s.hollow,s);
    for(int i=0;i<180;i++)s.tick(m);
    System.out.println("CHECK final "+s);
    check(s.spawned&&m.all.size()==1,"resumed single sanctuary");
    Annaza e=(Annaza)w.getEntityFromUuid(s.boss);
    check(e!=null&&Population.offset(m.all.get(s.hollow))==-1,"exclusive owner");
    check(e.getMaxHealth()==1200&&e.getHealth()==1200,"1200 HP");
    for(double speed:new double[]{3,6,12}){
        e.setPosition(.5,5,.5);
        java.lang.reflect.Field v=Annaza.class.getDeclaredField("velocity");v.setAccessible(true);v.set(e,speed);
        for(int n=0;n<20;n++)e.travel(0,0,0);
        System.out.println("CHECK z="+e.posZ);
        check(Math.abs(e.posZ-.5-speed)<.001,"travel "+speed);
    }
    e.setPosition(.5,5,.5);e.setNoAI(false);
    Dummy player=new Dummy(w);
    player.connection=new net.minecraft.network.NetHandlerPlayServer(w.getMinecraftServer(),new net.minecraft.network.NetworkManager(net.minecraft.network.EnumPacketDirection.SERVERBOUND),player){@Override public void sendPacket(net.minecraft.network.Packet<?> packet){}};
    player.setHeldItem(EnumHand.MAIN_HAND,new ItemStack(Items.DIAMOND_SWORD));
    for(Item i:new Item[]{Items.DIAMOND_HELMET,Items.DIAMOND_CHESTPLATE,Items.DIAMOND_LEGGINGS,Items.DIAMOND_BOOTS}){
        ItemStack item=new ItemStack(i);item.addEnchantment(Enchantments.PROTECTION,4);
        player.setItemStackToSlot(((ItemArmor)i).armorType,item);
    }
    w.playerEntities.add(player);
    e.setAttackTarget(player);
    player.setLocationAndAngles(.5,5,2.6,180,0);
    e.escalate();
    e.plan.age=41;e.updateAITasks();
    check(e.second()&&e.currentPhase().damageTaken>.75,"phase change");
    NBTTagCompound n=new NBTTagCompound();e.writeEntityToNBT(n);Annaza copy=new Annaza(w);copy.readEntityFromNBT(n);
    check(copy.second()&&copy.owner.equals(e.owner),"phase NBT");
    for(int i=0;i<4;i++){
        int hit=35+11*i;
        e.setPosition(.5,5,.5);player.setPosition(.5,5,2.6);
        if(i==0)e.play(Annaza.FINAL);
        e.plan.age=hit-1;Parry.states.remove(player);Parry.begin(player);
        e.updateAITasks();
        System.out.println("CHECK bind "+hit+" "+e.pose()+" "+player.getHealth());
    }
    Parry.states.remove(player);
    for(int j=0;j<2;j++){
        e.setPosition(.5,5,.5);player.setPosition(.5,5,3.1);
        e.play("twin_crimson");e.plan.age=33;
        Dash d=new Dash();d.active=d.moved=true;d.age=j==0?1:6;Dash.states.put(player,d);
        e.updateAITasks();
        System.out.println("CHECK fatal "+j+" "+player.getHealth()+" pos "+e.posZ+" perfect "+d.perfect);
    }
    w.playerEntities.remove(player);
 }
}
