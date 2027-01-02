#version 330
#extension GL_ARB_separate_shader_objects : require

// Sniper scope post effect. Inside the square lens (centred on screen, half side LensHalfSize
// times the smallest screen side) the world is magnified, bent by a barrel distortion and split
// into slightly shifted red/green/blue samples (chromatic aberration), then tinted like coated
// glass. Outside the square lens the world stays visible but out of focus (disc blur),
// desaturated and darker, so the player sees around the scope. The rifle's own boxy eyepiece
// (square gunmetal frame, cyan glass lip and reticle) is drawn afterwards by the HUD overlay;
// its transparent square centre, of half side LensHalfSize times the smallest screen side (less
// the slim glass lip), lets this square lens image show through.

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform ScopeConfig {
    float LensHalfSize;
    float Magnification;
    float Distortion;
    float Aberration;
    float BlurRadius;
    float OutsideDarken;
    float OutsideSaturation;
    float RimDarkening;
};

layout(location = 0) out vec4 fragColor;

const vec3 LUMA = vec3(0.2126, 0.7152, 0.0722);
const int BLUR_TAPS = 12;
const float GOLDEN_ANGLE = 2.3999632;

// Disc blur used for the out-of-focus world around the scope: one centre sample plus twelve
// samples spread over a disc with a golden-angle spiral.
vec3 blurOutside(vec2 uv) {
    float minDim = min(OutSize.x, OutSize.y);
    float blurPx = BlurRadius * minDim;
    vec3 sum = texture(InSampler, uv).rgb;

    for (int i = 0; i < BLUR_TAPS; i++) {
        float fi = float(i);
        float angle = fi * GOLDEN_ANGLE;
        float dist = sqrt((fi + 0.5) / float(BLUR_TAPS));
        vec2 offset = vec2(cos(angle), sin(angle)) * (dist * blurPx);
        sum += texture(InSampler, clamp(uv + offset / OutSize, 0.0, 1.0)).rgb;
    }

    return sum / float(BLUR_TAPS + 1);
}

void main() {
    vec2 center = OutSize * 0.5;
    vec2 pixel = texCoord * OutSize - center;
    float minDim = min(OutSize.x, OutSize.y);
    float lensHalf = LensHalfSize * minDim;
    // Square distance from the centre: the sight picture is a square, not a circle.
    float squareDistance = max(abs(pixel.x), abs(pixel.y));
    float squareNorm = squareDistance / lensHalf;

    vec3 color;

    if (squareNorm < 1.0) {
        // Sight picture seen through the square lens.

        // Source pixel offset from the screen centre: divided by the magnification, plus a
        // quadratic barrel term that squeezes more of the scene towards the edge of the lens.
        float scale = (1.0 / Magnification) * (1.0 + Distortion * squareNorm * squareNorm);

        // Chromatic aberration grows with the square of the distance from the centre.
        float chromatic = Aberration * squareNorm * squareNorm;

        vec2 uvGreen = clamp(texCoord + pixel * (scale - 1.0) / OutSize, 0.0, 1.0);
        vec2 uvRed = clamp(texCoord + pixel * (scale * (1.0 + chromatic) - 1.0) / OutSize, 0.0, 1.0);
        vec2 uvBlue = clamp(texCoord + pixel * (scale * (1.0 - chromatic) - 1.0) / OutSize, 0.0, 1.0);

        color.r = texture(InSampler, uvRed).r;
        color.g = texture(InSampler, uvGreen).g;
        color.b = texture(InSampler, uvBlue).b;

        // Anti-reflective coating: cool blue-green tint and slightly lifted blacks (glass haze).
        color *= vec3(0.955, 0.985, 1.02);
        color = color * 0.94 + vec3(0.006, 0.012, 0.016);

        // Inner shadow cast by the tube wall on the rim of the square lens.
        float rim = smoothstep(0.68, 1.0, squareNorm);
        color *= 1.0 - RimDarkening * rim * rim;
    } else {
        // World seen around the scope: blurred, slightly desaturated and darkened.
        color = blurOutside(texCoord);
        float luma = dot(color, LUMA);
        color = mix(vec3(luma), color, OutsideSaturation);
        color *= OutsideDarken;

        // Soft extra darkening towards the edges of the screen.
        float edge = smoothstep(LensHalfSize, 0.98, squareDistance / minDim);
        color *= 1.0 - 0.5 * edge * edge;
    }

    fragColor = vec4(color, 1.0);
}
