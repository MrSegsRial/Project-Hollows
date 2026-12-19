package hollow;

import java.util.*;
import net.minecraft.nbt.NBTTagCompound;

public final class Hollow {
    final UUID id;
    final EtherVariant variant;
    final double x,z;
    double y;
    final long limit;
    long ageTicks, attempts, transformed, initialGain, emitted, passive, remainder, rate;
    long epc;
    double coefficient, radius;
    int above, required, fraction, remaining;
    static final double MAX_RADIUS = 10000;

    Hollow(EtherVariant variant,double x,double y,double z,long epc,Random random) {
        this(UUID.randomUUID(),variant,x,y,z,epc,HollowConfig.zenlessLimit);
        int min = HollowConfig.minLimitRadius;
        coefficient = min + random.nextDouble() * (HollowConfig.maxLimitRadius-min);
        required = duration(random);
        refresh();
    }

    Hollow(UUID id,EtherVariant variant,double x,double y,double z,long epc,long limit) {
        this.id=id;
        this.variant=variant;
        this.x=x;
        this.y=y;
        this.z=z;
        this.epc=epc;
        this.limit=limit;
    }

    static int duration(Random r) { return 6000 + r.nextInt(6001); }

    void refresh() {
        radius=Math.min(MAX_RADIUS,coefficient*Math.cbrt((double)epc/limit));
    }

    void resize(double value) {
        coefficient=value/Math.cbrt((double)epc/limit);
        radius=value;
    }

    void collapse() {
        if (remaining==0) remaining=20*HollowConfig.collapseSeconds;
    }

    void setEpc(long value) {
        epc=value;
        if (epc<=limit) above=0;
        if (epc<=HollowConfig.depletion) collapse();
        else refresh();
    }

    double distanceSquared(double a,double b,double c) {
        return (x-a)*(x-a)+(y-b)*(y-b)+(z-c)*(z-c);
    }

    NBTTagCompound save() {
        NBTTagCompound n=new NBTTagCompound();
        n.setUniqueId("id",id);
        n.setString("variant",variant.name());
        n.setDouble("x",x);
        n.setDouble("y",y);
        n.setDouble("z",z);
        n.setLong("epc",epc);
        n.setLong("limit",limit);
        n.setDouble("coefficient",coefficient);
        n.setDouble("radius",radius);
        n.setInteger("above",above);
        n.setInteger("required",required);
        n.setInteger("fraction",fraction);
        n.setInteger("remaining",remaining);
        n.setLong("ageTicks",ageTicks);
        n.setLong("attempts",attempts);
        n.setLong("transformed",transformed);
        n.setLong("initialGain",initialGain);
        n.setLong("emitted",emitted);
        n.setLong("passive",passive);
        n.setLong("remainder",remainder);
        return n;
    }

    static Hollow load(NBTTagCompound n) {
        Hollow h=new Hollow(n.getUniqueId("id"),EtherVariant.valueOf(n.getString("variant")),
            n.getDouble("x"),n.getDouble("y"),n.getDouble("z"),n.getLong("epc"),n.getLong("limit"));
        h.coefficient=n.getDouble("coefficient");
        h.radius=n.getDouble("radius");
        h.above=n.getInteger("above");
        h.required=n.getInteger("required");
        h.fraction=n.getInteger("fraction");
        h.remaining=n.getInteger("remaining");
        h.ageTicks=n.getLong("ageTicks");
        h.attempts=n.getLong("attempts");
        h.transformed=n.getLong("transformed");
        h.initialGain=n.getLong("initialGain");
        h.emitted=n.getLong("emitted");
        h.passive=n.getLong("passive");
        h.remainder=n.getLong("remainder");
        return h;
    }
}
