package hollow;

import net.minecraft.nbt.NBTTagCompound;

/** Server-owned progression. Only the owner receives a snapshot. */
public final class SystemProfile {
    static int base=100,reward=5;
    static double exponent=1.65;
    static int threshold(int level){
        return (int)Math.max(1,Math.min(1000000000,StrictMath.floor(base*StrictMath.pow(level,exponent))));
    }
    static final int LIMIT=10000;
    public boolean awake;
    public int level=1,xp,needed=base,points;
    public long revision;
    public String profession="",title="";
    public final int[] stats=new int[6];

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
            points=(int)Math.min(1000000000L,(long)points+reward);
            needed=threshold(++level);
        }
        xp=level==LIMIT?0:(int)total;
    }

    boolean spend(int stat,long expected){
        if(stat<0||stat>=6)return false;
        int[] a=new int[6];a[stat]=1;
        return allocate(a,expected,null);
    }

    public NBTTagCompound view=new NBTTagCompound();
    boolean allocate(int[] batch,long expected,Attributes.Rules rules){
        if(!awake||revision!=expected||batch==null||batch.length!=6)return false;
        long sum=0;
        for(int i=0;i<6;i++){
            int cap=rules==null?10000000:rules.limit(i);
            if(batch[i]<0||batch[i]>0&&(long)stats[i]+batch[i]>cap)return false;
            sum+=batch[i];
        }
        if(sum<1||sum>points)return false;
        for(int i=0;i<6;i++)stats[i]+=batch[i];
        points-=(int)sum;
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
        p.points=Math.max(0,Math.min(1000000000,n.getInteger("points")));
        int[] a=n.getIntArray("stats");
        for(int i=0;i<Math.min(a.length,p.stats.length);i++)p.stats[a.length==5 && i>=3?i+1:i]=Math.min(10000000,Math.max(0,a[i]));
        p.revision=n.getLong("revision");
        p.profession=n.getString("class");
        p.title=n.getString("title");
        return p;
    }
}
