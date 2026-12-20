package hollow;
import org.junit.Test;
import static org.junit.Assert.*;
public class DashTest {
 @Test public void directions(){
    for(int f=-1;f<=1;f++)for(int s=-1;s<=1;s++){
        double angle=Dash.angle(0,f,s),n=Math.max(1,Math.hypot(f,s));
        assertEquals(-s/n,Math.round(-Math.sin(angle)*100000)/100000.,.00001);
        assertEquals(f==0&&s==0?1:f/n,Math.cos(angle),1e-6);
        assertEquals(angle+Math.PI/2,Dash.angle(90,f,s),1e-6);
    }
 }
 @Test public void profile(){
    double[] steps={.625,1.375,1.375,.625};
    for(int t=0;t<4;t++)assertEquals(steps[t],4*(Dash.progress(t+1,4)-Dash.progress(t,4)),1e-6);
 }
 @Test public void protection(){
    Dash d=new Dash();d.active=true;
    d.age=1;assertFalse(d.protectedNow());
    d.moved=true;
    for(int i=0;i<=5;i++){d.age=i;assertEquals(i>=1&&i<=4,d.protectedNow());}
 }
 @Test public void warningWindow(){
    int[] hits={14,24};
    assertEquals(0,CombatPlan.countdown(5,hits));
    assertEquals(8,CombatPlan.countdown(6,hits));
    assertEquals(3,CombatPlan.countdown(11,hits));
    assertEquals(0,CombatPlan.countdown(14,hits));
    assertEquals(1,CombatPlan.countdown(23,hits));
 }
}
