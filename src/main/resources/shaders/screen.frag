#version 330 core

in vec2 uv;

uniform sampler2D fbTexture;
uniform sampler2D palette;

void main() {
    //gl_FragColor = vec4(uv, 0.0, 1.0);
    //gl_FragColor = vec4(texture(fbTexture, uv).x, 0.0, 0, 1.0);
    int idx = int(texture(fbTexture, vec2(uv.x, uv.y)).x * 255);
    gl_FragColor = texture(palette, vec2((idx / 235.0), 0.0));
}