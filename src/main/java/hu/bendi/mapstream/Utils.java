package hu.bendi.mapstream;

import java.io.*;
import java.util.Objects;

public class Utils {
    public static String loadTextFile(String path) throws IOException {
        var fos = new BufferedInputStream(Objects.requireNonNull(Utils.class.getClassLoader().getResourceAsStream(path)));

        var str = new String(fos.readAllBytes());
        fos.close();
        return str;
    }
}
