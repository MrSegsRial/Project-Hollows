package hollow.client;

/** Plane at z=-1, in the orientation captured at activation. Local y points down. */
final class PanelSpace {
    double yaw,pitch,unit,fov,aspect,x,y,bob;
    void aim(double yaw,double pitch,double degrees,double aspect,double bob){
        this.yaw=yaw;
        this.pitch=pitch;
        this.aspect=aspect;
        this.bob=bob;
        fov=Math.tan(Math.toRadians(degrees*.5));
        unit=fov*Math.min(.77/210,.83*aspect/320);
        double h=Math.toRadians(yaw),v=Math.toRadians(pitch);
        if(Math.cos(h)*Math.cos(v)<=0){x=y=Double.NaN;return;}
        x=Math.tan(h)/unit;
        y=Math.tan(v)/Math.cos(h)/unit-bob;
    }
    boolean inside(int left,int top,int w,int h){
        return x>=left && x<left+w && y>=top && y<top+h;
    }
}
