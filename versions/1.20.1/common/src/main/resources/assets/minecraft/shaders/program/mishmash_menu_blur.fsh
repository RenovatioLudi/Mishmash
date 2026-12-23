#version 150

// One direction of a Gaussian blur; a radius of 0 is a plain copy.

uniform sampler2D DiffuseSampler;
uniform vec2 BlurDir;
uniform float Radius;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    float sigma = max(Radius * 0.5, 1.0);
    float falloff = 1.0 / (2.0 * sigma * sigma);
    vec3 sum = vec3(0.0);
    float weights = 0.0;
    for (float i = -Radius; i <= Radius; i += 1.0) {
        float weight = exp(-i * i * falloff);
        sum += texture(DiffuseSampler, texCoord + BlurDir * i).rgb * weight;
        weights += weight;
    }
    fragColor = vec4(sum / weights, 1.0);
}
