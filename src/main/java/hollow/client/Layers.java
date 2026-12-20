package hollow.client;

/** A layer is twenty points. Sprites use Minecraft 1.12 icons.png coordinates. */
final class Layers {
    private static final int[] COLORS={0xff565e,0xffab42,0xffea75,0x43e09d,0x43caff,0xab87ff,0xff82d6};
    static long points(double amount){return amount>0?(long)Math.ceil(amount):0;}
    static long layer(long points){return points<=0?0:1+(points-1)/20;}
    static int tint(long layer,boolean armor){
        if(layer<=0)return 0x334052;
        if(armor&&layer==1)return 0xddebfa;
        return COLORS[(int)((layer-1)%COLORS.length)];
    }
    static int color(long points,int half,boolean armor){
        long layer=layer(points);
        return tint(points>0&&half<1+(points-1)%20?layer:layer-1,armor);
    }
    interface Sprite {void draw(int x,int y,int u,int v,int width,int tint);}
    static void row(Sprite sprite,int x,int y,long value,boolean armor,int status){
        long top=layer(value);
        int remainder=value==0?0:(int)((value-1)%20)+1;
        int v=armor?9:(status&4)!=0?45:0;
        for(int slot=0;slot<10;slot++){
            int left=x+slot*8;
            sprite.draw(left,y,16,v,9,0xffffff);
            int fill=remainder-2*slot;
            if(top>1&&fill<2)fill(sprite,left,y,v,armor,top-1,false,status);
            if(fill>0)fill(sprite,left,y,v,armor,top,fill==1,status);
        }
    }
    private static void fill(Sprite sprite,int x,int y,int v,boolean armor,long layer,boolean half,int status){
        int u=armor?34:(status&2)!=0?124:(status&1)!=0?88:layer==1?52:70;
        int rgb=layer==1?0xffffff:tint(layer,armor);
        // The vanilla half armor sprite includes an empty right side. Keep the lower tier visible.
        int width=armor&&half&&layer>1?5:9;
        if(half)u+=armor?-9:9;
        sprite.draw(x,y,u,v,width,rgb);
    }
    static int left(int width){return width/2-91;}
}
