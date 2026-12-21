package hollow.client;

import org.lwjgl.util.vector.Matrix4f;

/** World-space origin and orthonormal panel basis. Local layout coordinates point right and down. */
final class PanelSpace {
    enum Position { LEFT, CENTER, RIGHT }
    double cx,cy,cz,rx,ry,rz,ux,uy,uz,nx,ny,nz,unit;
    double ox,oy,oz,dx,dy,dz,x,y,bob,distance;
    boolean anchored;
    int face;

    // The inverse modelview includes the real third-person boom, collision, eye height,
    // front-camera flip, view bob and interpolated rotations. Minecraft subtracts the
    // interpolated render entity origin from world coordinates before this transform.
    void camera(Matrix4f inverse,Matrix4f projection,double bx,double by,double bz){
        ox=bx+inverse.m30;oy=by+inverse.m31;oz=bz+inverse.m32;
        double a=projection.m20/projection.m00,b=projection.m21/projection.m11;
        dx=a*inverse.m00+b*inverse.m10-inverse.m20;
        dy=a*inverse.m01+b*inverse.m11-inverse.m21;
        dz=a*inverse.m02+b*inverse.m12-inverse.m22;
        double len=Math.sqrt(dx*dx+dy*dy+dz*dz);
        dx/=len;dy/=len;dz/=len;
    }

    void place(Matrix4f inverse,Matrix4f projection,Position position,boolean firstPerson){
        double length=Math.hypot(inverse.m00,inverse.m02);
        rx=inverse.m00/length;ry=0;rz=inverse.m02/length;
        // First person opens level even when looking vertically. Third person opens
        // on the camera side of the avatar, including at steep orbit angles.
        double pitch=firstPerson?0:Math.asin(Math.max(-1,Math.min(1,dy)));
        nx=rz*Math.cos(pitch);ny=Math.sin(pitch);nz=-rx*Math.cos(pitch);
        // Screen right cross screen up points toward the viewer.
        ux=-ny*rz;uy=nx*rz-nz*rx;uz=ny*rx;
        double depth=2.35;
        double halfWidth=depth/Math.abs(projection.m00);
        double offset=(position.ordinal()-1)*halfWidth*.51;
        unit=Math.min(depth*.47/Math.abs(projection.m11)/210,halfWidth*.415/320);
        cx=ox+nx*depth+rx*offset;
        cy=oy+ny*depth;
        cz=oz+nz*depth+rz*offset;
        anchored=true;
    }

    boolean intersect(double drift){
        bob=drift;
        x=y=Double.NaN;
        double denom=dx*nx+dy*ny+dz*nz;
        double side=(cx-ox)*nx+(cy-oy)*ny+(cz-oz)*nz;
        face=side>=0?1:-1;
        if(Math.abs(denom)<1e-6)return false;
        distance=side/denom;
        if(distance<.06 || distance>12)return false;
        double a=ox-cx+distance*dx,b=oy-cy+distance*dy,c=oz-cz+distance*dz;
        x=face*(a*rx+b*ry+c*rz)/unit;
        y=-(a*ux+b*uy+c*uz)/unit-bob;
        return inside(-320,-210,640,420);
    }
    boolean inside(int left,int top,int w,int h){
        return x>=left && x<left+w && y>=top && y<top+h;
    }
}
