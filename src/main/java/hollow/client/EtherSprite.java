package hollow.client;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.client.resources.*;
import net.minecraft.util.ResourceLocation;

/** Derive a separate atlas entry from the current resource pack. Never edit the original sprite. */
final class EtherSprite extends TextureAtlasSprite {
    private final String base;
    private EtherSprite(String name,String base) {
        super("projecthollow:blocks/ether_"+name);
        this.base=base;
    }

    private static void add(TextureMap map,String name,String base) {
        ResourceLocation override=new ResourceLocation("projecthollow","textures/blocks/ether_"+name+".png");
        try(IResource resource=Minecraft.getMinecraft().getResourceManager().getResource(override)) {
            // A dedicated replacement uses Minecraft's standard loader, including animation metadata.
        } catch(IOException absent) { map.setTextureEntry(new EtherSprite(name,base)); }
    }

    static void register(TextureMap map) {
        for(String name:("stone dirt cobblestone sand gravel clay coarse_dirt red_sand vine fern hardened_clay "+
            "coal_ore iron_ore gold_ore diamond_ore redstone_ore lapis_ore emerald_ore").split(" ")) add(map,name,name);
        for(String name:new String[]{"granite","diorite","andesite"}) {
            add(map,name,"stone_"+name);
            add(map,"polished_"+name,"stone_"+name+"_smooth");
        }
        for(String name:new String[]{"grass","mycelium","podzol","sandstone","red_sandstone"}) {
            String root=name.equals("podzol")?"dirt_podzol":name;
            if(name.endsWith("sandstone")) {
                add(map,name,root+"_normal");
                add(map,name+"_top",root+"_top");
                add(map,name+"_bottom",root+"_bottom");
            } else {
                add(map,name,root+"_top");
                add(map,name+"_side",root+"_side");
            }
        }
        for(String species:new String[]{"oak","spruce","birch","jungle","acacia","dark_oak"}) {
            String wood=species.equals("dark_oak")?"big_oak":species;
            String key=species.equals("oak")?"":species+"_";
            add(map,key+"log","log_"+wood);
            add(map,key+"log_top","log_"+wood+"_top");
            add(map,key+"leaves","leaves_"+wood);
            add(map,species+"_planks","planks_"+wood);
        }
        add(map,"ore","stone");
        add(map,"mossy_cobblestone","cobblestone_mossy");
        add(map,"stone_bricks","stonebrick");
        add(map,"mossy_stone_bricks","stonebrick_mossy");
        add(map,"cracked_stone_bricks","stonebrick_cracked");
        add(map,"chiseled_stone_bricks","stonebrick_carved");
        add(map,"bricks","brick");
        add(map,"tall_grass","tallgrass");
        add(map,"mushroom_0","mushroom_brown");
        add(map,"mushroom_1","mushroom_red");
        int i=0;
        for(String flower:"rose blue_orchid allium houstonia tulip_red tulip_orange tulip_white tulip_pink oxeye_daisy dandelion".split(" "))
            add(map,"flower_"+i++,"flower_"+flower);
        i=0;
        for(String plant:"sunflower syringa grass fern rose paeonia".split(" ")) {
            add(map,"double_plant_"+i,"double_plant_"+plant+"_bottom");
            add(map,"double_plant_"+i+"_top","double_plant_"+plant+"_top");
            i++;
        }
        i=0;
        for(String dye:"white orange magenta light_blue yellow lime pink gray silver cyan purple blue brown green red black".split(" ")) {
            add(map,"concrete_"+i,"concrete_"+dye);
            add(map,"terracotta_"+i++,"hardened_clay_stained_"+dye);
        }
    }

    public boolean hasCustomLoader(IResourceManager resources,ResourceLocation location) { return true; }

    @Override public boolean load(IResourceManager resources,ResourceLocation location,
            Function<ResourceLocation,TextureAtlasSprite> lookup) {
        try(IResource source=resources.getResource(new ResourceLocation("minecraft","textures/blocks/"+base+".png"))) {
            BufferedImage image=ImageIO.read(source.getInputStream());
            if(image==null) throw new IOException("Bad image "+base);
            width=height=Math.min(image.getWidth(),image.getHeight());
            int[][] frame=new int[5][];
            frame[0]=image.getRGB(0,0,width,height,null,0,width);
            corrupt(frame[0]);
            setFramesTextureData(Collections.singletonList(frame));
            return false;
        } catch(IOException error) {
            throw new IllegalStateException("Cannot derive "+getIconName()+" from "+base,error);
        }
    }

    private void corrupt(int[] pixels) {
        boolean ore=base.endsWith("_ore"), crystal=getIconName().endsWith(":blocks/ether_ore");
        boolean leaf=base.startsWith("leaves_") || base.equals("grass_top") || base.equals("tallgrass")
            || base.equals("vine") || base.equals("fern") || base.startsWith("double_plant_grass") || base.startsWith("double_plant_fern");
        boolean plank=base.startsWith("planks_") || base.contains("brick");
        boolean bark=base.startsWith("log_") && !base.endsWith("_top");
        Random rng=new Random(getIconName().hashCode()*7919L);
        // Grow branching seams on a 16 texel grid, at the same visual scale for HD packs.
        int[] veins=new int[256];
        int count=crystal?6:ore?1:2;
        for(int line=0;line<count;line++) {
            boolean horizontal=plank || (!bark && rng.nextBoolean());
            int a=rng.nextInt(16), b=rng.nextInt(16), drift=rng.nextBoolean()?1:-1;
            int length=crystal?5:8+rng.nextInt(8);
            for(int j=0;j<length;j++) {
                int x=(horizontal?a:b)&15,y=(horizontal?b:a)&15;
                veins[y*16+x]=1+rng.nextInt(4);
                if(rng.nextInt(4)==0) {
                    veins[((y+1)&15)*16+((x+1)&15)]=5;
                    veins[((y+2)&15)*16+((x+1)&15)]=2;
                }
                a++;
                if(rng.nextInt(bark || plank?4:2)==0) b+=drift;
                if(rng.nextInt(4)==0) drift=-drift;
            }
        }
        for(int i=0;i<pixels.length;i++) {
            int c=pixels[i],r=c>>16&255,g=c>>8&255,b=c&255;
            int value=(r*3+g*6+b)/10;
            int v=veins[(i/width*16/height)*16+(i%width*16/width)];
            boolean mineral=ore && (Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>12 || value<90);
            if(leaf) { r=r*61/100; g=Math.min(255,g*112/100); b=b*43/100; }
            if(!mineral) {
                r=(r*52+value*10)/100+12;
                g=(g*(leaf?65:48)+value*6)/100+5;
                b=(b*58+value*14)/100+30;
                if(v!=0) {
                    int vein=v==5?0x83e7f4:v==4?0xbf88ff:v==3?0x813ee2:v==2?0x592692:0x260f45;
                    r=(r+3*(vein>>16))/4;
                    g=(g+3*(vein>>8&255))/4;
                    b=(b+3*(vein&255))/4;
                }
            }
            pixels[i]=(c&0xff000000)|(r<<16)|(g<<8)|b;
        }
    }
}
