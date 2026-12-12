#version 150

uniform sampler2D InSampler;
uniform float Strength;

in vec2 texCoord;
in vec2 oneTexel;

out vec4 fragColor;

float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }
float hash(vec2 p) { return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453); }
vec3 tex(vec2 uv) { return texture(InSampler, clamp(uv, vec2(0.001), vec2(0.999))).rgb; }
vec3 sat(vec3 c, float s) { return mix(vec3(luma(c)), c, s); }
vec3 blur(vec2 uv, float r) {
    vec3 sum = vec3(0.0);
    for (int x = -2; x <= 2; x++)
        for (int y = -2; y <= 2; y++) sum += tex(uv + vec2(x, y) * oneTexel * r);
    return sum / 25.0;
}
float edge(vec2 uv) {
    float l = luma(tex(uv - vec2(oneTexel.x, 0.0))), r = luma(tex(uv + vec2(oneTexel.x, 0.0)));
    float u = luma(tex(uv - vec2(0.0, oneTexel.y))), d = luma(tex(uv + vec2(0.0, oneTexel.y)));
    return clamp((abs(l - r) + abs(u - d)) * 2.0, 0.0, 1.0);
}

void main() {
    vec2 uv = texCoord;
    vec3 src = tex(uv);
    vec3 c = src;
    vec2 d = uv - 0.5;
    vec2 q = uv + d * dot(d, d) * 0.08; c = tex(q); c *= 0.82 + 0.18 * sin(q.y / oneTexel.y * 3.14159); c *= 1.1 - dot(d, d) * 0.8; if (q.x < 0.0 || q.x > 1.0 || q.y < 0.0 || q.y > 1.0) c = vec3(0.0);
    fragColor = vec4(clamp(mix(src, c, Strength), 0.0, 1.0), 1.0);
}
