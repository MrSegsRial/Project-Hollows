package hollow;

import net.minecraft.nbt.*;
import java.util.Map;

/** Snapshot-only explanation of the same cached values used by combat. */
final class StatDetails {
    private static String number(double v){
        return java.math.BigDecimal.valueOf(v).setScale(5,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
    private static String signed(double v){return (v>0?"+":"")+number(v);}
    private static void row(NBTTagList list,String label,long until){
        NBTTagCompound n=new NBTTagCompound();
        n.setString("text",label);n.setLong("until",until);list.appendTag(n);
    }
    private static String source(Attributes.Mod m,NBTTagCompound view){
        for(int i=0;i<RingSlots.COUNT;i++)if(m.key.startsWith("artifact:"+i+":"))
            return "Ring "+(i<RingSlots.PER_HAND?"L":"R")+(1+i%RingSlots.PER_HAND)+"  "+view.getCompoundTag("slot"+i).getString("name");
        return m.source+"  "+m.key;
    }
    static void write(Attributes a,NBTTagCompound v){
        NBTTagList effects=new NBTTagList();
        int buffs=0,debuffs=0;
        for(int i=0;i<v.getInteger("size");i++){
            String id=v.getString("id"+i);
            Attributes.Rule r=a.rule(id);
            NBTTagList lines=new NBTTagList();
            v.setDouble("default"+i,r.base);
            if(i>=6){
                row(lines,"Starting value  "+number(r.base),0);
                for(Map.Entry<String,Double> w:a.contributions(id).entrySet())
                    row(lines,w.getKey()+" contribution  "+signed(w.getValue()),0);
                if(r.knee>0)row(lines,"Diminishing returns above "+number(r.base)+"   knee "+number(r.knee),0);
            }
            double up=0,down=0,inc=0,dec=0,gain=1,loss=1;
            for(Attributes.Mod m:a.modifiers()){
                if(!id.equals(m.id))continue;
                String effect;
                switch(m.op){
                    case PERCENT:
                        if(m.value>0)inc+=m.value;else dec+=m.value;
                        effect=signed(m.value*100)+"%";break;
                    case MULTIPLY:
                        if(m.value>1)gain=Math.min(1e9,gain*m.value);else loss*=m.value;
                        effect="x"+number(m.value);break;
                    default:
                        if(m.value>0)up+=m.value;else down+=m.value;
                        effect=signed(m.value);
                }
                String label=source(m,v)+"   "+effect+" "+id;
                row(lines,label,m.until);
                if(m.until>0||m.source==Attributes.Source.BUFF||m.source==Attributes.Source.DEBUFF){
                    boolean bad=m.source==Attributes.Source.DEBUFF||
                        (m.source!=Attributes.Source.BUFF&&m.value<(m.op==Attributes.Op.MULTIPLY?1:0));
                    if(bad)debuffs++;else buffs++;
                    row(effects,(bad?"[-] ":"[+] ")+label,m.until);
                }
            }
            v.setString("up"+i,"Positive   "+signed(up)+" flat    "+signed(inc*100)+"%    x"+number(gain));
            v.setString("down"+i,"Negative   "+signed(down)+" flat    "+signed(dec*100)+"%    x"+number(loss));
            row(lines,"Limits   "+number(r.min)+" to "+number(r.max),0);
            v.setTag("detail"+i,lines);
        }
        v.setTag("effects",effects);
        v.setInteger("buffs",buffs);v.setInteger("debuffs",debuffs);
        v.setInteger("dashTicks",a.dashTicks());
    }
}
