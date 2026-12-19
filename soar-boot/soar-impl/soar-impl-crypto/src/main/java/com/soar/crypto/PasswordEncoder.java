package com.soar.crypto;

import com.alibaba.nacos.common.utils.MD5Utils;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

/**
 * MD5工具类
 *
 * @author apple
 * @date 2022/03/23
 */
public class PasswordEncoder {
    private static final Logger log = LoggerFactory.getLogger(PasswordEncoder.class);

    /**
     * 生成加密密码
     *
     * @param password 密码
     * @param salt     盐
     * @return 加密后的密码
     */
    public static String encode(String password, String salt) {
        if (salt == null) {
            salt = "";
        }
        return bcEncrypt(password + salt);
    }

    /**
     * md5加密
     *
     * @param password 密码
     * @return java.lang.String
     * @author yangzn
     * @date 2023/9/18 21:43
     */
    public static String md5Encrypt(String password) {
        return MD5Utils.md5Hex(password, "utf-8");
    }

    /**
     * BCrypt加密
     *
     * @param password 密码
     * @return java.lang.String
     * @author yangzn
     * @date 2023/9/18 21:43
     */
    public static String bcEncrypt(String password) {
        return new BCryptPasswordEncoder().encode(password);
    }

    /**
     * 密码对比
     *
     * @param rawPassword    未编码的密码原文
     * @param salt
     * @param encodePassword 编码后的密码
     * @return boolean
     * @author yangzn
     * @date 2023/9/18 21:39
     */
    public static boolean matches(String rawPassword, String salt, String encodePassword) {
        if (salt == null) {
            salt = "";
        }
        return new BCryptPasswordEncoder().matches(rawPassword + salt, encodePassword);
    }

    /**
     * 密码对比
     *
     * @param rawPassword    未编码的密码原文
     * @param encodePassword 编码后的密码
     * @return boolean
     * @author yangzn
     * @date 2023/9/18 21:39
     */
    public static boolean matches(String rawPassword, String encodePassword) {
        return matches(rawPassword, "", encodePassword);
    }

    /**
     * 生成随机盐，长度8
     *
     * @return 盐
     */
    public static String randomSalt() {
        return RandomStringUtils.random(8, true, true);
    }

    public static String md5(String s) {
        MessageDigest algorithm;
        try {
            algorithm = MessageDigest.getInstance("MD5");
            algorithm.reset();
            algorithm.update(s.getBytes(StandardCharsets.UTF_8));
            return toHex(algorithm.digest());
        } catch (Exception e) {
            log.error("MD5 Error...", e);
        }
        return null;
    }

    private static String toHex(byte[] hash) {
        if (hash == null) {
            return null;
        }
        StringBuilder buf = new StringBuilder(hash.length * 2);
        int i;

        for (i = 0; i < hash.length; i++) {
            if ((hash[i] & 0xff) < 0x10) {
                buf.append("0");
            }
            buf.append(Long.toString(hash[i] & 0xff, 16));
        }
        return buf.toString();
    }

    public static String hash(String s) {
        try {
            return new String(Objects.requireNonNull(md5(s)).getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("not supported charset...{0}", e);
            return s;
        }
    }

    /**
     * 获取该输入流的MD5值
     */
    public static String md5(InputStream is) throws NoSuchAlgorithmException, IOException {
        StringBuilder md5 = new StringBuilder();
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] dataBytes = new byte[1024];

        int nread;
        while ((nread = is.read(dataBytes)) != -1) {
            md.update(dataBytes, 0, nread);
        }
        ;
        byte[] mdbytes = md.digest();

        // convert the byte to hex format
        for (byte mdbyte : mdbytes) {
            md5.append(Integer.toString((mdbyte & 0xff) + 0x100, 16).substring(1));
        }
        return md5.toString();
    }
}
