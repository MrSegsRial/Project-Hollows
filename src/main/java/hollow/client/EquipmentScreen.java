package hollow.client;
import hollow.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.Slot;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid="projecthollow",value=Side.CLIENT)
public final class EquipmentScreen extends GuiInventory {
    EquipmentScreen(EntityPlayerSP player){super(player);}
    @SubscribeEvent public static void join(EntityJoinWorldEvent event){
        if(event.getEntity() instanceof EntityPlayerSP)RingSlots.attach((EntityPlayerSP)event.getEntity());
    }
    @SubscribeEvent public static void inventory(GuiOpenEvent event){
        EntityPlayerSP p=Minecraft.getMinecraft().player;
        if(p!=null&&event.getGui()!=null&&event.getGui().getClass()==GuiInventory.class&&!p.capabilities.isCreativeMode){
            RingSlots.attach(p);event.setGui(new EquipmentScreen(p));
        }
    }
    protected boolean hasClickedOutside(int x,int y,int left,int top){
        if(x>=left+176&&x<left+230&&y>=top+14&&y<top+105)return false;
        return super.hasClickedOutside(x,y,left,top);
    }
    static int tint(String tier){
        switch(tier.charAt(0)){
            case 'F':return 0xffeeeeee;
            case 'E':return 0xff79df7c;
            case 'D':return 0xff59ceff;
            case 'C':return 0xff938aff;
            case 'B':return 0xffd481ff;
            case 'A':return 0xffffb851;
            default:return 0xffff5368;
        }
    }
    protected void drawGuiContainerBackgroundLayer(float partial,int mx,int my){
        super.drawGuiContainerBackgroundLayer(partial,mx,my);
        int x=guiLeft+176,y=guiTop+14;
        drawRect(x,y,x+54,y+91,0xff141414);
        drawRect(x,y+1,x+53,y+90,0xff555555);
        drawRect(x,y+1,x+51,y+88,0xffffffff);
        drawRect(x,y+3,x+49,y+86,0xffc6c6c6);
        fontRenderer.drawString("L",x+13,y+8,0x404040);
        fontRenderer.drawString("R",x+35,y+8,0x404040);
        for(Slot s:inventorySlots.inventorySlots)if(s instanceof RingSlots.Socket){
            int a=guiLeft+s.xPos,b=guiTop+s.yPos;
            int c=s.getStack().getItem() instanceof Artifacts.Ring?tint(((Artifacts.Ring)s.getStack().getItem()).def.rank):0xff555555;
            drawRect(a-2,b-2,a+18,b+18,0xffffffff);
            drawRect(a-2,b-2,a+17,b+17,c);
            drawRect(a,b,a+16,b+16,0xff777777);
        }
        GlStateManager.color(1,1,1,1);
    }
}
