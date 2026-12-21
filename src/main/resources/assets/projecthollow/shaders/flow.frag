#version 120
varying vec3 gas;
varying vec2 life;
uniform float gain, erosion;
uniform int quality;
float hash(vec3 p){
    p=fract(p*vec3(.1031,.1030,.0973));
    p+=dot(p,p.yzx+33.33);
    return fract((p.x+p.y)*p.z);
}
float grain(vec3 p){
    vec3 i=floor(p),f=fract(p);
    f=f*f*(3.-2.*f);
    vec3 x=vec3(1,0,0),y=x.zxy,z=x.yzx;
    return mix(mix(mix(hash(i),hash(i+x),f.x),mix(hash(i+y),hash(i+x+y),f.x),f.y),
               mix(mix(hash(i+z),hash(i+x+z),f.x),mix(hash(i+y+z),hash(i+x+y+z),f.x),f.y),f.z);
}
void main(){
    vec3 p=gas*vec3(3.7,1.45,3.7);
    if(quality>0)p.xz+=vec2(grain(p*.62),grain(p*.75+13.))*1.8;
    float n=grain(p);
    if(quality>0)n=.61*n+.27*grain(p*2.13)+.12*grain(p*4.31);
    if(quality>1)n=.92*n+.08*grain(p*9.);
    float h=life.x*1.23+1.55*(n-.5)-erosion;
    float a=smoothstep(.03,.32,h)*life.y;
    vec3 c=mix(vec3(.24,.001,.018),vec3(1.,.008,.045),smoothstep(.1,.57,h));
    c+=vec3(.3,.23,.028)*smoothstep(.6,.94,h)+vec3(.45,.81,.62)*smoothstep(.92,1.27,h);
    gl_FragColor=vec4(c*gain,a);
}
