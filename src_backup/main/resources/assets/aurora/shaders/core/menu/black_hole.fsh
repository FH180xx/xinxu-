#version 410 core

#define S(a,b,t) smoothstep(a,b,t)

uniform vec2 iResolution;
uniform float iTime;

out vec4 fragColor;

mat2 Rot(float a)
{
    float s = sin(a); float c = cos(a); return mat2(c, -s, s, c);
}

vec3 hash33(vec3 p3)
{
    p3 = fract(p3 * vec3(.1031,.11369,.13787));
    p3 += dot(p3, p3.yxz + 19.19);
    return -1.0 + 2.0 * fract(vec3(
        p3.x + p3.y, p3.x + p3.z, p3.y + p3.z) * p3.zyx);
}

float snoise(vec3 p)
{
    const float K1 = 0.333333333;
    const float K2 = 0.166666667;
    
    vec3 i = floor(p + (p.x + p.y + p.z) * K1);
    vec3 d0 = p - (i - (i.x + i.y + i.z) * K2);
    
    vec3 e = step(vec3(0.0), d0 - d0.yzx);
    vec3 i1 = e * (1.0 - e.zxy);
    vec3 i2 = 1.0 - e.zxy * (1.0 - e);
    
    vec3 d1 = d0 - (i1 - K2);
    vec3 d2 = d0 - (i2 - K1);
    vec3 d3 = d0 - 0.5;
    
    vec4 h = max(0.6 - vec4(
        dot(d0, d0), dot(d1, d1), 
        dot(d2, d2), dot(d3, d3)), 0.0);
    
    vec4 n = h * h * h * h * vec4(
        dot(d0, hash33(i)),
        dot(d1, hash33(i + i1)),
        dot(d2, hash33(i + i2)),
        dot(d3, hash33(i + 1.0)));
    
    return dot(vec4(31.316), n);
}

vec3 blackHole(vec2 uv, vec2 pos)
{
    float dist = length(pos);
    float angle = atan(pos.y, pos.x);
    
    float disk = S(0.02, 0.0, abs(dist - 0.5));
    
    float glow = exp(-dist * 4.0) * 0.8;
    
    float ring = S(0.02, 0.0, abs(dist - 0.35));
    float ringGlow = exp(-pow((dist - 0.35) * 8.0, 2.0));
    
    vec3 coreColor = vec3(0.0);
    vec3 glowColor = vec3(0.2, 0.5, 1.0) * glow;
    vec3 ringColor = vec3(0.5, 0.2, 1.0) * ringGlow;
    
    float distortion = snoise(vec3(angle * 3.0, iTime * 0.5, dist * 2.0)) * 0.1;
    
    return coreColor * disk + glowColor + ringColor * (1.0 + distortion);
}

void mainImage(out vec4 fragColor, in vec2 fragCoord)
{
    vec2 uv = (fragCoord.xy - 0.5 * iResolution.xy) / iResolution.y;
    
    vec3 col = blackHole(uv, uv);
    
    fragColor = vec4(col, 1.0);
}

void main(void) {
    mainImage(fragColor, gl_FragCoord.xy);
}
