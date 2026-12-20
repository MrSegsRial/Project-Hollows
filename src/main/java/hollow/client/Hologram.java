package hollow.client;

import hollow.client.vfx.DynamicStrip;
import java.awt.*;
import java.awt.image.BufferedImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import static hollow.client.SystemClient.*;
import static org.lwjgl.opengl.GL11.*;

/** One glyph atlas, one perspective plane, shared button layout for drawing and picking. */
final class Hologram {
    static final int ICE=0xeaffff,BLUE=0x56dfff,MUTED=0x89bede,RED=0xff5970;
    private static final String[] names={"STATUS","SKILLS","QUESTS","TITLES","INVENTORY","SETTINGS"};
    private static final String[] opening={"Next opening: Left","Next opening: Center","Next opening: Right"};
    private static final String[] modes={"LOW","HIGH","ULTRA"};
    private static final int[] advance=new int[128];
    private static DynamicTexture atlas;
    private static float opacity;
    private static long time;
    private static int focus;
    private static double phase;
    private static final DynamicStrip.Station wave=f->{
        double x=580*f-290,y=-204+Math.sin(f*41+phase)*1.5+Math.sin(f*171-phase)*2;
        glVertex2d(x,y);
        glVertex2d(x,y+1.4);
    };

    static void init(){
        BufferedImage image=new BufferedImage(1024,512,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif",Font.PLAIN,46));
        g.setColor(Color.WHITE);
        for(int i=32;i<127;i++){
            advance[i]=g.getFontMetrics().charWidth(i);
            g.drawString(Character.toString((char)i),(i%16)*64+3,(i/16)*64+48);
        }
        g.dispose();
        atlas=new DynamicTexture(image);
        atlas.setBlurMipmap(true,false);
    }


    private static void color(int rgb,double a){
        glColor4d((rgb>>16&255)/255.,(rgb>>8&255)/255.,(rgb&255)/255.,a*opacity);
    }
    private static void rect(double x,double y,double w,double h,int c,double a){
        color(c,a);
        glBegin(GL_QUADS);
        glVertex2d(x,y);glVertex2d(x+w,y);glVertex2d(x+w,y+h);glVertex2d(x,y+h);
        glEnd();
    }
    private static void frame(double x,double y,double w,double h,double t,int c,double a){
        rect(x,y,w,t,c,a);rect(x,y+h-t,w,t,c,a);
        rect(x,y,t,h,c,a);rect(x+w-t,y,t,h,c,a);
    }
    private static int glyph(char c){return c<32 || c>126?'?':c;}
    private static void text(String s,double cx,double cy,double size,int c){
        double width=0;
        for(int i=0;i<s.length();i++)width+=advance[glyph(s.charAt(i))]+2;
        double k=Math.min(size/46,540/Math.max(1,width));
        glEnable(GL_TEXTURE_2D);
        for(int layer=quality>0 && size>=21?1:0;layer>=0;layer--){
            double x=cx-width*k/2-3*k,y=cy-31*k;
            color(c,layer==0?1:.19);
            glBegin(GL_QUADS);
            for(int i=0;i<s.length();i++){
                int id=glyph(s.charAt(i));
                double u=(id%16)/16.,v=(id/16)/8.,d=64*k,l=x-layer*2,r=x+d+layer*2;
                glTexCoord2d(u,v);glVertex2d(l,y-layer*2);
                glTexCoord2d(u+.0625,v);glVertex2d(r,y-layer*2);
                glTexCoord2d(u+.0625,v+.125);glVertex2d(r,y+d+layer*2);
                glTexCoord2d(u,v+.125);glVertex2d(l,y+d+layer*2);
                x+=(advance[id]+2)*k;
            }
            glEnd();
        }
        glDisable(GL_TEXTURE_2D);
    }

    private static void button(int i,int x,int y,int w,int h,String label,boolean active){
        boolean hot=plane.inside(x,y,w,h);
        if(hot)focus=i;
        boolean lit=active || hot || (selected==i && time-flash<240);
        rect(x,y,w,h,lit?0x158aca:0x0c426c,lit?.72:.48);
        frame(x,y,w,h,lit?2:1.2,lit?ICE:BLUE,lit?1:.6);
        rect(x,y,3,h,BLUE,lit?1:.45);
        if(hot)frame(x-4,y-4,w+8,h+8,1,BLUE,.65);
        text(label,x+w*.5,y+h*.5,h==26?Math.min(16,w*1.5/Math.max(1,label.length())):20,lit?ICE:0xbdeaff);
    }

    private static void diamond(int x,int y,int r){
        glBegin(GL_QUADS);
        glVertex2i(x,y-r);glVertex2i(x+r,y);glVertex2i(x,y+r);glVertex2i(x-r,y);
        glEnd();
    }

    private static void shell(){
        rect(-320,-210,640,420,0x02112b,.89);
        rect(-314,-204,628,408,0x06244b,.41);
        if(quality>0){
            for(int j=1;j<6;j++)frame(-320-j*2,-210-j*2,640+j*4,420+j*4,2,BLUE,.15/j);
            for(int y=-204;y<204;y+=6)rect(-312,y,624,1,BLUE,.047);
            double scan=(time%4200)/4200.*400-200;
            rect(-312,scan,624,1.4,BLUE,.21);
            for(int i=0;i<quality*45;i++){
                int n=(int)(time/100)*173+i*13171;
                rect(Math.floorMod(n,610)-305,Math.floorMod(n*71,396)-198,2+(n&7),1,ICE,.095);
            }
            if(quality==2 || time%2400<180){
                phase=time*.025;
                color(ICE,.7);
                DynamicStrip.draw(96,wave);
            }
        }
        frame(-320,-210,640,420,2,BLUE,.9);
        frame(-313,-203,626,406,1.2,BLUE,.5);
        for(int xs=-1;xs<=1;xs+=2)for(int ys=-1;ys<=1;ys+=2){
            rect(xs*322,ys*212,-xs*50,-ys*4,ICE,1);
            rect(xs*322,ys*212,-xs*4,-ys*32,ICE,1);
            rect(xs*329,ys*188,-xs*2,-ys*64,BLUE,.85);
        }
        for(int side=-1;side<=1;side+=2){
            color(BLUE,.85);
            diamond(side*254,-162,6);
            diamond(side*267,-162,3);
            rect(side*193,-163,side*51,1.5,BLUE,.65);
            for(int j=0;j<3;j++){
                rect(side*(300-6*j),-189,side*2,14-j*3,ICE,.7);
                rect(side*(300-6*j),189,side*2,-14+j*3,ICE,.7);
            }
            if(quality>0){
                double y=145*Math.sin(time*.0018)*side;
                rect(side*320,y-24,-side*2,48,ICE,.94);
                rect(side*325,y-24,-side*10,48,BLUE,.14);
            }
        }
        if(page==Page.STATUS||page==Page.INVENTORY)return;
        rect(-265,-121,530,1.5,BLUE,.6);
        rect(-265,146,530,1.4,BLUE,.55);
        rect(-42,-122,84,3,ICE,.95);
    }

    static final StatPanel stats=new StatPanel();
    static final StatPanel.Ink ink=new StatPanel.Ink(){
        public void line(String s,int x,int y,int size,int rgb){text(s,x,y,size,rgb);}
        public void button(int id,int x,int y,int w,String label,boolean on){
            Hologram.button(id,x,y,w,26,label,on);
        }
    };
    private static void content(long age){
        boolean notice=page==Page.NOTICE;
        text(notice?"N O T I F I C A T I O N":page==Page.HOME?"S Y S T E M":page.name(),0,-162,31,ICE);
        if(notice){
            if(age>420)text("FIRST DEATH DETECTED",0,-82,17,RED);
            if(age>680)text("You have awakened.",0,-35,33,ICE);
            if(age>970)text("Welcome to the System.",0,36,23,BLUE);
            if(age>1200)button(0,-112,81,224,46,"ENTER",false);
        }else if(page==Page.HOME){
            for(int i=0;i<6;i++)button(i,-265+(i%2)*282,-96+i/2*78,248,58,names[i],false);
        }else if(page==Page.INVENTORY){
            text("LEFT HAND",-140,-130,17,BLUE);
            text("RIGHT HAND",140,-130,17,BLUE);
            for(int i=0;i<hollow.RingSlots.COUNT;i++){
                int x=i<hollow.RingSlots.PER_HAND?-273:7,y=-100+i%hollow.RingSlots.PER_HAND*68;
                net.minecraft.nbt.NBTTagCompound n=profile.view.getCompoundTag("slot"+i);
                boolean filled=n.hasKey("name");
                String title=filled?n.getString("rank")+"   "+n.getString("name"):"[ Empty ]";
                button(i,x,y,266,26,(i%hollow.RingSlots.PER_HAND+1)+"   "+title,false);
                if(filled)text(n.getBoolean("valid")?n.getString("effect"):"Inactive roll",x+133,y+43,16,MUTED);
            }
            net.minecraft.item.ItemStack held=mc.player.getHeldItemMainhand();
            text(held.getItem() instanceof hollow.Artifacts.Ring?"Ready   /   "+held.getDisplayName():"Select a ring in your hotbar",0,118,16,ICE);
            text(profile.view.getInteger("waiting")>0?"Free inventory space to reclaim "+profile.view.getInteger("waiting")+" retired rings":mc.player.inventory.getFirstEmptyStack()<0?"Inventory full  /  Free a space before removal":
                "Select an empty slot to equip or a filled slot to remove",0,141,14,BLUE);
        }else if(page==Page.STATUS){
            stats.draw(profile,ink,mc.world.getTotalWorldTime());
        }else if(page==Page.SETTINGS){
            button(3,-150,85,300,44,opening[position.ordinal()],false);
            text("Visual quality",0,-59,23,ICE);
            for(int i=0;i<3;i++)button(i,-256+i*178,20,156,54,modes[i],quality==i);
        }else{
            text("Not yet available",0,-28,26,ICE);
            text("This module is offline.",0,31,18,MUTED);
        }
        text(notice?"AIM  /  LEFT CLICK TO ENTER":page==Page.HOME?"LEFT CLICK   Select       RIGHT CLICK   Close":"RIGHT CLICK   Back",0,175,16,BLUE);
    }

    static void draw(long clock,double bx,double by,double bz){
        time=clock;
        long age=time-start;
        double t=Math.min(1,age/390.);
        if(closing!=0)t=Math.min(t,Math.max(0,1-(time-closing)/270.));
        opacity=(float)(t*t*(3-2*t));
        focus=-1;
        int mode=glGetInteger(GL_MATRIX_MODE);
        int unit=glGetInteger(org.lwjgl.opengl.GL13.GL_ACTIVE_TEXTURE);
        glPushAttrib(GL_ALL_ATTRIB_BITS);
        glMatrixMode(GL_MODELVIEW);glPushMatrix();
        try{
            net.minecraft.client.renderer.OpenGlHelper.setActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE1);
            glDisable(GL_TEXTURE_2D);
            net.minecraft.client.renderer.OpenGlHelper.setActiveTexture(org.lwjgl.opengl.GL13.GL_TEXTURE0);
            glDisable(GL_FOG);glDisable(GL_CULL_FACE);glDisable(GL_LIGHTING);
            glEnable(GL_DEPTH_TEST);glDepthFunc(GL_LEQUAL);glDepthMask(false);
            glDisable(GL_ALPHA_TEST);glDisable(GL_TEXTURE_2D);
            glEnable(GL_BLEND);glBlendFunc(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA);
            glBindTexture(GL_TEXTURE_2D,atlas.getGlTextureId());
            glTranslated(plane.cx-bx,plane.cy-by,plane.cz-bz);
            matrix.clear();
            matrix.put((float)plane.rx).put((float)plane.ry).put((float)plane.rz).put(0);
            matrix.put((float)plane.ux).put((float)plane.uy).put((float)plane.uz).put(0);
            matrix.put((float)-plane.nx).put((float)-plane.ny).put((float)-plane.nz).put(0);
            matrix.put(0).put(0).put(0).put(1).flip();
            glMultMatrix(matrix);
            glScaled(plane.face*plane.unit,-plane.unit,plane.unit);
            glTranslated(0,plane.bob,0);
            glScaled(.75+.25*opacity,.025+.975*opacity,1);
            shell();
            if(t>=1){
                content(age);
                hover=focus;
                if(plane.inside(-320,-210,640,420)){
                    glTranslated(plane.x,plane.y,0);
                    double r=focus<0?4:6;
                    for(int side=-1;side<=1;side+=2){
                        rect(side*r,-1,side*6,2,ICE,.98);
                        rect(-1,side*r,2,side*6,ICE,.98);
                    }
                    if(focus>=0){color(BLUE,1);diamond(0,0,2);}
                }
            }
        }finally{
            glPopMatrix();glMatrixMode(mode);
            glPopAttrib();
            net.minecraft.client.renderer.OpenGlHelper.setActiveTexture(unit);
        }
    }
}
