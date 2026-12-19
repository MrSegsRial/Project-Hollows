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
        if(args.length>1&&args[0].equals("encounter")){s.sendMessage(new TextComponentString(encounter(m,s,args)));return;}
        if(args.length==2&&args[0].equals("sky")){
            int state=0;
            if(args[1].equals("reset")){net.minecraft.entity.player.EntityPlayerMP player=getCommandSenderAsPlayer(s);state=PacketAir.state(m,m.space.membership(player.posX,player.posY,player.posZ));}else try{state=16+EtherVariant.valueOf(args[1].toUpperCase(Locale.ROOT)).ordinal();}catch(Exception ex){throw new CommandException(Arrays.toString(EtherVariant.values()));}
            ProjectHollow.channel.sendTo(new PacketAir(state),getCommandSenderAsPlayer(s));return;
        }
        if(args.length==1&&args[0].equals("profile")){s.sendMessage(new TextComponentString(m.corruption.profile()));return;}
        if(args.length>0 && args[0].equals("ethereal")){s.sendMessage(new TextComponentString(debug(server,m,s,args)));return;}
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
        if(args.length>=2 && args[1].equals("crystal")) return crystal(m,s,args);
        if(args.length==2 && args[1].equals("local")) return "Local samples "+m.corruption.localAttempts+" | changes "+m.corruption.localChanges;
        if(args.length==2 && "chunk".equals(args[1])) {
            net.minecraft.world.chunk.Chunk c=m.world.getChunk(s.getPosition());
            Residue r=Residue.at(c);
            r.audit(c);
            return "Sidecar "+Stains.rate(c)+" mEPC/s | Chunk "+c.x+","+c.z+" | "+r.cells.size()+" contaminated | "+r.rate()+
                " mEPC/s | "+materials(r);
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
                for(int i=0;i<n;i++) m.corruption.attempt(m.world,h,pool.get(m.random.nextInt(pool.size())));
                m.markDirty();
                return n+" attempts, "+(h.transformed-before)+" new blocks";
            }
            if(args[1].equals("epc")) return "EPC "+h.epc+" | lifetime passive +"+h.passive+
                " | transformation +"+h.initialGain+" | emissions +"+h.emitted+" | last "+h.rate+" mEPC/s";
            return h.id+" | "+h.attempts+" attempts | "+h.transformed+" lifetime conversions | "+h.rate+" mEPC/s";
        }
        throw new WrongUsageException("/hollow corruption chunk | info|epc|step <hollow_id>");
    }
    private String materials(Residue r) {
        StringBuilder result=new StringBuilder();
        for(Matter.Kind k:Matter.TYPES) if(r.counts[k.ordinal()]>0)
            result.append(k.name()).append('=').append(r.counts[k.ordinal()]).append(' ');
        return result.toString();
    }

    private String crystal(HollowManager m,ICommandSender s,String[] a) throws CommandException {
        Crystals store=m.crystals;
        if(a.length==3 && a[2].equals("stats")) {
            int[] counts=new int[5];
            for(Crystal f:store.all.values()) counts[f.stage-1]++;
            return "Stages 1–5 "+Arrays.toString(counts)+" | "+store.byCell.size()+" cells | "+store.pending.size()+" pending cleanup";
        }
        if(a.length==3 && a[2].equals("step")) return "One growth batch advanced "+store.step()+" formations";
        if(a.length==3 && a[2].equals("list")) {
            int count=0;
            for(Crystal f:store.all.values()) if(f.anchor.distanceSq(s.getPosition())<=128*128) {
                s.sendMessage(new TextComponentString(describe(f)));
                count++;
            }
            return count+" formations within 128 blocks";
        }
        if(a.length==4 && (a[2].equals("info") || a[2].equals("remove"))) {
            UUID id;
            try { id=UUID.fromString(a[3]); }
            catch(IllegalArgumentException e) { throw new CommandException("Expected a formation UUID"); }
            Crystal f=store.all.get(id);
            if(f==null) throw new CommandException("Unknown crystal");
            if(a[2].equals("info")) return describe(f);
            if(!f.test) throw new CommandException("Only test formations can be removed by command");
            store.remove(f);
            return "Removed "+id;
        }
        if((a.length==5 || a.length==8) && a[2].equals("spawn")) {
            int stage=parseInt(a[3],1,5);
            net.minecraft.util.EnumFacing face=net.minecraft.util.EnumFacing.byName(a[4]);
            if(face==null) throw new CommandException("Expected up, down, north, south, east or west");
            BlockPos p;
            if(a.length==8) p=parseBlockPos(s,a,5,false);
            else {
                net.minecraft.entity.Entity e=s.getCommandSenderEntity();
                if(e==null) throw new CommandException("Supply anchor x y z");
                Vec3d eyes=e.getPositionEyes(1);
                RayTraceResult hit=m.world.rayTraceBlocks(eyes,eyes.add(e.getLookVec().scale(32)),false,true,false);
                if(hit==null || hit.typeOfHit!=RayTraceResult.Type.BLOCK)
                    throw new CommandException("Look at a supporting block or supply coordinates");
                p=hit.getBlockPos().offset(face);
            }
            Crystal f=store.spawn(p,face,stage,true);
            if(f==null) throw new CommandException("Need solid backing, loaded clear space and active Hollow coverage for the entire crystal");
            return describe(f);
        }
        throw new WrongUsageException("/hollow corruption crystal stats|list|step|info <id>|remove <id>|spawn <stage> <face> [x y z]");
    }

    private String describe(Crystal f) {
        BlockPos p=f.anchor;
        return f.id+" "+(f.test?"test ":"")+f.face+" at "+p.getX()+" "+p.getY()+" "+p.getZ()+
            " stage "+f.stage+"/"+f.limit+" | "+f.cells.size()+" cells | "+f.rate()+" mEPC/s | growth "+
            f.progress+" | "+f.speed+"% | cap "+f.width+" wide × "+f.height+" long";
    }
    private String debug(MinecraftServer server,HollowManager m,ICommandSender sender,String[] a)throws CommandException {
        if(a.length==3 && a[1].equals("population")){
            Hollow h;
            try{h=m.all.get(UUID.fromString(a[2]));}catch(IllegalArgumentException ex){throw new CommandException("Invalid Hollow ID");}
            if(h==null||Population.offset(h)<0)throw new CommandException("Unknown Hollow or unsupported roster");
            Population.Group g=m.population.group(h);
            return g.live.size()+"/"+g.capacity(h)+" owned including unloaded | initial pending "+g.pending+
                " | age "+g.age+" s | due in "+Math.max(0,g.next-g.age)+" s";
        }
        if(a.length==5 && a[1].equals("mark")){
            BlockPos p=parseBlockPos(sender,a,2,false);
            if(!m.world.isBlockLoaded(p))throw new CommandException("Unloaded target");
            boolean changed=Stains.mark(m.world,p,Corruption.owner(m.sorted,p),null);
            return (changed?"Marked":"No change")+" | chunk sidecar "+Stains.rate(m.world.getChunk(p))+" mEPC/s";
        }
        if(a.length==6 && a[1].equals("spawn")){
            int i=Arrays.asList(Ethereal.IDS).indexOf(a[2]);
            if(i<0)throw new CommandException(Arrays.toString(Ethereal.IDS));
            BlockPos p=parseBlockPos(sender,a,3,false);
            Hollow h=Corruption.owner(m.sorted,p);
            Ethereal mob=m.population.spawn(h,i,p,null);
            if(mob==null)throw new CommandException("Check variant, population, difficulty and loaded clear space");
            return mob.id()+" "+mob.getUniqueID()+" owner "+mob.owner;
        }
        if(a.length>=3&&Arrays.asList("bio","set","info","animation","sound").contains(a[1])){
            net.minecraft.entity.EntityLivingBase e=getEntity(server,sender,a[2],net.minecraft.entity.EntityLivingBase.class);
            if(e.world!=m.world)throw new CommandException("Overworld only");
            if(a[1].equals("bio")||a[1].equals("set")){
                if(!(e instanceof net.minecraft.entity.player.EntityPlayer)&&Exposure.role(e)<0)throw new CommandException("Protected or unmapped");
                net.minecraft.nbt.NBTTagCompound b=Exposure.data(e);
                if(a[1].equals("set")){
                    if(a.length!=4)throw new WrongUsageException("set <entity> <dose>");
                    b.setDouble("dose",parseDouble(a[3],0,b.getInteger("tolerance")));
                }
                return e.getUniqueID()+" dose "+b.getDouble("dose")+" tolerance "+b.getInteger("tolerance");
            }
            if(!(e instanceof Ethereal))throw new CommandException("Select an Ethereal");
            Ethereal mob=(Ethereal)e;
            if(a[1].equals("info"))return mob.id()+" "+mob.getUniqueID()+" owner "+mob.owner+" clip "+mob.action;
            if(a.length==4&&a[1].equals("animation")&&mob.species().clips.containsKey(a[3])){
                mob.play(a[3]);mob.debugUntil=mob.ticksExisted+mob.species().clips.get(a[3]).duration_ticks;
                return "Playing "+a[3];
            }
            if(a.length==4&&a[1].equals("sound")&&mob.species().levels.containsKey(a[3])){
                mob.species().sound(mob,a[3]);return "Playing "+a[3];
            }
            throw new CommandException("Clips "+mob.species().clips.keySet()+" | sounds "+mob.species().levels.keySet());
        }
        throw new WrongUsageException("/hollow ethereal spawn <species> x y z | population <uuid> | bio|info <entity> | set|animation|sound <entity> <value> | mark x y z");
    }
    private UUID surveyId(String id)throws CommandException{
        try{return UUID.fromString(id);}catch(IllegalArgumentException ex){throw new CommandException("Expected survey Hollow UUID");}
    }
    String encounter(HollowManager m,ICommandSender sender,String[] a)throws CommandException{
        BlockPos p=sender.getPosition();
        if(a[1].equals("spawn")&&a.length==3&&a[2].equals("annaza"))
            return Sanctuary.start(m,p.up()).toString();
        if(a[1].equals("status"))return m.palaces.values().toString();
        if(a[1].equals("cancel")&&a.length==3){
            Sanctuary site=m.palaces.get(surveyId(a[2]));
            if(site==null||site.cursor>Sanctuary.COUNT)throw new CommandException("Only an unbuilt survey can be cancelled");
            m.palaces.remove(site.hollow);m.markDirty();return "Survey cancelled";
        }
        if(a[1].equals("test")&&a.length==5){
            BlockPos q=parseBlockPos(sender,a,2,false);
            Annaza e=new Annaza(m.world);e.anchor=q;e.setPosition(q.getX()+.5,q.getY(),q.getZ()+.5);
            if(m.protectedSite(q)||!Sanctuary.clear(m.world,e)||!m.world.spawnEntity(e))throw new CommandException("Use clear loaded ground outside a palace");
            return e.getUniqueID().toString();
        }
        Annaza nearest=null;
        for(net.minecraft.entity.Entity e:m.world.loadedEntityList)if(e instanceof Annaza&&e.isEntityAlive()
            &&(nearest==null||e.getDistanceSq(p)<nearest.getDistanceSq(p)))nearest=(Annaza)e;
        if(nearest==null)throw new CommandException("No loaded Annaza");
        if(a[1].equals("phase"))nearest.escalate();
        else if(a[1].equals("play")&&a.length==3&&JudgeRig.clips.containsKey(a[2])&&!a[2].equals("death")
            &&!a[2].equals(Annaza.CHANGE)&&(!a[2].equals(Annaza.FINAL)||nearest.second()))nearest.demonstrate(a[2]);
        else if(!a[1].equals("inspect"))throw new CommandException("Use status, inspect, phase, play <clip>, test x y z or spawn annaza");
        return nearest.getUniqueID()+" HP "+nearest.getHealth()+" phase II "+nearest.second()+" "+nearest.currentAction()+
            " tick "+nearest.localTick()+" pose "+nearest.pose()+" hits "+Arrays.toString(nearest.plan.attacks.get(nearest.currentAction()).hits);
    }
}
