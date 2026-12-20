#version 120
uniform float ticks;
varying vec4 tint;
varying vec3 point;
void main(){
 float wave=sin(dot(point,vec3(9.,15.,7.))-ticks*0.86+sin(point.y*19.+ticks*.42));
 gl_FragColor=vec4(mix(tint.rgb,vec3(1.),.12+.1*wave),tint.a*(.88+.12*wave));
}
