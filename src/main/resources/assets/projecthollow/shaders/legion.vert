#version 120
varying vec4 tint;
varying vec3 point;
void main(){
 point=gl_Vertex.xyz;
 tint=gl_Color;
 gl_Position=ftransform();
}
