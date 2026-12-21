package hollow.client;

import hollow.MoltenFist;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class MoltenRenderer extends TileEntityItemStackRenderer {
    @SubscribeEvent public static void register(ModelRegistryEvent e){
        ModelLoader.setCustomModelResourceLocation(MoltenFist.ITEM,0,new ModelResourceLocation(MoltenFist.ITEM.getRegistryName(),"inventory"));
        MoltenFist.ITEM.setTileEntityItemStackRenderer(new MoltenRenderer());
    }
    private static long time(){
        Minecraft mc=Minecraft.getMinecraft();
        return mc.world==null?0:mc.world.getTotalWorldTime();
    }
    @SubscribeEvent public static void tip(ItemTooltipEvent e){
        if(e.getItemStack().getItem()!=MoltenFist.ITEM)return;
        e.getToolTip().add("§6"+MoltenFist.RANK+"  •  Crystal gauntlet");
        e.getToolTip().add("§cHeat  "+MoltenFist.heat(e.getItemStack(),time())+" / 100");
        e.getToolTip().add("§7Use  •  Fire Fist Barrage");
        e.getToolTip().add("§7Sneak + use on ground  •  Meteor Impact (60+)");
    }
    @SubscribeEvent public static void gauge(net.minecraftforge.client.event.RenderGameOverlayEvent.Post e){
        Minecraft mc=Minecraft.getMinecraft();
        if(e.getType()!=net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType.ALL||
                mc.player==null||mc.gameSettings.hideGUI||mc.player.getHeldItemMainhand().getItem()!=MoltenFist.ITEM)return;
        int h=MoltenFist.heat(mc.player.getHeldItemMainhand(),time());
        int x=e.getResolution().getScaledWidth()-78,y=e.getResolution().getScaledHeight()-34;
        if(x<203)y-=50;
        net.minecraft.client.gui.Gui.drawRect(x-3,y-3,x+68,y+16,0xb3171018);
        mc.fontRenderer.drawStringWithShadow("HEAT  "+h,x,y,h>=60?0xffffad42:0xffe6d9c9);
        net.minecraft.client.gui.Gui.drawRect(x,y+10,x+64,y+13,0xff47313c);
        if(h>0)net.minecraft.client.gui.Gui.drawRect(x,y+10,x+64*h/100,y+13,h>=60?0xffff4516:0xffb5282f);
        net.minecraft.client.gui.Gui.drawRect(x+38,y+9,x+39,y+14,0xffffd780);
    }
    private BufferBuilder buf;
    private double heat;
    private int core,glass;
    private void vertex(double x,double y,double z,int rgb,double light){
        buf.pos(x,y,z).color(Math.min(255,(int)((rgb>>16&255)*light)),Math.min(255,(int)((rgb>>8&255)*light)),Math.min(255,(int)((rgb&255)*light)),255).endVertex();
    }
    // Bevelled cross sections along the forearm, with taper and asymmetric tips.
    private static final double[] X={-.66,.66,1,1,.66,-.66,-1,-1,-.66};
    private static final double[] Z={1,1,.62,-.62,-1,-1,-.62,.62,1};
    private static final double[] SHADE={1,1.25,.77,.52,.58,.69,.84,1.12};
    private void band(double x,double y,double z,double w,double d,double h,double taper,double shift,double lean,int col){
        for(int i=0;i<8;i++){
            double l=SHADE[i];
            for(int j=0;j<4;j++){
                int k=i+(j==1||j==2?1:0);
                boolean top=j>=2;
                double s=top?taper:1;
                vertex(x+w*s*X[k]+(top?shift:0),y+(top?h:0),z+d*s*Z[k]+(top?lean:0),col,l*(top?1.05:.76));
            }
            for(int j=0;j<4;j++){
                int k=i+(j==2?1:0);
                double s=j==1||j==2?taper:0;
                vertex(x+shift+w*s*X[k],y+h,z+lean+d*s*Z[k],col,1.18);
            }
        }
    }
    private void shard(double x,double y,double z,double w,double h,double lean){
        band(x,y,z,w,w*.75,h*.55,.81,lean*.45,.22,glass);
        band(x+lean*.45,y+h*.55,z+.22,w*.81,w*.61,h*.45,.015,lean*.55,.18,glass);
        band(x,y,z+w*.76,w*.23,.11,h*.87,.02,lean*.85,.08,core);
    }
    private void draw(){
        int iron=0x353040,gold=0xcf8040;
        band(0,-8,0,4.35,3.65,7,.82,0,0,0x201c29);
        for(int i=0;i<3;i++){
            double w=4.66-i*.32,y=-8+2.23*i;
            band(0,y,0,w,w*.82,1.85,.93,0,0,iron);
            band(0,y+.2,0,w+.08,w*.82+.08,.25,1,0,0,i==0?gold:core);
        }
        band(0,-2,0,4,3.1,6.6,1.07,0,0,0x241925);
        for(int i=-1;i<=1;i+=2){
            shard(i*3.55,-6,1.2,1.13,6.6,i*2.05);
            shard(i*3.8,-2,1.3,1.13,6.2,i*1.65);
        }
        for(int i=0;i<4;i++){
            double x=(i-1.5)*2.21,y=3.9-Math.abs(x)*.25;
            band(x,y,-.22,1.07,3,3.25,.94,0,0,iron);
            band(x,y+.43,-.22,1.11,3.04,.39,1,0,0,gold);
            shard(x,y+.85,1.35,1.05,3.9-Math.abs(x)*.24,x*.12);
            band(x,y-1,-2.1,1.02,1.6,2,1,0,0,0x534053);
        }
        band(-4.4,-.66,-1,1.48,1.96,4.2,.88,.42,-1.22,iron);
        shard(-4.55,.16,.22,1.16,3.83,.31);
        for(int i=-1;i<=1;i+=2){
            band(0,-3,3.18,.28,.28,4,1,i*3.5,0,gold);
            band(i*3.5,1,3.18,.28,.28,3,1,-i*3.5,0,gold);
            shard(i*2.28,-3,3.18,.83,5.4,i*.96);
        }
        band(0,-4.5,3.6,.12,.12,5.2,16,0,.24,glass);
        band(0,.7,3.84,1.92,1.92,3.78,.01,0,0,glass);
        band(0,-2.45,5.16,.06,.06,3.2,13,0,0,core);
        band(0,.75,5.16,.78,.78,2.26,.01,0,0,core);
    }
    @Override public void renderByItem(ItemStack stack,float partial){
        long t=time();
        heat=MoltenFist.heat(stack,t)/100.;
        double pulse=heat*(.93+.07*Math.sin((t+partial)*.38));
        glass=((int)(96+159*pulse)<<16)|0x091c;
        core=((int)(205+50*heat)<<16)|((int)(30+208*pulse)<<8)|(int)(9+100*pulse);
        boolean lit=GL11.glIsEnabled(GL11.GL_LIGHTING),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE);
        GlStateManager.pushMatrix();
        try{
            GlStateManager.translate(.5,.5,.5);
            GlStateManager.scale(.0625,.0625,.0625);
            GlStateManager.disableLighting();GlStateManager.disableTexture2D();GlStateManager.disableCull();
            buf=Tessellator.getInstance().getBuffer();
            buf.begin(GL11.GL_QUADS,DefaultVertexFormats.POSITION_COLOR);
            draw();
            Tessellator.getInstance().draw();
        }finally{
            GlStateManager.enableTexture2D();
            if(cull)GlStateManager.enableCull();
            if(lit)GlStateManager.enableLighting();
            GlStateManager.color(1,1,1,1);
            GlStateManager.popMatrix();
        }
    }
}
