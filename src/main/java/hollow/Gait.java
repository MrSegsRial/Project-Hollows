package hollow;

/** Convert actual horizontal travel to the rig's native clip ticks. */
final class Gait {
    static double reference(int type,String clip){
        boolean heavy=type%5==3;
        if(clip.equals("walk"))return heavy?2.1:2;
        if(heavy&&clip.equals("sprint"))return 6.2;
        if(heavy&&clip.equals("charge"))return 8.4;
        return 0;
    }

    static float advance(float phase,double distance,double reference){
        // Never turn a teleport or a displacement spike into a burst of footfalls.
        return phase+(float)Math.min(1.5,20*distance/reference);
    }

    static boolean crossed(float from,float to,int contact,int period){
        return Math.floor((from-contact)/period)<Math.floor((to-contact)/period);
    }
}
