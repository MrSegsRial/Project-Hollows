package hollow;

import java.util.UUID;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

final class Fissure {
    enum Type { SPATIAL, EXTRACTION }
    final UUID id, owner;
    final BlockPos pos;
    final Type type;

    Fissure(UUID id,UUID owner,BlockPos pos,Type type) {
        this.id=id;
        this.owner=owner;
        this.pos=pos;
        this.type=type;
    }

    boolean touches(double x,double y,double z) {
        return Math.abs(x-pos.getX()-.5)<.8 && Math.abs(z-pos.getZ()-.5)<.8
            && y<pos.getY()+2 && y+1.8>pos.getY()+.2;
    }

    NBTTagCompound save() {
        NBTTagCompound n=new NBTTagCompound();
        n.setUniqueId("id",id);
        n.setUniqueId("owner",owner);
        n.setLong("pos",pos.toLong());
        n.setString("type",type.name());
        return n;
    }

    static Fissure load(NBTTagCompound n) {
        return new Fissure(n.getUniqueId("id"),n.getUniqueId("owner"),
            BlockPos.fromLong(n.getLong("pos")),Type.valueOf(n.getString("type")));
    }

    public String toString() {
        return id+" "+type+" at "+pos.getX()+" "+pos.getY()+" "+pos.getZ();
    }
}
