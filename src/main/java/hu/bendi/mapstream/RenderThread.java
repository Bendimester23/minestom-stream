package hu.bendi.mapstream;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.*;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.locks.ReentrantLock;

import static org.lwjgl.glfw.GLFW.*;

public class RenderThread implements Runnable {
    private ReentrantLock pixelBufferLock = new ReentrantLock();
    private final ByteBuffer pixelBuf = BufferUtils.createByteBuffer(Constants.WIN_WIDTH*Constants.WIN_HEIGHT);

    private byte[] pixels = new byte[Constants.WIN_WIDTH*Constants.WIN_HEIGHT];

    private boolean readback = false;

    @Override
    public void run() {
        System.out.println("Hello World");

        //RenderDoc.create();

        if (!glfwInit()) {
            System.err.println("Failed to init GLFW");
            System.exit(76);
        }

        glfwWindowHint(GLFW_VERSION_MAJOR, 3);
        glfwWindowHint(GLFW_VERSION_MINOR, 3);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_FALSE);
        //glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
        var window = glfwCreateWindow(Constants.WIN_WIDTH, Constants.WIN_HEIGHT, "V4L2 viewer", 0, 0);
        if (window == 0) {
            System.err.println("Failed to create window");
            System.exit(56);
        }
        glfwMakeContextCurrent(window);
        glfwSwapInterval(1);
        glfwShowWindow(window);
        GL.createCapabilities();
        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);

        Texture lutTexture, paletteTexture;
        ShaderProgram screenShader, mapShader;
        V4L2Texture cameraTexture;
        Framebuffer fb;
        try {
            lutTexture = new Texture("lut2");
            paletteTexture = new Texture("palette");
            cameraTexture = new V4L2Texture();
        } catch (IOException | V4L2Texture.V4L2InitException e) {
            throw new RuntimeException(e);
        }
        try {
            screenShader = new ShaderProgram("screen");
            mapShader = new ShaderProgram("map");
        } catch (ShaderProgram.ShaderException | IOException e) {
            throw new RuntimeException(e);
        }
        try {
            fb = new Framebuffer();
        } catch (Framebuffer.IncompleteFramebufferException e) {
            throw new RuntimeException(e);
        }

        float[] vertices = {
                -1.0f, -1.0f,
                1.0f, -1.0f,
                -1.0f,  1.0f,

                1.0f, -1.0f,
                1.0f,  1.0f,
                -1.0f,  1.0f,
        };

        var vbo = GL15.glGenBuffers();
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, vertices, GL15.GL_STATIC_DRAW);

        var vao = GL30.glGenVertexArrays();
        GL30.glBindVertexArray(vao);
        GL30.glVertexAttribPointer(0, 2, GL11.GL_FLOAT, false, 2 * 4, 0);
        GL30.glEnableVertexAttribArray(0);

        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        lutTexture.bind();
        GL13.glActiveTexture(GL13.GL_TEXTURE1);
        cameraTexture.bind();
        GL13.glActiveTexture(GL13.GL_TEXTURE3);
        paletteTexture.bind();

        mapShader.bind();
        mapShader.setInt("lut", 0);
        mapShader.setInt("camera", 1);
        mapShader.unbind();

        screenShader.bind();
        screenShader.setInt("fbTexture", 2);
        screenShader.setInt("palette", 3);
        screenShader.unbind();

        int step = 0;
        while (!glfwWindowShouldClose(window)) {
            glfwPollEvents();

            if (glfwGetKey(window, GLFW_KEY_ESCAPE) == GLFW_PRESS) glfwSetWindowShouldClose(window, true);

            //First pass
            {
                fb.bind();
                mapShader.bind();

                GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
                GL11.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

                GL13.glActiveTexture(GL13.GL_TEXTURE1);
                cameraTexture.bind();
                if ((step++) % 5 == 0) {
                    cameraTexture.updateTexture();
                }

                GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 6);

                pixelBufferLock.lock();
                pixelBuf.clear();
                GL11.glReadBuffer(GL30.GL_COLOR_ATTACHMENT0);
                GL11.glReadPixels(0, 0, Constants.WIN_WIDTH, Constants.WIN_HEIGHT, GL30.GL_RED, GL11.GL_UNSIGNED_BYTE, pixelBuf);

                pixelBuf.rewind();
                pixels = new byte[Constants.WIN_HEIGHT * Constants.WIN_WIDTH];
                //System.out.println("pixels len: " + pixels.length);
                pixelBuf.get(pixels);

                pixelBufferLock.unlock();

                mapShader.unbind();
                fb.unbind();
            }


            //Second pass
            {
                GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
                GL11.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

                screenShader.bind();

                GL13.glActiveTexture(GL13.GL_TEXTURE2);
                fb.bindTexture();

                GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 6);

                screenShader.unbind();
            }


            glfwSwapBuffers(window);
        }
    }

    public void startReadback() {
        readback = true;
    }

    public byte[] getPixelBuf() {
        pixelBufferLock.lock();
        var tmp = pixels.clone();
        pixelBufferLock.unlock();
        return tmp;
    }
}
