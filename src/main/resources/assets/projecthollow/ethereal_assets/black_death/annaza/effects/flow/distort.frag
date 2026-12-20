#version 120
uniform sampler2D scene, energy;
uniform vec2 texel;
void main(){
    vec2 p=gl_FragCoord.xy*texel;
    vec2 a=vec2(texel.x,0.)*3.,b=vec2(0.,texel.y)*3.;
    vec2 g=vec2(texture2D(energy,p+a).r-texture2D(energy,p-a).r,
                texture2D(energy,p+b).r-texture2D(energy,p-b).r);
    vec2 q=clamp(p+texel*clamp(g,-1.,1.)*2.,texel,1.-texel);
    gl_FragColor=vec4(texture2D(scene,q).rgb+texture2D(energy,p).rgb,1.);
}
