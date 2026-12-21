package hollow;

import java.util.*;
import net.minecraft.command.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.*;
import net.minecraft.util.text.TextComponentString;

public final class CommandHollow extends CommandBase {
    public String getName() { return "ascension"; }
    public int getRequiredPermissionLevel() { return 2; }
    public String getUsage(ICommandSender s){return "/ascension encounter spawn annaza | status | inspect; /ascension gate <rank> <ashjaw|undead> [x y z]; /ascension inspect <id>";}
    public void execute(MinecraftServer server,ICommandSender s,String[] args)throws CommandException{
        HollowManager m=HollowManager.get(server.getWorld(0));
        if(args.length==2&&args[0].equals("inspect")){
            Dungeon.Run r=m.runs.get(parseLong(args[1],1,Long.MAX_VALUE));
            if(r==null)throw new CommandException("Unknown Gate");
            s.sendMessage(new TextComponentString(r.toString()));return;
        }
        if((args.length==3||args.length==6)&&args[0].equals("gate")&&s.getEntityWorld().provider.getDimension()==0){
            int rank=Dungeon.rank(args[1]);
            boolean ash=args[2].equalsIgnoreCase("ashjaw");
            if(rank<0||!ash&&!args[2].equalsIgnoreCase("undead"))throw new WrongUsageException(getUsage(s));
            BlockPos pos=args.length==6?parseBlockPos(s,args,3,false):s.getPosition().south(3);
            m.world.getChunk(pos);
            Dungeon.Run created=Portal.create(m.world,pos,rank,ash);
            s.sendMessage(new TextComponentString(created==null?"Gate spawn failed":created.toString()));return;
        }
        if(args.length<2||!args[0].equals("encounter")||s.getEntityWorld().provider.getDimension()!=0)throw new WrongUsageException(getUsage(s));
        s.sendMessage(new TextComponentString(encounter(HollowManager.get(server.getWorld(0)),s,args)));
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
        Annaza nearest=null;
        for(net.minecraft.entity.Entity e:m.world.loadedEntityList)if(e instanceof Annaza&&e.isEntityAlive()
            &&(nearest==null||e.getDistanceSq(p)<nearest.getDistanceSq(p)))nearest=(Annaza)e;
        if(nearest==null)throw new CommandException("No loaded Annaza");
        if(!a[1].equals("inspect"))throw new CommandException("Use status, inspect or spawn annaza");
        return nearest.getUniqueID()+" HP "+nearest.getHealth()+" phase II "+nearest.second()+" "+nearest.currentAction()+
            " tick "+nearest.localTick()+" pose "+nearest.pose()+" hits "+Arrays.toString(nearest.plan.attacks.get(nearest.currentAction()).hits);
    }
}
