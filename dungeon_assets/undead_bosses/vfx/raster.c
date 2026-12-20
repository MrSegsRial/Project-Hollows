#include <math.h>
void draw(int n, double *a,int count,double *depth,double *rgb){
 for(int j=0;j<count;j+=3,a+=18){
  double *b=a+6,*c=a+12;
  double u=b[0]-a[0],v=b[1]-a[1],w=c[0]-a[0],z=c[1]-a[1],det=u*z-v*w;
  if(fabs(det)<1e-6)continue;
  int x1=fmin(n,ceil(fmax(a[0],fmax(b[0],c[0])))),y1=fmin(n,ceil(fmax(a[1],fmax(b[1],c[1]))));
  int x0=fmax(0,fmin(a[0],fmin(b[0],c[0]))),y0=fmax(0,fmin(a[1],fmin(b[1],c[1])));
  for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){
   double dx=x+.5-a[0],dy=y+.5-a[1],s=(dx*z-dy*w)/det,t=(dy*u-dx*v)/det,h=1-s-t;
   int i=y*n+x;
   if(s<0||t<0||h<0||a[2]*h+b[2]*s+c[2]*t>depth[i])continue;
   for(int k=0;k<3;k++)rgb[3*i+k]+=a[3+k]*h+b[3+k]*s+c[3+k]*t;
  }
 }
}
