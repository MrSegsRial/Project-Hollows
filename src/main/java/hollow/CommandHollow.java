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
        if(args.length>0 && args[0].equals("corruption")) {
            s.sendMessage(new TextComponentString(report(m,s,args)));
            return;
        }
        String reply=args.length>0 && args[0].equals("fissure")?fissure(m,server.getWorld(0),s,args):run(m,s.getPositionVector(),yaw,args);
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
            m.place(h);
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

    private String fissure(HollowManager m,net.minecraft.world.WorldServer w,ICommandSender s,String[] a)
            throws CommandException {
        boolean spawn=a.length==4 && "spawn".equals(a[1]);
        if(!spawn && !(a.length==3 && ("remove".equals(a[1]) || "list".equals(a[1]))))
            throw new WrongUsageException("/hollow fissure spawn <hollow_id> <spatial|extraction> | list <hollow_id> | remove <fissure_id>");
        UUID id;
        try {
            id=UUID.fromString(a[2]);
            if(!id.toString().equalsIgnoreCase(a[2])) throw new IllegalArgumentException();
        } catch(IllegalArgumentException e) { throw new CommandException("Expected a full UUID"); }
        Distortion space=m.space;
        if("remove".equals(a[1])) {
            if(space.rifts.remove(id)==null) throw new CommandException("Unknown fissure");
            m.markDirty();
            return "Removed fissure "+id;
        }
        Hollow h=m.all.get(id);
        if(h==null) throw new CommandException("Unknown Hollow");
        if(!spawn) {
            int count=0;
            for(Fissure f:space.rifts.values()) if(f.owner.equals(id)) {
                s.sendMessage(new TextComponentString(f.toString()));
                count++;
            }
            return count+" fissures in "+id;
        }
        if(h.remaining>0) throw new CommandException("Hollow is collapsing");
        Fissure.Type type;
        try { type=Fissure.Type.valueOf(a[3].toUpperCase(Locale.ROOT)); }
        catch(IllegalArgumentException e) { throw new CommandException("Use spatial or extraction"); }
        BlockPos base=s.getCommandSenderEntity()==null?new BlockPos(h.x,h.y,h.z):s.getPosition();
        for(int i=0;i<80;i++) {
            double angle=i*2.39996323;
            double d=2+Math.sqrt(i);
            BlockPos p=Distortion.landing(w,base.getX()+(int)Math.round(d*Math.cos(angle)),
                base.getZ()+(int)Math.round(d*Math.sin(angle)),base.getY()-12,base.getY()+12,
                q->Distortion.contains(h,q) && space.clear(q,2));
            if(p!=null) return "Created "+space.add(h,p,type);
        }
        throw new CommandException("No safe nearby site. Stand inside the Hollow on open ground.");
    }

    private String report(HollowManager m,ICommandSender s,String[] args) throws CommandException {
        if(args.length==2 && "chunk".equals(args[1])) {
            net.minecraft.world.chunk.Chunk c=m.world.getChunk(s.getPosition());
            Residue r=Residue.at(c);
            r.audit(c);
            return "Chunk "+c.x+","+c.z+" | "+r.cells.size()+" contaminated | "+r.rate()+
                " mEPC/s | dirt grass stone cobble sand log leaves ore formation "+Arrays.toString(r.counts);
        }
        if(args.length==3 && Arrays.asList("info","step","epc").contains(args[1])) {
            UUID id;
            try { id=UUID.fromString(args[2]); }
            catch(IllegalArgumentException e) { throw new CommandException("Expected Hollow UUID"); }
            Hollow h=m.all.get(id);
            if(h==null) throw new CommandException("Unknown Hollow");
            if(args[1].equals("step")) {
                if(h.remaining>0) throw new CommandException("Hollow is collapsing");
                List<net.minecraft.world.chunk.Chunk> pool=new ArrayList<>();
                for(net.minecraft.world.chunk.Chunk c:m.world.getChunkProvider().getLoadedChunks())
                    if(Corruption.intersects(h,c)) pool.add(c);
                if(pool.isEmpty()) throw new CommandException("No loaded chunks intersect this Hollow");
                int n=Math.min(HollowConfig.globalAttempts,HollowConfig.hollowAttempts);
                long before=h.transformed;
                for(int i=0;i<n;i++) m.corruption.attempt(m.world,h,pool);
                m.markDirty();
                return n+" attempts, "+(h.transformed-before)+" new blocks";
            }
            if(args[1].equals("epc")) return "EPC "+h.epc+" | lifetime passive +"+h.passive+
                " | transformation +"+h.initialGain+" | emissions +"+h.emitted+" | last "+h.rate+" mEPC/s";
            return h.id+" | "+h.attempts+" attempts | "+h.transformed+" lifetime conversions | "+h.rate+" mEPC/s";
        }
        throw new WrongUsageException("/hollow corruption chunk | info|epc|step <hollow_id>");
    }
}
