package hollow.client;

/** Plane at z=-1, in the orientation captured at activation. Local y points down. */
final class PanelSpace {
    double yaw,pitch,unit,fov,aspect,x,y,bob;
    static double halfView(double degrees,double aspect){
        return Math.atan(Math.tan(Math.toRadians(degrees*.5))*aspect);
    }
    static float anchor(float yaw,boolean left,double degrees,double aspect){
        return yaw+(float)Math.toDegrees(halfView(degrees,aspect)*.59)*(left?-1:1);
    }
    void aim(double yaw,double pitch,double degrees,double aspect,double bob){
        this.yaw=yaw;
        this.pitch=pitch;
        this.aspect=aspect;
        this.bob=bob;
        fov=Math.tan(Math.toRadians(degrees*.5));
        unit=Math.min(fov*.77/210,Math.tan(.36*halfView(degrees,aspect))/320);
        double h=Math.toRadians(yaw),v=Math.toRadians(pitch);
        if(Math.cos(h)*Math.cos(v)<=0){x=y=Double.NaN;return;}
        x=Math.tan(h)/unit;
        y=Math.tan(v)/Math.cos(h)/unit-bob;
    }
    boolean inside(int left,int top,int w,int h){
        return x>=left && x<left+w && y>=top && y<top+h;
    }
}
