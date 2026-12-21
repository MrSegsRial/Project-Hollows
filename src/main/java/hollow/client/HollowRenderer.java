package hollow.client;

import hollow.*;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import static org.lwjgl.opengl.GL11.*;

public final class HollowRenderer extends ProjectHollow.Proxy {
    @Override public void system(hollow.SystemProfile p,boolean welcome){SystemClient.receive(p,welcome);}
    public void gate(GateStatus m){
        Minecraft.getMinecraft().addScheduledTask(()->BossHud.receive(m));
    }
    public Object equipment(net.minecraft.entity.player.EntityPlayer p){return new EquipmentScreen((net.minecraft.client.entity.EntityPlayerSP)p);}
    public void models() { SystemClient.init(); BossHud.init(); net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(Portal.class,GateRender::new); LegionRender.install(); JudgeRender.install(); DodgeClient.init(); MinecraftForge.EVENT_BUS.register(this); }
    public void defense(int k,int t,int w){Minecraft.getMinecraft().addScheduledTask(()->DodgeClient.signal(k,t,w));}
    public void slowed(int[] ids,int tint){DodgeClient.receive(ids,tint);}
    @SubscribeEvent public void sky(RenderWorldLastEvent e){
        Minecraft mc=Minecraft.getMinecraft();
        if(mc.player==null)return;
        for(Entity a:mc.world.loadedEntityList)if(a instanceof Annaza && ((Annaza)a).owner!=null && mc.player.getDistance(a)<96){
            HollowSky.draw(Math.min(1,(96-mc.player.getDistance(a))/24),((Annaza)a).second()?1:0,mc.player.ticksExisted);
            return;
        }
    }
}
