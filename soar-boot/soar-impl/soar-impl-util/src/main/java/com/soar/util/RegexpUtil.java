package com.soar.util;

import java.util.regex.Pattern;

public class RegexpUtil {
    private static final Pattern CODE_PATTERN = Pattern.compile("^\\w+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3,4,5,7,8][0-9]{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern IDCARD_PATTERN = Pattern.compile("^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}(\\d|X|x)$");

    /**
     * 判断手机号
     *
     * @return boolean true-是，false-否
     * @author apple
     * @date 2023/5/8 09:51
     */
    public static boolean isPhone(String text) {
        if (StringUtils.isEmpty(text)) {
            return false;
        }
        return PHONE_PATTERN.matcher(text).matches();
    }

    public static boolean isEmail(String text) {
        if (StringUtils.isEmpty(text)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(text).matches();
    }

    public static boolean isIdCard(String text) {
        if (StringUtils.isEmpty(text)) {
            return false;
        }
        return IDCARD_PATTERN.matcher(text).matches();
    }

    public static boolean isCode(String str) {
        if (StringUtils.isEmpty(str)) {
            return false;
        }
        return CODE_PATTERN.matcher(str).matches();
    }
}
