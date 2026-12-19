package com.soar.util;

import java.util.Random;

public class CodeUtil {
    /**
     * 生成验证码
     *
    * @param len
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2025/1/9 22:40
     */
    public static String genCode(int len) {
        if (len <= 0) {
            len = 6;
        }
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            int v = random.nextInt(10);
            sb.append(v);
        }
        return sb.toString();
    }
}
