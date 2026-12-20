package hollow;

import java.util.*;
import java.io.*;
import java.nio.file.*;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.*;
import net.minecraft.entity.player.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class PlayerStats {
    static Attributes.Rules rules;
    private static final Map<EntityPlayerMP,PlayerStats> states=new WeakHashMap<>();
    private static final UUID HP=id("health"), ARMOR=id("armor"), WALK=id("walk"), ATTACK=id("attack");
    private static UUID id(String key){return UUID.nameUUIDFromBytes(("ascension:"+key).getBytes(java.nio.charset.StandardCharsets.UTF_8));}
    private final Attributes stats=new Attributes(rules);
    private long sent=-1;
    private double equipment=Double.NaN,capacity,reserve;
    private boolean sync,gearDirty;
    static void configure(Configuration cfg){
        Path file=cfg.getConfigFile().toPath().resolveSibling("ascension-attributes.json");
        try(InputStream in=PlayerStats.class.getResourceAsStream("/ascension/attributes.json")){
            if(!Files.exists(file))Files.copy(in,file);
            try(Reader reader=Files.newBufferedReader(file)){rules=new Attributes.Rules(reader);}
            try(Reader reader=new InputStreamReader(PlayerStats.class.getResourceAsStream("/ascension/attributes.json"),"UTF-8")){
                if(!rules.ids().containsAll(new Attributes.Rules(reader).ids()))throw new IllegalArgumentException("Missing core stat");
            }
        }catch(IOException ex){throw new IllegalStateException(file.toString(),ex);}
    }
    /** Opt-in attackers use the same single-pass event pipeline as player weapons.
     * Bind only on the server thread. Monster defense stays with the existing renderer-independent combat plan. */
    private static final Map<net.minecraft.entity.EntityLivingBase,Attributes> attackers=new WeakHashMap<>();
    public static void bindAttacker(net.minecraft.entity.EntityLivingBase mob,Attributes stats){
        if(mob instanceof EntityPlayer||mob.world.isRemote)throw new IllegalArgumentException("server mobs only");
        if(stats==null)attackers.remove(mob);else attackers.put(mob,stats);
    }
    public static Attributes create(){return new Attributes(rules);}
    private static PlayerStats state(EntityPlayerMP p){
        return states.computeIfAbsent(p,who->{
            PlayerStats s=new PlayerStats();
            s.stats.allocations(PlayerSystem.load(who).stats);
            s.reserve=Math.max(0,persistent(who).getDouble("AscensionReserve"));
            return s;
        });
    }
    public static Attributes of(EntityPlayerMP p){return state(p).stats;}
    static NBTTagCompound persistent(EntityPlayerMP p){
        NBTTagCompound root=p.getEntityData();
        if(!root.hasKey(EntityPlayer.PERSISTED_NBT_TAG))root.setTag(EntityPlayer.PERSISTED_NBT_TAG,new NBTTagCompound());
        return root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }
    private static void apply(IAttributeInstance slot,UUID id,double amount,int op){
        AttributeModifier old=slot.getModifier(id);
        if(old!=null&&old.getAmount()==amount)return;
        if(old!=null)slot.removeModifier(old);
        if(amount!=0)slot.applyModifier(new AttributeModifier(id,"Ascension",amount,op).setSaved(id.equals(HP)));
    }
    // Reconstruct the unclamped vanilla armor expression, excluding our suppression.
    private void armor(EntityPlayerMP p){
        IAttributeInstance slot=p.getEntityAttribute(SharedMonsterAttributes.ARMOR);
        double value=slot.getBaseValue(),pct=0,factor=1;
        for(AttributeModifier mod:slot.getModifiers()){
            if(ARMOR.equals(mod.getID()))continue;
            switch(mod.getOperation()){
                case 0:value+=mod.getAmount();break;
                case 1:pct+=mod.getAmount();break;
                case 2:factor*=1+mod.getAmount();break;
            }
        }
        value=Math.max(-1e6,Math.min(1e6,value*(1+pct)*factor));
        if(value!=equipment&&Double.isFinite(value)){
            equipment=value;
            stats.put(new Attributes.Mod("system:gear","armor",Attributes.Source.EQUIPMENT,Attributes.Op.FLAT,value,0));
        }
        apply(slot,ARMOR,-1,2);
    }
    private void setReserve(EntityPlayerMP p,double n){
        n=Math.max(0,Math.min(n,capacity));
        if(n!=reserve){reserve=n;sync=true;persistent(p).setDouble("AscensionReserve",n);}
    }
    static void refresh(EntityPlayerMP p,SystemProfile data){
        PlayerStats s=state(p);
        Attributes a=s.stats;
        a.allocations(data.stats);
        s.armor(p);
        RingSlots.refresh(p,a,data.view);
        IAttributeInstance hp=p.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH);
        apply(hp,HP,a.get("health")-20,0);
        s.capacity=Math.max(0,a.get("health")-1024);
        s.setReserve(p,s.reserve);
        if(p.getHealth()>p.getMaxHealth())p.setHealth(p.getMaxHealth());
        apply(p.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED),WALK,a.get("movement_speed")-1,2);
        apply(p.getEntityAttribute(SharedMonsterAttributes.ATTACK_SPEED),ATTACK,a.get("attack_speed")-1,2);
        NBTTagCompound v=data.view;
        v.setDouble("reserve",s.reserve);v.setDouble("capacity",s.capacity);
        int i=0;
        for(String key:rules.ids()){
            Attributes.Value x=a.value(key);
            v.setString("id"+i,key);v.setString("desc"+i,rules.description(key));
            v.setDouble("v"+i,x.total);v.setDouble("b"+i,x.base);v.setDouble("f"+i,x.flat);
            v.setDouble("p"+i,x.percent);v.setDouble("m"+i,x.factor);
            if(i<6)v.setInteger("limit"+i,rules.limit(i));
            i++;
        }
        v.setInteger("size",i);v.setDouble("armor",a.get("armor"));
        StatDetails.write(a,v);
        s.sent=a.version();s.sync=false;
    }
    private static boolean player(Object e){return e instanceof EntityPlayerMP&&!(e instanceof FakePlayer);}
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e){
        if(e.phase!=TickEvent.Phase.END||!player(e.player))return;
        EntityPlayerMP p=(EntityPlayerMP)e.player;
        if(!p.isEntityAlive())return;
        PlayerStats s=state(p);
        s.stats.expire(p.world.getTotalWorldTime());
        if(p.ticksExisted%10==0&&RingSlots.returnOverflow(p))s.sync=true;
        if(s.gearDirty||p.ticksExisted%10==0){s.armor(p);s.gearDirty=false;}
        if(p.ticksExisted%20==0&&p.world.getGameRules().getBoolean("naturalRegeneration")){
            float heal=(float)s.stats.get("health_regen");
            if(heal>0&&(p.getHealth()<p.getMaxHealth()||s.reserve<s.capacity))p.heal(heal);
        }
        if(s.sync||s.sent!=s.stats.version())PlayerSystem.publish(p,PlayerSystem.load(p),false);
    }
    @SubscribeEvent public static void gear(LivingEquipmentChangeEvent e){
        if(player(e.getEntityLiving()))state((EntityPlayerMP)e.getEntityLiving()).gearDirty=true;
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void heal(LivingHealEvent e){
        if(!player(e.getEntityLiving()))return;
        EntityPlayerMP p=(EntityPlayerMP)e.getEntityLiving();
        PlayerStats s=state(p);
        double surplus=e.getAmount()-Math.max(0,p.getMaxHealth()-p.getHealth());
        if(surplus>0&&p.isEntityAlive())s.setReserve(p,s.reserve+surplus);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void absorb(LivingDamageEvent e){
        if(!player(e.getEntityLiving())||e.getAmount()<=0||e.getSource().canHarmInCreative())return;
        EntityPlayerMP p=(EntityPlayerMP)e.getEntityLiving();
        PlayerStats s=state(p);
        double used=Math.min(s.reserve,e.getAmount());
        if(used>0){s.setReserve(p,s.reserve-used);e.setAmount((float)(e.getAmount()-used));}
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void death(LivingDeathEvent e){
        if(player(e.getEntityLiving())){
            EntityPlayerMP p=(EntityPlayerMP)e.getEntityLiving();
            state(p).setReserve(p,0);
        }
    }
    @SubscribeEvent public static void crit(CriticalHitEvent e){
        if(player(e.getEntityPlayer())&&e.isVanillaCritical())e.setResult(Event.Result.DENY);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent e){
        net.minecraft.util.DamageSource src=e.getSource();
        if(src.canHarmInCreative()||e.getEntityLiving().world.isRemote||e.getAmount()<=0)return;
        boolean magic=src.isMagicDamage();
        if(!magic&&src.isUnblockable())return;
        Attributes a=player(src.getTrueSource())?of((EntityPlayerMP)src.getTrueSource()):null;
        Attributes d=player(e.getEntityLiving())?of((EntityPlayerMP)e.getEntityLiving()):null;
        if(a==null&&src.getTrueSource() instanceof net.minecraft.entity.EntityLivingBase){
            a=attackers.get(src.getTrueSource());
            if(a!=null)a.expire(e.getEntityLiving().world.getTotalWorldTime());
        }
        if(a==null&&d==null)return;
        if(d!=null){
            EntityPlayerMP target=(EntityPlayerMP)e.getEntityLiving();
            state(target).armor(target);
        }
        e.setAmount((float)Attributes.damage(Math.min(1e12,e.getAmount()),magic,a,d,e.getEntityLiving().getRNG().nextDouble()));
    }
}
