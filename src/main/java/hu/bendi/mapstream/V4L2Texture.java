package hu.bendi.mapstream;

import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import org.lwjgl.opengl.GL11;


//TODO refactor this and Texture.java into a base Texture class and V4L2Texture and ImageTexture classes
public class V4L2Texture {
    private final int textureId;
    private boolean bound = false;

    public V4L2Texture() throws V4L2InitException {
        this.textureId = GL11.glGenTextures();
        bind();

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        if (!V4L2Lib.INSTANCE.video_init()) {
            throw new V4L2InitException();
        }

        updateTexture();

        unbind();
    }

    public boolean updateTexture() {
        if (!bound) return false;
        var buf = new PointerByReference();
        var len = new IntByReference();
        if (V4L2Lib.INSTANCE.video_get_frame(buf, len)) {
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 320, 480, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf.getValue().getByteBuffer(0, len.getValue()));
            V4L2Lib.INSTANCE.video_free_frame(buf);
            return true;
        }
        return false;
    }


    public void bind() {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        bound = true;
    }

    public void unbind() {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        bound = false;
    }

    public static class V4L2InitException extends Exception {

    }
}
