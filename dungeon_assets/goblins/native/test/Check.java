import java.nio.file.*;
import software.bernie.geckolib3.geo.raw.pojo.Converter;
import software.bernie.geckolib3.util.json.JsonAnimationUtils;
import software.bernie.shadowed.eliotlash.molang.MolangParser;
import com.google.gson.*;
class Check {
 static String get(String f)throws Exception{return new String(Files.readAllBytes(Paths.get("assets/projecthollow/"+f)),"UTF-8");}
 public static void main(String[] args)throws Exception{
  System.out.println(Converter.fromJsonString(get("geo/goblin_fighter.geo.json")).getMinecraftGeometry()[0].getBones().length);
  MolangParser p=new MolangParser();
  for(java.util.Map.Entry<String,JsonElement> a: JsonAnimationUtils.getAnimations(new JsonParser().parse(get("animations/goblin_fighter.animation.json")).getAsJsonObject())){
   System.out.println(JsonAnimationUtils.deserializeJsonToAnimation(a,p).animationName);
  }
 }
}
