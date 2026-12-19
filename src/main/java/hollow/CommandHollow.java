package hollow;

import java.util.*;
import net.minecraft.command.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentString;

public final class CommandHollow extends CommandBase {
    public String getName() { return "hollow"; }
    public int getRequiredPermissionLevel() { return 2; }
    public String getUsage(ICommandSender s) {
        return "/hollow spawn <variant> <radius> | list | info|collapse|remove <uuid> | epc|radius <uuid> <value>";
    }

    public void execute(MinecraftServer server,ICommandSender s,String[] args) throws CommandException {
        if (s.getEntityWorld().provider.getDimension()!=0) throw new CommandException("Overworld only");
        float yaw=s.getCommandSenderEntity()==null?0:s.getCommandSenderEntity().rotationYaw;
        HollowManager m=HollowManager.get(server.getWorld(0));
        String reply=run(m,s.getPositionVector(),yaw,args);
        s.sendMessage(new TextComponentString(reply));
    }

    private double radius(String arg) throws CommandException {
        double r=parseDouble(arg,1,Hollow.MAX_RADIUS);
        if (!Double.isFinite(r)) throw new CommandException("Expected a finite radius");
        return r;
    }

    String run(HollowManager m,Vec3d p,float yaw,String... a) throws CommandException {
        if (a.length==1 && a[0].equals("list")) {
            StringBuilder b=new StringBuilder("Hollows: "+m.all.size());
            for (Hollow h:m.all.values()) b.append("\n").append(h.id).append(" ").append(h.variant);
            return b.toString();
        }
        Hollow h;
        if (a.length==3 && a[0].equals("spawn")) {
            EtherVariant type;
            try { type=EtherVariant.valueOf(a[1].toUpperCase(Locale.ROOT)); }
            catch (IllegalArgumentException e) { throw new CommandException(Arrays.toString(EtherVariant.values())); }
            double r=radius(a[2]), angle=Math.toRadians(yaw);
            h=new Hollow(type,p.x-Math.sin(angle)*(r+12),p.y,p.z+Math.cos(angle)*(r+12),
                Math.max(HollowConfig.depletion+1L,HollowConfig.zenlessLimit/10),m.random);
            h.resize(r);
            m.all.put(h.id,h);
        } else {
            if (a.length<2 || a.length>3) throw new WrongUsageException(getUsage(null));
            try { h=m.all.get(UUID.fromString(a[1])); }
            catch (IllegalArgumentException e) { throw new CommandException("Expected a UUID from /hollow list"); }
            if (h==null) throw new CommandException("Hollow does not exist");
            if (a.length==2 && a[0].equals("info")) return describe(m,h);
            if (a.length==2 && a[0].equals("remove")) {
                m.all.remove(h.id);
                m.changed();
                return "Removed "+h.id;
            }
            if (h.remaining>0) throw new CommandException("Already collapsing");
            if (a.length==2 && a[0].equals("collapse")) h.collapse();
            else if (a.length==3 && a[0].equals("epc")) h.setEpc(parseLong(a[2],0,Long.MAX_VALUE));
            else if (a.length==3 && a[0].equals("radius")) h.resize(radius(a[2]));
            else throw new WrongUsageException(getUsage(null));
        }
        m.changed();
        return describe(m,h);
    }

    private String describe(HollowManager m,Hollow h) {
        return String.format(Locale.ROOT,"%s %s at %.1f %.1f %.1f | radius %.2f | EPC %d/%d | coefficient %.2f | above %d/%d ticks | collapse %d ticks | overlaps %d",
            h.id,h.variant,h.x,h.y,h.z,h.radius,h.epc,h.limit,h.coefficient,h.above,h.required,
            h.remaining,m.anomalies.getOrDefault(h.id,Collections.emptySet()).size());
    }
}
