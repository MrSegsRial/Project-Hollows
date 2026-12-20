package hollow;

import com.google.gson.Gson;
import java.util.*;
import java.io.*;
import java.nio.file.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.RegistryEvent;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Artifacts {
    public static class Definition {
        public String id,name,rank;
        public String[] pool;
        public int[] positive,negative;
        public double flawless;
        void validate(){
            if(pool.length<2||new HashSet<>(Arrays.asList(pool)).size()!=pool.length||
               !Double.isFinite(flawless)||flawless<0||flawless>1)throw new IllegalArgumentException(id);
            for(String key:pool)if(!key.matches("STR|END|AGI|VIT|INT|PER"))throw new IllegalArgumentException(key);
            for(int[] range:new int[][]{positive,negative})
                if(range.length!=2||range[0]<1||range[1]<range[0]||range[1]>100000)throw new IllegalArgumentException(id);
        }
        boolean validRoll(NBTTagCompound n){
            String bonus=n.getString("bonus"),cost=n.getString("cost");
            if(!id.equals(n.getString("id"))||!bonus.matches("STR|END|AGI|VIT|INT|PER")||
               n.getInteger("value")<1||n.getInteger("value")>100000)return false;
            if(n.getBoolean("flawless"))return !n.hasKey("cost")&&!n.hasKey("penalty");
            return cost.matches("STR|END|AGI|VIT|INT|PER")&&!cost.equals(bonus)&&
                n.getInteger("penalty")>=1&&n.getInteger("penalty")<=100000;
        }
        int amount(Random rng,int[] range){return range[0]+rng.nextInt(range[1]-range[0]+1);}
        NBTTagCompound roll(Random rng,boolean perfect){
            NBTTagCompound n=new NBTTagCompound();
            n.setString("id",id);
            boolean clean=perfect||rng.nextDouble()<flawless;
            n.setBoolean("flawless",clean);
            n.setString("bonus",pool[rng.nextBoolean()?0:rng.nextInt(pool.length)]);
            n.setInteger("value",perfect?positive[1]:amount(rng,positive));
            if(!clean){
                List<String> other=new ArrayList<>(Arrays.asList("STR","END","AGI","VIT","INT","PER"));
                other.removeAll(Arrays.asList(pool));
                if(other.isEmpty())throw new IllegalArgumentException(id);
                n.setString("cost",other.get(rng.nextInt(other.size())));
                n.setInteger("penalty",amount(rng,negative));
            }
            return n;
        }
    }
    private static final String KEY="AscensionArtifact";
    private static final Map<String,Ring> items=new LinkedHashMap<>();
    static Definition[] defaults(){
        try(Reader in=new InputStreamReader(Artifacts.class.getResourceAsStream("/ascension/artifacts.json"),"UTF-8")){
            return new Gson().fromJson(in,Definition[].class);
        }catch(IOException ex){throw new IllegalStateException(ex);}
    }
    static void configure(File dir){
        Path file=dir.toPath().resolve("ascension-artifacts.json");
        try(InputStream in=Artifacts.class.getResourceAsStream("/ascension/artifacts.json")){
            if(!Files.exists(file))Files.copy(in,file);
            Map<String,Definition> defs=new HashMap<>();
            try(Reader reader=Files.newBufferedReader(file)){
                for(Definition d:new Gson().fromJson(reader,Definition[].class)){
                    d.validate();
                    if(d.pool.length>=6||defs.put(d.id,d)!=null)throw new IllegalArgumentException(d.id);
                }
            }
            for(Definition fixed:defaults()){
                Definition d=defs.remove(fixed.id);
                if(d==null||!fixed.rank.equals(d.rank)||!fixed.name.equals(d.name))throw new IllegalArgumentException(fixed.id);
                items.put(d.id,new Ring(d));
            }
            if(!defs.isEmpty())throw new IllegalArgumentException(defs.keySet().toString());
        }catch(IOException ex){throw new IllegalStateException(ex);}
    }
    @SubscribeEvent public static void register(RegistryEvent.Register<Item> e){
        for(Ring ring:items.values())e.getRegistry().register(ring);
    }
    public static Collection<Ring> all(){return Collections.unmodifiableCollection(items.values());}
    public static ItemStack create(String id,Random rng,boolean perfect){
        Ring ring=Objects.requireNonNull(items.get(id),id);
        ItemStack stack=new ItemStack(ring);
        stack.setTagInfo(KEY,ring.def.roll(rng,perfect));return stack;
    }
    public static NBTTagCompound read(ItemStack s){return s.getSubCompound(KEY);}
    public static final class Ring extends Item {
        public final Definition def;
        Ring(Definition d){
            def=d;setRegistryName("projecthollow",d.id);setTranslationKey("projecthollow."+d.id);
            setMaxStackSize(1);setCreativeTab(CreativeTabs.COMBAT);
        }
        @Override public String getItemStackDisplayName(ItemStack s){return def.name;}
        @Override public void onUpdate(ItemStack s,World world,Entity e,int slot,boolean held){
            if(!world.isRemote&&read(s)==null)s.setTagInfo(KEY,def.roll(world.rand,false));
        }
    }
    static void equip(EntityPlayerMP p,Attributes stats){
        ItemStack s=p.getHeldItemOffhand();
        if(s.getItem() instanceof Ring){
            Ring ring=(Ring)s.getItem();
            NBTTagCompound n=read(s);
            if(n==null){n=ring.def.roll(p.world.rand,false);s.setTagInfo(KEY,n);}
            if(ring.def.validRoll(n)){
                apply(stats,"bonus",n.getString("bonus"),n.getInteger("value"));
                apply(stats,"cost",n.getString("cost"),-n.getInteger("penalty"));return;
            }
        }
        stats.remove("artifact:bonus");stats.remove("artifact:cost");
    }
    private static void apply(Attributes stats,String slot,String id,int value){
        if(!id.matches("STR|END|AGI|VIT|INT|PER")||Math.abs((long)value)>100000||value==0){
            stats.remove("artifact:"+slot);return;
        }
        stats.put(new Attributes.Mod("artifact:"+slot,id,Attributes.Source.EQUIPMENT,Attributes.Op.FLAT,value,0));
    }
}
