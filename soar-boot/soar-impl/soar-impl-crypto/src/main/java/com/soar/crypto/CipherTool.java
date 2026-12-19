package com.soar.crypto;

import com.soar.crypto.core.EasyCipherUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.util.encoders.Hex;

import java.io.UnsupportedEncodingException;

public class CipherTool {
    public static byte[] createSecondKey(String accessKey, String secretKey) {
        byte[] secondKey;
        try {
            byte[] firstKey = accessKey.substring(0, 16).getBytes("UTF-8");
            byte[] appSecretEncData = EasyCipherUtils.sm4EcbEncrypt(secretKey.getBytes("UTF-8"), firstKey);
            byte[] secKey = Hex.toHexString(appSecretEncData).toUpperCase().substring(0, 16).getBytes("UTF-8");
            secondKey = secKey;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("CipherTool 获取byte[]数组失败，字符集编码 UTF-8");
        }
        return secondKey;
    }
    public String encode(String content, byte[] key) {
        byte[] plainBytes;
        if (StringUtils.isBlank(content)) {
            return content;
        }
        try {
            plainBytes = content.getBytes("UTF-8");
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException("CipherTool 获取byte[]数组失败，字符集编码 UTF-8");
        }
        String encData = EasyCipherUtils.sm4EcbEncryptAsHex(plainBytes, key);
        if (encData == null) {
            throw new RuntimeException("CipherTool 加密后的解析串结果为空");
        }
        return encData;
    }

    public String decode(String cipher, byte[] key) {
        if (StringUtils.isBlank(cipher)) {
            return cipher;
        }
        String plain = EasyCipherUtils.sm4EcbDecryptAsStringFromHex(cipher, key);
        if (plain == null) {
            throw new RuntimeException("CipherTool 解密后的解析串结果为空");
        }
        return plain;
    }
}
