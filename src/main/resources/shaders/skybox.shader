#shader vert
#version 120

varying vec4 tex_coord;

void main(void) {
    gl_Position = ftransform();
    tex_coord = gl_MultiTexCoord0;
}

#shader frag
#version 120

uniform vec2 resolution;
uniform float time;
uniform float yaw;
uniform float pitch;
uniform float alpha;
uniform vec4 color;
uniform float speed;
uniform int mode;

varying vec4 tex_coord;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x),
               u.y);
}

void main() {
    vec2 uv = gl_FragCoord / resolution;
    vec2 p = uv * 2.0 - 1.0;
    p.x *= resolution.x / max(resolution.y, 1.0);

    float t = time * speed * 0.12;
    vec2 q = p + vec2(yaw * 0.4 + t, pitch * 0.4);

    float base = noise(q * 2.0) * 0.6
               + noise(q * 5.0) * 0.3
               + noise(q * 11.0) * 0.1;
    float stars = step(0.996,
                       hash(floor((p + vec2(yaw, pitch)) * 320.0)));

    vec3 rgb;
    if (mode == 1) {
        float wave = sin(q.x * 3.0 + sin(q.y * 2.0 + t) * 1.5);
        float curtain = smoothstep(0.15, 0.95, wave * 0.5 + 0.5)
                      * (0.35 + base);
        rgb = mix(vec3(0.01, 0.03, 0.08),
                  vec3(0.15, 0.95, 0.65), curtain);
    } else if (mode == 2) {
        rgb = vec3(1.0);
    } else {
        vec3 nebula = mix(vec3(0.02, 0.04, 0.12),
                          vec3(0.35, 0.15, 0.60), base);
        rgb = nebula + vec3(stars);
    }

    gl_FragColor = vec4(rgb * color.rgb, alpha * color.a);
}
