package com.soar.crypto.cipher;

import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class SM4Util {
    public static String encode(String content, byte[] key){
        if (StringUtils.isBlank(content)) {
            return content;
        }
        try {
            byte[] plainBytes;
            plainBytes = content.getBytes("UTF-8");
            SecretKeySpec keySpec = new SecretKeySpec(key, "SM4");
            Cipher cipher = Cipher.getInstance("SM4/ECB/PKCS7Padding", "BC");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            return Hex.encodeHexString(cipher.doFinal(plainBytes));
        } catch (Exception var7) {
            throw new RuntimeException("SM4Util 加密后的解析串结果为空");
        }
    }

    public static String decode(String content, byte[] key){
        if (StringUtils.isBlank(content)) {
            return content;
        }
        try {
            byte[] encBytes;
            encBytes = Hex.decodeHex(content);
            SecretKeySpec keySpec = new SecretKeySpec(key, "SM4");
            Cipher cipher = Cipher.getInstance("SM4/ECB/PKCS7Padding", "BC");
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            return new String(cipher.doFinal(encBytes), "UTF-8");
        } catch (Exception var7) {
            throw new RuntimeException("SM4Util 加密后的解析串结果为空");
        }
    }
}
