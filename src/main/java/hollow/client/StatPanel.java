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
    int focus,page;
    int sum(){int n=0;for(int p:pending)n+=p;return n;}
    void cancel(){Arrays.fill(pending,0);}
    void select(int id,SystemProfile p){
        if(id<6){
            focus=id;
            if(sum()<p.points&&p.stats[id]+pending[id]<p.view.getInteger("limit"+id))pending[id]++;
        }else if(id<12){
            focus=id-6;
            if(pending[focus]>0)pending[focus]--;
        }else if(id==12)cancel();
        else if(id==14)page=(page+1)%Math.max(1,(p.view.getInteger("size")-1)/6);
        else if(id>=20)focus=id-20;
    }
    private static String num(double v){
        if(Math.abs(v)>=100000)return Math.round(v/1000.)+"k";
        if(v==Math.rint(v))return Long.toString((long)v);
        return String.valueOf(Math.round(v*1000)/1000.);
    }
    void draw(SystemProfile p,Ink g){
        NBTTagCompound v=p.view;
        g.line("LEVEL "+p.level+"    /    "+(p.points-sum())+" POINTS LEFT", -126,-120,16,BLUE);
        g.line(p.xp+" / "+p.needed+" XP",-126,-103,12,MUTED);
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
        g.line(v.getString("desc"+focus),0,86,15,WHITE);
        g.line("Base "+num(v.getDouble("b"+focus)-(focus<6?p.stats[focus]:0))+
            (focus<6?"   Invested "+p.stats[focus]:"")+"   Flat "+num(v.getDouble("f"+focus))+
            "   "+num(v.getDouble("p"+focus)*100)+"%   x"+num(v.getDouble("m"+focus)),0,106,14,MUTED);
        g.button(12,-221,122,175,"CANCEL",false);
        g.button(13,4,122,217,"CONFIRM  +"+sum(),sum()>0);
    }
}
