#include <cmath>
#include <algorithm>
#include <vector>
using namespace std;
extern "C" void paint(int w,int count,double* faces,int* tile,unsigned char* skin,unsigned char* rgb,unsigned char* glow){
 vector<double> z(w*w,1e9);
 for(int f=0;f<count;f++){
 double *p=faces+f*9,x=p[0],y=p[1],a=p[3]-x,b=p[4]-y,c=p[6]-x,d=p[7]-y,e=p[5]-p[2],h=p[8]-p[2];
 double det=a*d-b*c;
 if(det<1e-9)continue;
 double nx=e*d-b*h,ny=a*h-e*c,nz=-det;
 double len=sqrt(nx*nx+ny*ny+nz*nz);nx/=len;ny/=len;nz/=len;
 double light=.67+max(0.,-.44*nx+.81*ny-.47*nz),rim=max(0.,.78*nx+.36*ny+.47*nz);
 int L=max(0,(int)min({x,p[3],p[6]})),R=min(w-1,(int)max({x,p[3],p[6]}));
 int T=max(0,(int)min({y,p[4],p[7]})),B=min(w-1,(int)max({y,p[4],p[7]}));
 for(int j=T;j<=B;j++)for(int i=L;i<=R;i++){
 double u=((i-x)*d-(j-y)*c)/det,v=((j-y)*a-(i-x)*b)/det;
 if(u<0||v<0||u+v>1)continue;
 double depth=p[2]+u*e+v*h;int idx=j*w+i;
 if(depth>=z[idx])continue;
 z[idx]=depth;int t=tile[f],uv=4*((t/3*64+2+int(v*60))*192+t%3*64+2+int(u*60));
 for(int k=0;k<3;k++){
 double m=skin[uv+k],g=m*skin[uv+3]/255.;
 rgb[idx*3+k]=min(255.,m*light+rim*(k?51:110)+g*.26);
 glow[idx*3+k]=g;
 }
 }
 }
}
