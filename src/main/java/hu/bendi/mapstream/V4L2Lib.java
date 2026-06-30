package hu.bendi.mapstream;


import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;

public interface V4L2Lib extends Library {

    static V4L2Lib INSTANCE = Native.load("java-v4l2", V4L2Lib.class);

    boolean video_init();

    boolean video_get_frame(PointerByReference buf, IntByReference len);

    boolean video_free_frame(PointerByReference buf);
}
