package com.soar.crypto.password;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

public class StrongLevelUtil {
    /**
     * 获取密码的强度
     *
     * @param password 密码
     * @return com.soar.password.StrongLevel
     * @author Tengyun Tech
     * @date 2024/2/26 09:24
     */
    public static StrongLevel level(String password) {
        if (StringUtils.isEmpty(password)) {
            return StrongLevel.ZERO;
        }
        int score = 0;
        if (password.length() >= 8) {
            score += 1;
        }
        if (Pattern.compile("\\d").matcher(password).find()) {
            score += 1;
        }
        if (Pattern.compile("[a-z]").matcher(password).find()) {
            score += 1;
        }
        if (Pattern.compile("[A-Z]").matcher(password).find()) {
            score += 1;
        }
        if (Pattern.compile("[!@#$%^&*]").matcher(password).find()) {
            score += 1;
        }
        return StrongLevel.from(score);
    }

    /**
     * 检测密码是否大于等于所需的强度
     *
     * @param password 密码
     * @param level    强度
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/2/26 09:25
     */
    public static boolean isMatch(String password, StrongLevel level) {
        if (level == null) {
            return false;
        }
        StrongLevel _l = level(password);
        if (_l.ordinal() >= level.getLevel()) {
            return true;
        }
        return false;
    }
}
