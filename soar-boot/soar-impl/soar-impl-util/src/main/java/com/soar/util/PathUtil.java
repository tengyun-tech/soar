package com.soar.util;

public class PathUtil {
    public static String join(String... args) {
        if (args == null || args.length == 0) {
            return "";
        }
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < args.length; i++) {
            String item = args[i];
            if (i > 0) {
                sb.append("/");
            }
            sb.append(item);
        }
        String url = sb.toString();
        url = url.replaceAll("//", "/");
        return url;
    }

    public static boolean isAbs(String path) {
        return path != null && path.startsWith("/");
    }
}
