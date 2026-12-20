#version 120
attribute vec3 position, radial, field;
attribute vec2 envelope;
uniform mat4 clipFromLocal;
uniform float clock;
varying vec3 gas;
varying vec2 life;
void main(){
    vec3 p=field-vec3(0.,clock*.31,0.);
    float curl=sin(p.y*3.+sin(p.x*4.+p.z))*cos(p.z*3.-clock*.27);
    float shear=sin(p.x*6.+p.y*4.2+sin(p.z*7.+clock*.6));
    vec3 d=radial*(.36*curl+.21*shear);
    d.xz+=length(radial)*vec2(sin(p.y*3.2+clock*.17),cos(p.y*2.5))*.31;
    d.y+=length(radial)*(.47+.45*shear);
    gas=p+d*1.2;
    life=envelope;
    gl_Position=clipFromLocal*vec4(position+d,1.);
}
