package hollow;
import java.io.*;
import static hollow.Attributes.*;
public class CoreCheck {
 public static void main(String[] args)throws Exception{
  Rules r=new Rules(new FileReader("src/main/resources/ascension/attributes.json"));
  Attributes a=new Attributes(r),b=new Attributes(r);
  assert a.dashTicks()==160;
  Value v=a.value("health");
  a.put(new Mod("slot","STR",Source.EQUIPMENT,Op.FLAT,4,0));
  a.put(new Mod("slot","STR",Source.EQUIPMENT,Op.FLAT,4,0));
  assert a.get("STR")==14&&v==a.value("health");
  a.put(new Mod("buff","STR",Source.BUFF,Op.PERCENT,.5,10));
  a.put(new Mod("title","STR",Source.TITLE,Op.MULTIPLY,2,0));
  assert a.get("STR")==42;
  a.expire(10);assert a.get("STR")==28;
  a.remove("slot");assert a.get("STR")==20;
  b.allocations(new int[]{0,1000000,2000,50,0,0});
  assert b.get("health")==4020&&b.dashTicks()==20;
  assert damage(100,false,null,b,1)<51&&damage(100,true,null,b,1)==100;
  assert damage(100,false,null,a,1)==100;
  assert stagger(100,null,b)<100;
  b.allocations(new int[]{0,10,0,0,0,0});
  assert b.dashTicks()==119;
  System.out.println("Core OK");
 }
}
