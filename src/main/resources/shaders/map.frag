#version 330 core

in vec2 uv;

out float FragColor;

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
    //vec3 rgbColor = vec3(0, 0, uv.x);

    int cx = int(floor(rgbColor.r * 255)) & 0xff;
    int cy = int(floor(rgbColor.g * 255)) & 0xff;
    int cz = int(floor(rgbColor.b * 255)) & 0xff;

    uint fullColor = (uint(cx) << 16) | (uint(cy) << 8) | uint(cz);

    int x = int(fullColor >> 12);
    int y = int(fullColor & uint(4095));

    vec2 lutUV = (vec2(float(x), float(y)) + 0.1) / 4096.0;
    FragColor = texture(lut, vec2(lutUV.x, 1 - lutUV.y)).b;
}