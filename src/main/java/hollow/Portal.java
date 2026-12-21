package hollow;
import java.util.*;
import net.minecraft.entity.*;
import net.minecraft.entity.player.*;
import net.minecraft.network.datasync.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.*;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.fml.common.*;
import net.minecraftforge.fml.common.eventhandler.*;
import net.minecraftforge.fml.common.registry.*;

@Mod.EventBusSubscriber(modid="projecthollow")
public class Portal extends Entity {
    static final DataParameter<String> LABEL=EntityDataManager.createKey(Portal.class,DataSerializers.STRING);
    long id;
    boolean exit;
    public Portal(World w){super(w);setSize(2,3);noClip=true;}
    protected void entityInit(){dataManager.register(LABEL,"");}
    public String label(){return dataManager.get(LABEL);}
    protected void writeEntityToNBT(NBTTagCompound n){n.setLong("Run",id);n.setBoolean("Exit",exit);n.setString("Label",label());}
    protected void readEntityFromNBT(NBTTagCompound n){id=n.getLong("Run");exit=n.getBoolean("Exit");dataManager.set(LABEL,n.getString("Label"));}
    public boolean canBeCollidedWith(){return true;}
    public void onUpdate(){
        if(!world.isRemote&&ticksExisted%40==0){
            Dungeon.Run r=manager((WorldServer)world).runs.get(id);
            if(r==null||!exit&&r.stage==4)setDead();
        }
    }
    static HollowManager manager(WorldServer w){return HollowManager.get(w.getMinecraftServer().getWorld(0));}
    static void register(Object mod){
        int dim=HollowConfig.dungeonDimension;
        Dungeon.type=DimensionType.register("Ascension","_ascension",dim,Dungeon.class,false);
        DimensionManager.registerDimension(dim,Dungeon.type);
        EntityRegistry.registerModEntity(new ResourceLocation("projecthollow","gate"),Portal.class,"projecthollow.gate",3,mod,96,20,false);
        GameRegistry.registerWorldGenerator((random,x,z,w,g,p)->{
            if(w.provider.getDimension()!=0||w.isRemote)return;
            if(random.nextInt(HollowConfig.gateFrequency)!=0)return;
            BlockPos pos=w.getHeight(new BlockPos(x*16+8,0,z*16+8));
            if(w.getBlockState(pos.down()).isTopSolid()&&w.isAirBlock(pos)&&w.isAirBlock(pos.up(2)))
            {
                Dungeon.Run run=create((WorldServer)w,pos,random.nextInt(6),random.nextBoolean());
                int radius=HollowConfig.gateAnnouncementRadius;
                if(run!=null&&radius>0)for(EntityPlayer listener:w.playerEntities)
                    if(listener.getDistanceSqToCenter(pos)<=radius*radius)
                        listener.sendMessage(new net.minecraft.util.text.TextComponentString("Gate opened • "+Dungeon.RANK[run.rank]+
                            (run.ash?" Ashjaw":" Hollowborn Legion")+" • "+pos.getX()+", "+pos.getY()+", "+pos.getZ()));
            }
        },100);
    }
    static Dungeon.Run create(WorldServer w,BlockPos p,int tier,boolean ash){
        HollowManager m=manager(w);
        Dungeon.Run r=new Dungeon.Run(m.runs.size()+1L,p,tier,ash,w.rand);
        if(!spawn(w,p,r,false))return null;
        m.runs.put(r.id,r);m.markDirty();return r;
    }
    static boolean spawn(WorldServer w,BlockPos pos,Dungeon.Run r,boolean exit){
        Portal gate=new Portal(w);gate.id=r.id;gate.exit=exit;
        gate.setPosition(pos.getX()+.5,pos.getY(),pos.getZ()+.5);
        gate.dataManager.set(LABEL,exit?(r.stage==4?"CLEARED • EXIT":"RETREAT"):Dungeon.RANK[r.rank]+" • "+(r.ash?"ASHJAW":"UNDEAD"));
        return w.spawnEntity(gate);
    }
    public boolean processInitialInteract(EntityPlayer player,EnumHand hand){
        if(player instanceof EntityPlayerMP&&hand==EnumHand.MAIN_HAND&&getDistanceSq(player)<=36)travel((EntityPlayerMP)player,id,exit);
        return true;
    }
    static void travel(EntityPlayerMP p,long id,boolean exit){
        HollowManager m=manager(p.getServerWorld());
        Dungeon.Run r=m.runs.get(id);
        if(r==null||!p.isEntityAlive()||p.isRiding()||p.isBeingRidden())return;
        BlockPos dest;
        int dim=HollowConfig.dungeonDimension;
        if(exit){
            if(p.dimension!=dim||current(p)!=id)return;
            dim=0;
            BlockPos root=BlockPos.fromLong(r.gate);
            m.world.getChunk(root);
            BlockPos saved=BlockPos.fromLong(r.returns.getOrDefault(p.getUniqueID(),r.gate));
            dest=m.world.getBlockState(saved.down()).isTopSolid()&&m.world.isAirBlock(saved)&&m.world.isAirBlock(saved.up())?saved:null;
            if(dest==null)for(BlockPos q:BlockPos.getAllInBox(root.add(-3,-1,-3),root.add(3,2,3)))
                if(m.world.getBlockState(q.down()).isTopSolid()&&m.world.isAirBlock(q)&&m.world.isAirBlock(q.up())){dest=q;break;}
            if(dest==null){
                BlockPos spawn=m.world.getSpawnPoint();
                for(BlockPos column:BlockPos.getAllInBox(spawn.add(-8,0,-8),spawn.add(8,0,8))){
                    BlockPos q=m.world.getHeight(column);
                    if(m.world.getBlockState(q.down()).isTopSolid()&&m.world.isAirBlock(q)&&m.world.isAirBlock(q.up())){dest=q;break;}
                }
                if(dest==null)dest=m.world.getHeight(spawn).up();
            }
        }else{
            if(p.world.getDifficulty()==EnumDifficulty.PEACEFUL||p.dimension!=0||r.stage==4||p.getDistanceSqToCenter(BlockPos.fromLong(r.gate))>36)return;
            r.resume();m.depths.touch(r,m);
            if(!r.built){m.depths.request(r,p,m);return;}
            r.returns.put(p.getUniqueID(),p.getPosition().toLong());m.markDirty();dest=r.at(0,0);
        }
        final BlockPos to=dest;
        p.changeDimension(dim,(world,entity,yaw)->entity.setLocationAndAngles(to.getX()+.5,to.getY(),to.getZ()+.5,0,0));
        p.connection.setPlayerLocation(to.getX()+.5,to.getY(),to.getZ()+.5,0,0);
        p.fallDistance=0;
        if(exit){r.returns.remove(p.getUniqueID());m.markDirty();}
    }
    static long current(EntityPlayer p){return Math.round(p.posX/512)+50000L*Math.round(p.posZ/512);}
    @SubscribeEvent public static void protect(net.minecraftforge.event.world.BlockEvent.BreakEvent e){
        if(e.getWorld().provider.getDimension()==HollowConfig.dungeonDimension&&!e.getPlayer().isCreative())e.setCanceled(true);
    }
    @SubscribeEvent public static void placement(net.minecraftforge.event.world.BlockEvent.PlaceEvent e){
        if(e.getWorld().provider.getDimension()==HollowConfig.dungeonDimension&&!e.getPlayer().isCreative())e.setCanceled(true);
    }
    @SubscribeEvent public static void explosions(net.minecraftforge.event.world.ExplosionEvent.Detonate e){
        if(e.getWorld().provider.getDimension()==HollowConfig.dungeonDimension)e.getAffectedBlocks().clear();
    }
    @SubscribeEvent public static void spawnCheck(net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn e){
        if(e.getWorld().provider.getDimension()==HollowConfig.dungeonDimension&&!(e.getEntityLiving() instanceof Raider))e.setResult(Event.Result.DENY);
    }
    @SubscribeEvent(receiveCanceled=true) public static void drops(LivingDropsEvent event){
        if(!(event.getEntityLiving() instanceof Raider)||event.getEntityLiving().world.isRemote)return;
        Raider mob=(Raider)event.getEntityLiving();
        if(mob.getHealth()>0)return;
        if(mob.instance==0){
            if(!mob.getEntityData().getBoolean("EssencePaid")){
                mob.getEntityData().setBoolean("EssencePaid",true);
                net.minecraft.item.ItemStack stack=Loot.stone(mob);
                if(!stack.isEmpty())event.getDrops().add(new net.minecraft.entity.item.EntityItem(mob.world,mob.posX,mob.posY,mob.posZ,stack));
            }
            return;
        }
        WorldServer w=(WorldServer)mob.world;
        HollowManager m=manager(w);Dungeon.Run r=m.runs.get(mob.instance);
        if(r!=null)r.resume();
        if(r!=null&&r.layout!=null){Depths.died(r,mob,w,m);return;}
        if(r==null||!r.defeated(mob.getUniqueID()))return;
        m.markDirty();
        net.minecraft.item.ItemStack stone=Loot.stone(mob);if(!stone.isEmpty())mob.entityDropItem(stone,.5f);
        if(r.stage==2)r.door(w,net.minecraft.init.Blocks.AIR);
        if(r.stage==4){
            Loot.complete(r,w);
            spawn(w,r.at(0,38),r,true);
            mob.entityDropItem(new net.minecraft.item.ItemStack(net.minecraft.init.Items.DIAMOND,HollowConfig.lootBase+r.rank),.5f);
        }
    }
}
