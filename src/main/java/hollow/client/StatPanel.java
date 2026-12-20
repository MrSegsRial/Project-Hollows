package hollow.client;
import hollow.SystemProfile;
import java.util.Arrays;
import net.minecraft.nbt.NBTTagCompound;

/** Shared world-panel drawing and hit targets. */
final class StatPanel {
    interface Ink {
        void line(String label,int x,int y,int size,int rgb);
        void button(int id,int x,int y,int width,String label,boolean active);
    }
    private static final int WHITE=0xeaffff,BLUE=0x56dfff,MUTED=0x89bede;
    private static final String[] names={"Strength","Agility","Vitality","Endurance","Intelligence","Perception"};
    final int[] pending=new int[6];
    int focus,page,mode,offset;
    int sum(){int n=0;for(int p:pending)n+=p;return n;}
    void cancel(){Arrays.fill(pending,0);mode=offset=0;}
    void select(int id,SystemProfile p){
        if(id<6){
            focus=id;
            if(sum()<p.points&&p.stats[id]+pending[id]<p.view.getInteger("limit"+id))pending[id]++;
        }else if(id<12){
            focus=id-6;
            if(pending[focus]>0)pending[focus]--;
        }else if(id==12)cancel();
        else if(id==14)page=(page+1)%Math.max(1,(p.view.getInteger("size")-1)/6);
        else if(id==15){mode=2;offset=0;}
        else if(id==16){mode=offset=0;}
        else if(id==17)offset=Math.max(0,offset-7);
        else if(id==18)offset+=7;
        else if(id>=20){focus=id-20;mode=1;offset=0;}
    }
    private static String num(double v){
        if(Math.abs(v)>=100000)return Math.round(v/1000.)+"k";
        if(v==Math.rint(v))return Long.toString((long)v);
        return String.valueOf(Math.round(v*1000)/1000.);
    }
    void draw(SystemProfile p,Ink g,long tick){
        NBTTagCompound v=p.view;
        if(mode!=0){detail(p,g,tick);return;}
        g.line("LEVEL "+p.level+"    /    "+(p.points-sum())+" POINTS LEFT", -126,-120,16,BLUE);
        g.line(p.xp+" / "+p.needed+" XP    Dash "+num(v.getInteger("dashTicks")/20.)+"s",-126,-103,12,MUTED);
        g.button(14,56,-135,210,"DERIVED   "+(page+1)+"  >",false);
        for(int i=0;i<6;i++){
            int y=-83+i*29;
            g.button(20+i,-269,y-13,126,names[i],focus==i);
            g.line(num(v.getDouble("v"+i)), -100,y,14,WHITE);
            g.button(i+6,-57,y-13,27,"-",false);
            g.line("+"+pending[i],-4,y,13,BLUE);
            g.button(i,21,y-13,27,"+",false);
            int n=6+6*page+i;
            if(n<v.getInteger("size")){
                g.button(20+n,62,y-13,151,v.getString("id"+n).replace('_',' '),focus==n);
                g.line(num(v.getDouble("v"+n)),250,y,13,WHITE);
            }
        }
        g.line("Select a stat for sources    /    "+v.getString("desc"+focus),0,87,14,WHITE);
        g.line("Base "+num(v.getDouble("b"+focus))+"    Flat "+num(v.getDouble("f"+focus))+
            "    "+num(v.getDouble("p"+focus)*100)+"%    x"+num(v.getDouble("m"+focus)),0,106,14,MUTED);
        g.button(12,-266,122,128,"CANCEL",false);
        g.button(15,-128,122,213,"EFFECTS  +"+v.getInteger("buffs")+"  -"+v.getInteger("debuffs"),false);
        g.button(13,96,122,170,"CONFIRM  +"+sum(),sum()>0);
    }
    private void detail(SystemProfile p,Ink g,long tick){
        NBTTagCompound v=p.view;
        boolean status=mode==2;
        net.minecraft.nbt.NBTTagList list=v.getTagList(status?"effects":"detail"+focus,10);
        if(status){
            g.line("ACTIVE EFFECTS",0,-126,20,WHITE);
            int buffs=v.getInteger("buffs"),debuffs=v.getInteger("debuffs");
            g.line(buffs+(buffs==1?" buff":" buffs")+"     /     "+debuffs+(debuffs==1?" debuff":" debuffs"),0,-101,17,BLUE);
            g.line("Equipment is listed under each attribute",0,-76,14,MUTED);
            if(list.tagCount()==0)g.line("No active effects",0,20,18,WHITE);
        }else{
            String label=focus<6?names[focus]:v.getString("id"+focus).replace('_',' ');
            g.line(label+"     /     Final "+num(v.getDouble("v"+focus)),0,-132,18,WHITE);
            g.line((focus<6?"Permanent base ":"Derived base ")+num(v.getDouble("b"+focus))+
                (focus<6?"    ("+num(v.getDouble("default"+focus))+" start + "+p.stats[focus]+" invested)":"")+
                (focus==1?"    Dash "+v.getInteger("dashTicks")+" ticks / "+num(v.getInteger("dashTicks")/20.)+"s":""),0,-110,15,BLUE);
            g.line(v.getString("up"+focus),0,-90,15,0x83fbc2);
            g.line(v.getString("down"+focus),0,-71,15,0xff899a);
        }
        int pages=Math.max(1,(list.tagCount()+6)/7);
        offset=Math.min(offset,(pages-1)*7);
        for(int i=offset;i<Math.min(offset+7,list.tagCount());i++){
            NBTTagCompound n=list.getCompoundTagAt(i);
            long end=n.getLong("until");
            String time=end>0?"    "+num(Math.ceil(Math.max(0,end-tick)/20.))+"s":status?"    ongoing":"";
            g.line(n.getString("text")+time,0,-42+(i-offset)*23,15,i%2==0?WHITE:MUTED);
        }
        if(offset>0)g.button(17,-261,122,95,"< PREV",false);
        g.button(16,-150,122,300,"BACK TO STATS    "+(offset/7+1)+" / "+pages,false);
        if(offset+7<list.tagCount())g.button(18,166,122,95,"NEXT >",false);
    }
}
