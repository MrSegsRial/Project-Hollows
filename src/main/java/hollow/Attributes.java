package hollow;

import com.google.gson.Gson;
import java.io.Reader;
import java.util.*;

/** One immutable ordered rule set per server. Instances belong to one combatant. */
public final class Attributes {
    private static final String[] PRIMARY={"STR","AGI","VIT","END","INT","PER"};
    public enum Source { EQUIPMENT, BUFF, DEBUFF, SKILL, TITLE, CONSUMABLE, ENGINE }
    public enum Op { FLAT, PERCENT, MULTIPLY }
    public static final class Rule {
        public String id,description;
        public double base,min,max,knee;
        public Map<String,Double> weights=new TreeMap<>();
    }
    public static final class Rules {
        private final Map<String,Rule> map=new LinkedHashMap<>();
        public final double dashBase,dashFloor,dashStart,dashRate,armorK;
        private static class FileData {
            Rule[] stats;
            double dashBase=8,dashFloor=1,dashStart=10,dashRate=.035,armorK=50;
        }
        public Rules(Reader reader){
            FileData f=new Gson().fromJson(reader,FileData.class);
            dashBase=check(f.dashBase,.05,3000);
            dashFloor=check(f.dashFloor,.05,dashBase);
            dashStart=check(f.dashStart,0,1e7);
            dashRate=check(f.dashRate,0,100);
            armorK=check(f.armorK,.01,1e7);
            for(Rule r:f.stats){
                int i=map.size();
                if(i>=96 || !r.id.matches("[A-Za-z_]{1,32}") || map.containsKey(r.id)
                    || i<6 && (!PRIMARY[i].equals(r.id)||!r.weights.isEmpty())
                    || r.description==null || r.description.length()>60)throw new IllegalArgumentException(r.id);
                check(r.min,0,1e7);check(r.max,r.min,1e7);check(r.base,r.min,r.max);check(r.knee,0,1e7);
                for(Map.Entry<String,Double> e:r.weights.entrySet()){
                    if(!map.containsKey(e.getKey()))throw new IllegalArgumentException(e.getKey());
                    check(e.getValue(),-1e6,1e6);
                }
                map.put(r.id,r);
            }
            if(map.size()<6)throw new IllegalArgumentException("missing primaries");
        }
        public Set<String> ids(){return Collections.unmodifiableSet(map.keySet());}
        public int limit(int i){Rule r=map.get(PRIMARY[i]);return (int)(r.max-r.base);}
        public String description(String id){return map.get(id).description;}
        public int dashTicks(double agility){
            return (int)Math.ceil(20*Math.max(dashFloor,dashBase/(1+Math.max(0,agility-dashStart)*dashRate)));
        }
    }
    private static double check(double x,double lo,double hi){
        if(!Double.isFinite(x)||x<lo||x>hi)throw new IllegalArgumentException("out of range "+x);
        return x;
    }
    public static final class Mod {
        public final String key,id;
        public final Source source;
        public final Op op;
        public final double value;
        public final long until;
        public Mod(String key,String id,Source source,Op op,double value,long until){
            if(key.isEmpty()||key.length()>128||until<0)throw new IllegalArgumentException();
            this.key=key;this.id=id;this.source=Objects.requireNonNull(source);
            this.op=Objects.requireNonNull(op);this.until=until;
            this.value=check(value,op==Op.MULTIPLY?0:-1e6,1e6);
        }
    }
    public static final class Value {
        public final double base,flat,percent,factor,total;
        Value(double b,double f,double p,double m,Rule r){
            base=b;flat=f;percent=p;factor=m;
            double raw=(b+f)*Math.max(0,1+p)*m;
            if(r.knee>0 && raw>r.base){
                double delta=raw-r.base;
                raw=r.base+r.knee*delta/(r.knee+delta);
            }
            total=Math.max(r.min,Math.min(r.max,raw));
        }
    }
    private final Rules rules;
    private final Map<String,Mod> mods=new TreeMap<>();
    private final Map<String,Value> cache=new HashMap<>();
    private final int[] spent=new int[6];
    private long next=Long.MAX_VALUE,version;
    public Attributes(Rules rules){this.rules=rules;}
    public long version(){return version;}
    private void dirty(String id){
        version++;
        if(cache.remove(id)!=null)for(Rule r:rules.map.values())if(r.weights.containsKey(id))dirty(r.id);
    }
    public void allocations(int[] a){
        if(a.length!=6)throw new IllegalArgumentException();
        for(int i=0;i<6;i++)if(a[i]!=spent[i]){spent[i]=a[i];dirty(PRIMARY[i]);}
    }
    public void put(Mod m){
        if(!rules.map.containsKey(m.id))throw new IllegalArgumentException(m.id);
        Mod old=mods.get(m.key);
        if(old!=null&&old.id.equals(m.id)&&old.value==m.value&&old.op==m.op&&old.until==m.until&&old.source==m.source)return;
        mods.put(m.key,m);
        if(old!=null)dirty(old.id);
        dirty(m.id);if(m.until>0)next=Math.min(next,m.until);
    }
    public void remove(String key){Mod m=mods.remove(key);if(m!=null)dirty(m.id);}
    public void expire(long tick){
        if(tick<next)return;
        next=Long.MAX_VALUE;
        Iterator<Mod> it=mods.values().iterator();
        while(it.hasNext()){
            Mod m=it.next();
            if(m.until==0)continue;
            if(m.until<=tick){it.remove();dirty(m.id);}else next=Math.min(next,m.until);
        }
    }
    public Value value(String id){
        Value v=cache.get(id);
        if(v!=null)return v;
        Rule r=Objects.requireNonNull(rules.map.get(id),id);
        double b=r.base,f=0,p=0,m=1;
        for(int i=0;i<6;i++)if(PRIMARY[i].equals(id))b+=spent[i];
        for(Map.Entry<String,Double> e:r.weights.entrySet())
            b+=contribution(e);
        for(Mod mod:mods.values())if(id.equals(mod.id)){
            switch(mod.op){
                case FLAT:f+=mod.value;break;
                case PERCENT:p+=mod.value;break;
                case MULTIPLY:m=Math.min(1e9,m*mod.value);break;
            }
        }
        v=new Value(b,f,p,m,r);cache.put(id,v);return v;
    }
    private double contribution(Map.Entry<String,Double> weight){
        return weight.getValue()*(get(weight.getKey())-rules.map.get(weight.getKey()).base);
    }
    Collection<Mod> modifiers(){return Collections.unmodifiableCollection(mods.values());}
    Rule rule(String id){return rules.map.get(id);}
    Map<String,Double> contributions(String id){
        Map<String,Double> result=new LinkedHashMap<>();
        for(Map.Entry<String,Double> w:rule(id).weights.entrySet())result.put(w.getKey(),contribution(w));
        return result;
    }
    public double get(String id){return value(id).total;}
    public int dashTicks(){return rules.dashTicks(get("AGI"));}
    public static double stagger(double raw,Attributes attacker,Attributes defender){
        return check(raw,0,1e9)*(attacker==null?1:attacker.get("stagger_power"))*
                (1-Math.min(.95,defender==null?0:defender.get("stagger_resistance")));
    }
    /** Raw input before vanilla armor. Supply a server roll in [0,1). */
    public static double damage(double raw,boolean magic,Attributes a,Attributes d,double roll){
        check(raw,0,1e12);check(roll,0,1);
        String kind=magic?"magical":"physical";
        if(a!=null){
            raw*=a.get(kind+"_damage");
            if(roll<Math.min(1,a.get("critical_chance")))raw*=a.get("critical_damage");
        }
        if(d!=null){
            double resist=d.get(kind+"_resistance");
            double armor=magic?0:Math.max(0,d.get("armor")-(a==null?0:a.get("penetration")));
            raw*=Math.max(.05,(1-resist)*d.rules.armorK/(armor+d.rules.armorK));
        }
        return Math.min(1e12,raw);
    }
}
