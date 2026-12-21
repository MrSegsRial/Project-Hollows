package hollow;

import net.minecraft.command.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

public final class Gold extends CommandBase {
    private static final String KEY="EssenceGold";
    static void check(EntityPlayerMP p){
        if(!p.getServerWorld().isCallingFromMinecraftThread()||p.connection==null||
            p.connection.player!=p||p.hasDisconnected())throw new IllegalStateException("Live owner on server thread required");
    }
    public static long balance(EntityPlayerMP p){
        if(!p.getServerWorld().isCallingFromMinecraftThread())throw new IllegalStateException();
        return Math.max(0,PlayerStats.persistent(p).getLong(KEY));
    }
    static long change(long old,long delta){
        if(old<0||delta< -old||delta>Long.MAX_VALUE-old)return -1;
        return old+delta;
    }
    static void store(EntityPlayerMP p,long value){
        check(p);
        if(value<0)throw new IllegalArgumentException();
        PlayerStats.persistent(p).setLong(KEY,value);
    }
    private static boolean update(EntityPlayerMP p,long delta){
        check(p);
        long next=change(balance(p),delta);
        if(next<0||delta==0)return false;
        store(p,next);
        PlayerSystem.publish(p,PlayerSystem.load(p),false);
        return true;
    }
    public static boolean credit(EntityPlayerMP p,long amount){return amount>0&&update(p,amount);}
    public static boolean spend(EntityPlayerMP p,long amount){return amount>0&&update(p,-amount);}
    public String getName(){return "phgold";}
    public int getRequiredPermissionLevel(){return 2;}
    public String getUsage(ICommandSender s){return "/phgold <player> [give|take|set <amount>]";}
    public void execute(MinecraftServer server,ICommandSender s,String[] args)throws CommandException{
        if(args.length!=1&&args.length!=3)throw new WrongUsageException(getUsage(s));
        EntityPlayerMP p=getPlayer(server,s,args[0]);
        if(args.length==3){
            long n=parseLong(args[2],0,Long.MAX_VALUE);
            switch(args[1]){
                case "set": store(p,n);PlayerSystem.publish(p,PlayerSystem.load(p),false);break;
                case "give": if(!credit(p,n))throw new CommandException("Invalid credit");break;
                case "take": if(!spend(p,n))throw new CommandException("Invalid debit");break;
                default:throw new WrongUsageException(getUsage(s));
            }
        }
        s.sendMessage(new TextComponentString(p.getName()+"   "+balance(p)+" G"));
    }
}
