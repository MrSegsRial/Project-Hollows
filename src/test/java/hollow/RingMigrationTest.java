package hollow;
import org.junit.Test;
import static org.junit.Assert.*;
import net.minecraft.nbt.NBTTagCompound;
public class RingMigrationTest {
    @Test public void sixSlotsAndOverflow(){
        NBTTagCompound root=new NBTTagCompound(),old=new NBTTagCompound();
        root.setTag(RingSlots.LEGACY,old);
        for(int i=0;i<10;i++){
            NBTTagCompound item=new NBTTagCompound();item.setInteger("id",i);
            old.setTag("slot"+i,item);
        }
        RingSlots.migrate(root);RingSlots.migrate(root);
        assertEquals(4,old.getSize());
        for(int i=0;i<6;i++)assertEquals(i<3?i:i+2,root.getCompoundTag(RingSlots.KEY).getCompoundTag("slot"+i).getInteger("id"));
    }
}
