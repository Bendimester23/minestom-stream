package hu.bendi.mapstream;

import org.lwjgl.opengl.GL20;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ShaderProgram {
    private final int programId;
    private final Map<String, Integer> uniformLocationCache = new HashMap<>();

    public ShaderProgram(String name) throws ShaderException, IOException {
        var vertexSource = Utils.loadTextFile("shaders/" + name + ".vert");
        var fragmentSource = Utils.loadTextFile("shaders/" + name + ".frag");

        //Not deleting shaders if they fail to compile since failing to compile means the app can't run
        var vertexShader = createShader(name, vertexSource, GL20.GL_VERTEX_SHADER);
        var fragmentShader = createShader(name, fragmentSource, GL20.GL_FRAGMENT_SHADER);

        programId = GL20.glCreateProgram();
        GL20.glAttachShader(programId, vertexShader);
        GL20.glAttachShader(programId, fragmentShader);
        GL20.glLinkProgram(programId);

        GL20.glDeleteShader(vertexShader);
        GL20.glDeleteShader(fragmentShader);

        int success = GL20.glGetProgrami(programId, GL20.GL_LINK_STATUS);
        if (success == 0) {
            GL20.glDeleteProgram(programId);
            throw new ShaderLinkingException(name, GL20.glGetProgramInfoLog(programId));
        }
    }

    public void bind() {
        GL20.glUseProgram(programId);
    }

    public void unbind() {
        GL20.glUseProgram(0);
    }

    public void setInt(String name, int value) {
        GL20.glUniform1i(getUniformLocation(name), value);
    }

    public int getUniformLocation(String name) {
        if (uniformLocationCache.containsKey(name)) return uniformLocationCache.get(name);
        var loc = GL20.glGetUniformLocation(programId, name);
        uniformLocationCache.put(name, loc);
        return loc;
    }

    private int createShader(String name, String source, int type) throws ShaderCompilationException {
        int shaderId = GL20.glCreateShader(type);
        GL20.glShaderSource(shaderId, source);
        GL20.glCompileShader(shaderId);
        int success = GL20.glGetShaderi(shaderId, GL20.GL_COMPILE_STATUS);
        if (success == 0) {
            throw new ShaderCompilationException(name, GL20.glGetShaderInfoLog(shaderId));
        }
        return shaderId;
    }

    public static class ShaderException extends Exception {
        final String shaderName;

        public ShaderException(String shaderName, String message) {
            super(message);
            this.shaderName = shaderName;
        }
    }

    public static class ShaderCompilationException extends ShaderException {
        String infoLog;

        public ShaderCompilationException(String name, String infoLog) {
            super(name, "Failed to compile shader");
            this.infoLog = infoLog;
        }

        @Override
        public String toString() {
            return "ShaderCompilationException{" +
                    "infoLog='" + infoLog + '\'' +
                    "shaderName='" + shaderName + '\'' +
                    '}';
        }
    }

    public static class ShaderLinkingException extends ShaderException {
        String infoLog;

        public ShaderLinkingException(String name, String infoLog) {
            super(name, "Failed to compile shader");
            this.infoLog = infoLog;
        }

        @Override
        public String toString() {
            return "ShaderLinkingException{" +
                    "infoLog='" + infoLog + '\'' +
                    "shaderName='" + shaderName + '\'' +
                    '}';
        }
    }
}
