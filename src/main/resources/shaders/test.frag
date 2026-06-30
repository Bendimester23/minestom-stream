#version 330 core

in vec2 uv;

out vec4 FragColor;

uniform sampler2D lut;
uniform sampler2D camera;

mat3 yuvConversionMatrix = mat3(
    vec3(1.16438,  1.16438,  1.16438),
    vec3(0.00000, -0.39176,  2.01723),
    vec3(1.59603, -0.81297,  0.00000)
);

void main() {
    vec4 originalColor = texture(camera, vec2(uv.x, 1 - uv.y)).xwzy;
    vec3 yuvColor = int(floor(gl_FragCoord.x * 640)) % 2 == 0 ? originalColor.xwy : originalColor.zwy;
    vec3 rgbColor = yuvConversionMatrix * (yuvColor + vec3(-0.06275, -0.50196, -0.50196));
    rgbColor = clamp(rgbColor, 0, 1);

    int cx = int(floor(rgbColor.x * 255)) & 0xff;
    int cy = int(floor(rgbColor.y * 255)) & 0xff;
    int cz = int(floor(rgbColor.z * 255)) & 0xff;

    int x = (cx<<4) | ((cy & 0xf0) >> 4);
    int y = cz | ((cy & 0xf) << 8);
    vec2 lutUV = vec2(float(x)/4096.0, float(y)/4096.0);
    FragColor = texture(lut, lutUV);
}