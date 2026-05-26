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

float noise(vec3 p)
{
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    
    float n = mix(mix(mix(hash33(i + vec3(0,0,0)).x, 
                           hash33(i + vec3(1,0,0)).x, f.x),
                      mix(hash33(i + vec3(0,1,0)).x, 
                           hash33(i + vec3(1,1,0)).x, f.x), f.y),
                 mix(mix(hash33(i + vec3(0,0,1)).x, 
                           hash33(i + vec3(1,0,1)).x, f.x),
                      mix(hash33(i + vec3(0,1,1)).x, 
                           hash33(i + vec3(1,1,1)).x, f.x), f.y), f.z);
    return n;
}

vec3 renderPlanet(vec3 ro, vec3 rd, float time)
{
    vec3 col = vec3(0.0);
    
    float dist = 2.0;
    vec3 p = ro + rd * dist;
    
    float planetRadius = 1.0;
    float d = length(p) - planetRadius;
    
    if (d < 0.001) {
        vec3 normal = normalize(p);
        
        float n = noise(normal * 3.0 + time * 0.1) * 0.5 + 0.5;
        
        float land = S(0.45, 0.55, n);
        
        vec3 waterColor = vec3(0.1, 0.3, 0.8);
        vec3 landColor = vec3(0.2, 0.6, 0.2);
        vec3 mountainColor = vec3(0.5, 0.4, 0.3);
        
        float height = n * 2.0;
        vec3 surfaceColor = mix(waterColor, landColor, land);
        surfaceColor = mix(surfaceColor, mountainColor, S(0.7, 0.9, n));
        
        float diffuse = max(dot(normal, normalize(vec3(1.0, 1.0, -1.0))), 0.0);
        col = surfaceColor * (0.3 + 0.7 * diffuse);
        
        float specular = pow(max(dot(reflect(-normalize(vec3(1.0, 1.0, -1.0)), normal), -rd), 0.0), 32.0);
        col += vec3(0.8) * specular * 0.3;
    }
    
    float atmosphere = S(0.02, 0.0, d);
    col += vec3(0.3, 0.6, 1.0) * atmosphere * 0.5;
    
    return col;
}

vec3 renderAsteroidBelt(vec3 rd, float time)
{
    vec3 col = vec3(0.0);
    
    float angle = atan(rd.y, rd.x);
    float dist = length(rd.xz);
    
    float beltDist = abs(dist - 2.5);
    float belt = S(0.3, 0.0, beltDist);
    
    float n = noise(vec3(angle * 10.0, time * 0.2, dist));
    float asteroids = S(0.6, 0.8, n) * belt;
    
    col += vec3(0.6, 0.5, 0.4) * asteroids * 0.3;
    
    return col;
}

vec3 renderStars(vec3 rd)
{
    vec3 col = vec3(0.0);
    
    float n = noise(rd * 100.0);
    float stars = S(0.97, 0.99, n);
    
    col += vec3(stars);
    
    return col;
}

void mainImage(out vec4 fragColor, in vec2 fragCoord)
{
    vec2 uv = (fragCoord.xy - 0.5 * iResolution.xy) / iResolution.y;
    
    vec3 ro = vec3(0.0, 0.0, 3.0);
    vec3 rd = normalize(vec3(uv, -1.0));
    
    vec3 col = vec3(0.0);
    
    col += renderStars(rd);
    
    col += renderAsteroidBelt(rd, iTime);
    
    col += renderPlanet(ro, rd, iTime);
    
    float lensFlare = S(0.05, 0.0, length(uv - vec2(0.3, 0.3)));
    col += vec3(1.0, 0.9, 0.7) * lensFlare * 0.5;
    
    fragColor = vec4(col, 1.0);
}

void main(void) {
    mainImage(fragColor, gl_FragCoord.xy);
}
