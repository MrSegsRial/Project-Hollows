package hollow;

import net.minecraft.nbt.NBTTagCompound;

/** Server-owned progression. Only the owner receives a snapshot. */
public final class SystemProfile {
    static int base=100,reward=3;
    static double exponent=1.65;
    static int threshold(int level){
        return (int)Math.max(1,Math.min(1000000000,StrictMath.floor(base*StrictMath.pow(level,exponent))));
    }
    static final int LIMIT=10000;
    public boolean awake;
    public int level=1,xp,needed=base,points;
    public long revision;
    public String profession="",title="";
    public final int[] stats=new int[5];

    boolean awaken(){
        if(awake)return false;
        awake=true;
        revision++;
        return true;
    }

    boolean grant(int amount){
        if(!awake || amount<=0 || amount>10000000 || level>=LIMIT)return false;
        advance((long)xp+amount);
        revision++;
        return true;
    }

    void advance(long total){
        while(total>=needed && level<LIMIT){
            total-=needed;
            points+=reward;
            needed=threshold(++level);
        }
        xp=level==LIMIT?0:(int)total;
    }

    boolean spend(int stat,long expected){
        if(!awake || revision!=expected || stat<0 || stat>=stats.length || points<=0)return false;
        stats[stat]++;
        points--;
        revision++;
        return true;
    }

    NBTTagCompound save(){
        NBTTagCompound n=new NBTTagCompound();
        n.setBoolean("awake",awake);
        n.setInteger("level",level);
        n.setInteger("xp",xp);
        n.setInteger("required",needed);
        n.setInteger("points",points);
        n.setIntArray("stats",stats.clone());
        n.setLong("revision",revision);
        n.setString("class",profession);
        n.setString("title",title);
        return n;
    }

    // Only the server migrates persisted thresholds. Clients use the value in the snapshot.
    static SystemProfile restore(NBTTagCompound n){
        SystemProfile p=read(n);
        p.needed=threshold(p.level);
        if(p.xp>=p.needed)p.advance(p.xp);
        return p;
    }

    static SystemProfile read(NBTTagCompound n){
        SystemProfile p=new SystemProfile();
        if(n==null || !n.getBoolean("awake"))return p;
        p.awake=true;
        p.level=Math.max(1,Math.min(LIMIT,n.getInteger("level")));
        p.needed=Math.max(1,Math.min(1000000000,n.getInteger("required")));
        p.xp=Math.max(0,Math.min(p.needed-1,n.getInteger("xp")));
        p.points=Math.max(0,Math.min(1000000,n.getInteger("points")));
        int[] a=n.getIntArray("stats");
        for(int i=0;i<Math.min(a.length,p.stats.length);i++)p.stats[i]=Math.max(0,a[i]);
        p.revision=n.getLong("revision");
        p.profession=n.getString("class");
        p.title=n.getString("title");
        return p;
    }
}
