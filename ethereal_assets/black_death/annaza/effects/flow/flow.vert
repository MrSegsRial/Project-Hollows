#version 120
uniform float clock;
varying vec3 gas;
varying vec2 life;
void main(){
    vec3 p=gl_Vertex.xyz;
    gas=p+vec3(gl_Color.b*3.,-clock*.22,gl_Color.b);
    float f=sin(9.*gas.x+6.*gas.y+sin(11.*gas.z-clock*.38));
    float s=cos(7.*gas.z-4.*gas.y+f*1.6);
    vec3 drift=vec3(f,.8+f*s,s)*gl_Color.g*.095;
    gas+=drift;
    life=gl_Color.ra;
    gl_Position=gl_ModelViewProjectionMatrix*vec4(p+drift,1.);
}
