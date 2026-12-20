#version 120
varying vec4 tint;
uniform float phase;
void main() {
    float wave = 0.5 + 0.5 * sin(phase + gl_FragCoord.y * 0.11);
    gl_FragColor = vec4(tint.rgb * vec3(1.0, 0.4 + wave, 1.0), tint.a);
}
