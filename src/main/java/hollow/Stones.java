package hollow;

import net.minecraft.item.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.Random;

@Mod.EventBusSubscriber(modid="projecthollow")
public final class Stones extends Item {
    public static final Stones[] items=new Stones[36];
    private static final int[] prices={10,20,40,80,150,300,600,1200,2500,5000,10000,20000,50000,100000,250000,500000,1000000,2500000};
    public final int index,price;
    public final String rank;
    public final boolean boss;
    private final int chance,min,max;
    static void init(Configuration cfg){
        for(int i=0;i<items.length;i++)items[i]=new Stones(i,cfg);
    }
    private Stones(int i,Configuration cfg){
        index=i;boss=i>=18;rank=MonsterXP.ranks.get(i%18);
        String id="essence_"+(boss?"boss_":"")+rank.toLowerCase(java.util.Locale.ROOT).replace("+","p");
        setRegistryName("projecthollow",id);setTranslationKey("projecthollow."+id);
        setMaxStackSize(64);setCreativeTab(CreativeTabs.MATERIALS);
        String section="stones."+id;
        price=cfg.getInt("gold",section,prices[i%18]*(boss?5:1),1,Integer.MAX_VALUE,"Gold per stone");
        chance=cfg.getInt("chance",section,boss?100:60,0,100,"Boss failures still award one");
        min=cfg.getInt("minimum",section,1,1,64,"Minimum quantity");
        max=cfg.getInt("maximum",section,boss?1:2,min,64,"Maximum quantity");
    }
    @SubscribeEvent public static void register(RegistryEvent.Register<Item> e){
        for(Stones s:items)e.getRegistry().register(s);
    }
    public static ItemStack roll(String rank,boolean boss,String name,Random rng){
        int i=MonsterXP.ranks.indexOf(rank);
        if(i<0||boss&&(name==null||name.trim().isEmpty()||name.length()>96))throw new IllegalArgumentException();
        Stones s=items[i+(boss?18:0)];
        int n=rng.nextInt(100)<s.chance?s.min+rng.nextInt(s.max-s.min+1):boss?1:0;
        if(n==0)return ItemStack.EMPTY;
        ItemStack result=new ItemStack(s,n);
        if(boss)result.getOrCreateSubCompound("Essence").setString("Engraving",name);
        return result;
    }
    public static String engraving(ItemStack stack){
        return stack.getSubCompound("Essence")==null?"":stack.getSubCompound("Essence").getString("Engraving");
    }
    @Override public String getItemStackDisplayName(ItemStack stack){
        String mark=engraving(stack);
        return super.getItemStackDisplayName(stack)+(mark.isEmpty()?"":" - "+mark);
    }
    public static void award(EntityPlayerMP p,String rank,boolean boss,String name){
        if(!p.getServerWorld().isCallingFromMinecraftThread()||p.connection.player!=p||p.hasDisconnected())throw new IllegalStateException();
        ItemStack s=roll(rank,boss,name,p.getRNG());
        if(!s.isEmpty())p.inventory.placeItemBackInInventory(p.world,s);
    }
}
