package hollow;

final class FurnaceClock {
    static int heat(int start,long elapsed){
        if(start<=0||elapsed>=560)return 0;
        return Math.max(0,Math.min(start,100)-(int)(Math.max(60,elapsed)-60)/5);
    }
}
