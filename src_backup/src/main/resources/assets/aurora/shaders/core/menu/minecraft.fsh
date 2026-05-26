#version 410 core

#define S(a,b,t) smoothstep(a,b,t)

uniform vec2 iResolution;
uniform float iTime;

out vec4 fragColor;

mat2 Rot(float a)
{
    float s = sin(a); float c = cos(a); return mat2(c, -s, s, c);
}

float hash21(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float getMaterialColor(vec2 tex, vec2 pos, out vec3 col) {
    float d = 1.;
    
    if (pos.y < 0.) {
        vec2 posd = vec2(pos.x * 25., pos.z * 25.);
        float ll = .35;
        float dist = 0.;
        float br = 0.;
        vec2 texcoord = vec2(0.);
        vec3 tmpcol = vec3(0.);
        float closest = 1000.;
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                vec2 checkPos = vec2(posd.x + float(i), posd.y + float(j));
                float val = hash21(checkPos);
                float checkDist = length(checkPos - posd);
                
                if (checkDist < closest) {
                    closest = checkDist;
                    br = val;
                    texcoord = vec2(mod(posd.x, 1.), mod(posd.y, 1.));
                }
            }
        }
        
        if (getMaterialColor(tex, texcoord, col)) {
            d = 1. - (closest / 2.);
            br = br;
        }
    }
    
    col = vec3(br);
    return d;
}

float renderMinecraft(vec2 uv) {
    vec2 pos = vec3(uv, 0.);
    vec3 col = vec3(0.);
    
    float d = 1.;
    float dist = 0.;
    float br = 0.;
    vec3 tmpcol = vec3(0.);
    
    for (int d = 0; d < 64; d++) {
        float ll = .05;
        vec3 posd = normalize(vec3(uv - 0.5, -1.0));
        
        vec3 pos = posd * float(d) * ll;
        
        dist += ll;
    }
    
    return br;
}

void mainImage(out vec4 fragColor, in vec2 fragCoord)
{
    vec2 uv = fragCoord.xy / iResolution.xy;
    
    fragColor = vec4(renderMinecraft(uv), 1.0);
}

void main(void) {
    mainImage(fragColor, gl_FragCoord.xy);
}
