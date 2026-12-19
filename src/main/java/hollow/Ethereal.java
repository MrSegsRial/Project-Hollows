package hollow;

import net.minecraft.entity.monster.EntityMob;
import net.minecraft.network.datasync.*;
import net.minecraft.world.World;
import net.minecraft.nbt.NBTTagCompound;
import java.util.*;

public class Ethereal extends EntityMob {
    static final DataParameter<Integer> TYPE=EntityDataManager.createKey(Ethereal.class,DataSerializers.VARINT);
    static final DataParameter<String> ACTION=EntityDataManager.createKey(Ethereal.class,DataSerializers.STRING);
    public static final String[] IDS={"petra_humanoid","petra_quadruped","petra_hunter","petra_heavy","petra_avian","irradiant_humanoid","irradiant_quadruped","irradiant_hunter","irradiant_heavy","irradiant_avian"};
    int nextIdle;
    Species species(){return Species.roster.get(id());}
    public void select(int i){dataManager.set(TYPE,i);}
    public void onUpdate(){
        super.onUpdate();
        if(!world.isRemote)species().sounds(this,ticksExisted-start);
    }
    public UUID owner;
    public int start;
    public String action="idle",previous="idle";
    public int oldTime;
    public Ethereal(World world) {
        super(world);
        setSize(.95f,2.35f);
        enablePersistence();
    }
    protected void entityInit() {
        super.entityInit();
        dataManager.register(TYPE,0);
        dataManager.register(ACTION,"idle:0");
    }
    public int type(){return dataManager.get(TYPE);}
    public String id(){return IDS[type()];}
    public void play(String name){dataManager.set(ACTION,name+":"+ticksExisted);}
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if(key.equals(TYPE))setSize(species().body[0],species().body[1]);
        if(key.equals(ACTION)){
            previous=action;
            oldTime=ticksExisted-start;
            start=ticksExisted;
            action=dataManager.get(ACTION).split(":")[0];
        }
    }
    public void writeEntityToNBT(NBTTagCompound n){
        super.writeEntityToNBT(n);
        n.setInteger("Species",type());
        if(owner!=null)n.setUniqueId("OwnerHollow",owner);
    }
    public void readEntityFromNBT(NBTTagCompound n){
        super.readEntityFromNBT(n);
        dataManager.set(TYPE,n.getInteger("Species"));
        if(n.hasUniqueId("OwnerHollow"))owner=n.getUniqueId("OwnerHollow");
    }
}
