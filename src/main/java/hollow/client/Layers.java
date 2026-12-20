package hollow.client;

/** A layer is twenty points. Slot masks are eight pixels wide. */
final class Layers {
    static final int[] HEART={0x66,0xff,0xff,0xff,0x7e,0x3c,0x18};
    static final int[] PLATE={0x42,0xe7,0xff,0x7e,0x7e,0x7e,0x7e};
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
    interface Pixel {void fill(int x,int y,int w,int h,int rgb);}
    static void row(Pixel pixel,int x,int y,long value,boolean armor){
        int[] mask=armor?PLATE:HEART;
        pixel.fill(x-1,y-1,91,9,0x061121);
        for(int slot=0;slot<10;slot++){
            for(int side=0;side<2;side++){
                int tint=color(value,slot*2+side,armor);
                for(int line=0;line<7;line++){
                    int bits=(mask[line]>>(side*4))&15;
                    if(bits==0)continue;
                    int start=Integer.numberOfTrailingZeros(bits);
                    pixel.fill(x+9*slot+side*4+start,y+line,Integer.bitCount(bits),1,tint);
                }
            }
        }
    }
    static int left(int width){return width/2-91;}
}
