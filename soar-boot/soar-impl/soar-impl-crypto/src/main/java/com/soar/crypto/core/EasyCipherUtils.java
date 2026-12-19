package com.soar.crypto.core;

import com.soar.crypto.provider.ProviderUtils;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.binary.Hex;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.Charset;
import java.security.InvalidAlgorithmParameterException;
import java.security.Key;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class EasyCipherUtils {
    private static final Map<String, Integer> ALGORITHM_KEY_LENS = new ConcurrentHashMap<>();

    private static final Charset DEFAULT_CHARSET_UTF8 = Charset.forName("UTF-8");

    public static Cipher getCipher(String algorithm) {
        return ProviderUtils.getCipher(algorithm);
    }

    public static String getCipherAlgorithm(String algorithm) {
        return algorithm.substring(0, algorithm.indexOf("/"));
    }

    public static String getCipherMode(String algorithm) {
        int fromIndex = algorithm.indexOf("/") + 1;
        return algorithm.substring(fromIndex, algorithm.indexOf("/", fromIndex));
    }

    private static Key getKey(byte[] key, String algorithm) {
        String cipherAlgorithm = getCipherAlgorithm(algorithm);
        int len = ((Integer)ALGORITHM_KEY_LENS.get(cipherAlgorithm)).intValue();
        byte[] _key = new byte[len];
        if (key != null)
            System.arraycopy(key, 0, _key, 0, (len < key.length) ? len : key.length);
        return new SecretKeySpec(_key, cipherAlgorithm);
    }

    private static Key getKey(String key, String algorithm) {
        return getKey((key == null) ? null : key.getBytes(), algorithm);
    }

    private static IvParameterSpec getIv(byte[] iv, String algorithm) {
        if (iv == null)
            return null;
        String cipherAlgorithm = getCipherAlgorithm(algorithm);
        int len = ((Integer)ALGORITHM_IV_LENS.get(cipherAlgorithm)).intValue();
        byte[] _iv = new byte[len];
        System.arraycopy(iv, 0, _iv, 0, (len < iv.length) ? len : iv.length);
        return new IvParameterSpec(_iv);
    }

    private static IvParameterSpec getIv(String iv, String algorithm) {
        return (iv == null) ? null : getIv(iv.getBytes(), algorithm);
    }

    public static Cipher getAesEcbCipher() {
        return getCipher("AES/ECB/PKCS5Padding");
    }

    public static Cipher getAesCbcCipher() {
        return getCipher("AES/CBC/PKCS5Padding");
    }

    public static Cipher getDesEcbCipher() {
        return getCipher("DES/ECB/PKCS5Padding");
    }

    public static Cipher getDesCbcCipher() {
        return getCipher("DES/CBC/PKCS5Padding");
    }

    public static Cipher getDesedeEcbCipher() {
        return getCipher("DESede/ECB/PKCS5Padding");
    }

    public static Cipher getDesedeCbcCipher() {
        return getCipher("DESede/CBC/PKCS5Padding");
    }

    public static Cipher getSm4EcbCipher() {
        return getCipher("SM4/ECB/PKCS7Padding");
    }

    public static Cipher getSm4CbcCipher() {
        return getCipher("SM4/CBC/PKCS7Padding");
    }

    public static byte[] process(Cipher cipher, byte[] data, Key key, IvParameterSpec iv, int mode) {
        try {
            String cipherAlgorithm = getCipherAlgorithm(cipher.getAlgorithm());
            String cipherMode = getCipherMode(cipher.getAlgorithm());
            if ("CBC".equalsIgnoreCase(cipherMode)) {
                if (iv == null)
                    iv = ALGORITHM_IV_DEFAULTS.get(cipherAlgorithm);
                cipher.init(mode, key, iv);
            } else {
                cipher.init(mode, key);
            }
            return cipher.doFinal(data);
        } catch (InvalidAlgorithmParameterException|javax.crypto.BadPaddingException|javax.crypto.IllegalBlockSizeException|java.security.InvalidKeyException var7) {
            throw new IllegalArgumentException(var7);
        }
    }

    public static byte[] process(Cipher cipher, byte[] data, byte[] key, byte[] iv, int mode) {
        Key _key = getKey(key, cipher.getAlgorithm());
        IvParameterSpec _iv = getIv(iv, cipher.getAlgorithm());
        return process(cipher, data, _key, _iv, mode);
    }

    public static byte[] process(Cipher cipher, byte[] data, String key, String iv, int mode) {
        Key _key = getKey(key, cipher.getAlgorithm());
        IvParameterSpec _iv = getIv(iv, cipher.getAlgorithm());
        return process(cipher, data, _key, _iv, mode);
    }

    public static byte[] encrypt(Cipher cipher, byte[] data, Key key, IvParameterSpec iv) {
        return process(cipher, data, key, iv, 1);
    }

    public static String encryptAsHex(Cipher cipher, byte[] data, Key key, IvParameterSpec iv) {
        return Hex.encodeHexString(process(cipher, data, key, iv, 1));
    }

    public static String encryptAsBase64(Cipher cipher, byte[] data, Key key, IvParameterSpec iv) {
        return Base64.encodeBase64String(process(cipher, data, key, iv, 1));
    }

    public static byte[] encrypt(Cipher cipher, byte[] data, byte[] key, byte[] iv) {
        return process(cipher, data, key, iv, 1);
    }

    public static String encryptAsHex(Cipher cipher, byte[] data, byte[] key, byte[] iv) {
        return Hex.encodeHexString(process(cipher, data, key, iv, 1));
    }

    public static String encryptAsBase64(Cipher cipher, byte[] data, byte[] key, byte[] iv) {
        return Base64.encodeBase64String(process(cipher, data, key, iv, 1));
    }

    public static byte[] encrypt(Cipher cipher, byte[] data, String key, String iv) {
        return process(cipher, data, key, iv, 1);
    }

    public static String encryptAsHex(Cipher cipher, byte[] data, String key, String iv) {
        return Hex.encodeHexString(process(cipher, data, key, iv, 1));
    }

    public static String encryptAsBase64(Cipher cipher, byte[] data, String key, String iv) {
        return Base64.encodeBase64String(process(cipher, data, key, iv, 1));
    }

    public static byte[] encryptFromString(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        return process(cipher, data.getBytes(), key, iv, 1);
    }

    public static String encryptAsHexFromString(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        return Hex.encodeHexString(process(cipher, data.getBytes(), key, iv, 1));
    }

    public static String encryptAsBase64FromString(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        return Base64.encodeBase64String(process(cipher, data.getBytes(), key, iv, 1));
    }

    public static byte[] encryptFromString(Cipher cipher, String data, byte[] key, byte[] iv) {
        return process(cipher, data.getBytes(), key, iv, 1);
    }

    public static String encryptAsHexFromString(Cipher cipher, String data, byte[] key, byte[] iv) {
        return Hex.encodeHexString(process(cipher, data.getBytes(), key, iv, 1));
    }

    public static String encryptAsBase64FromString(Cipher cipher, String data, byte[] key, byte[] iv) {
        return Base64.encodeBase64String(process(cipher, data.getBytes(), key, iv, 1));
    }

    public static byte[] encryptFromString(Cipher cipher, String data, String key, String iv) {
        return process(cipher, data.getBytes(), key, iv, 1);
    }

    public static String encryptAsHexFromString(Cipher cipher, String data, String key, String iv) {
        return Hex.encodeHexString(process(cipher, data.getBytes(), key, iv, 1));
    }

    public static String encryptAsBase64FromString(Cipher cipher, String data, String key, String iv) {
        return Base64.encodeBase64String(process(cipher, data.getBytes(), key, iv, 1));
    }

    public static byte[] decrypt(Cipher cipher, byte[] data, Key key, IvParameterSpec iv) {
        return process(cipher, data, key, iv, 2);
    }

    public static byte[] decryptFromHex(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        try {
            return process(cipher, Hex.decodeHex(data), key, iv, 2);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static byte[] decryptFromBase64(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        return process(cipher, Base64.decodeBase64(data), key, iv, 2);
    }

    public static byte[] decrypt(Cipher cipher, byte[] data, byte[] key, byte[] iv) {
        return process(cipher, data, key, iv, 2);
    }

    public static byte[] decryptFromHex(Cipher cipher, String data, byte[] key, byte[] iv) {
        try {
            return process(cipher, Hex.decodeHex(data), key, iv, 2);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static byte[] decryptFromBase64(Cipher cipher, String data, byte[] key, byte[] iv) {
        return process(cipher, Base64.decodeBase64(data), key, iv, 2);
    }

    public static byte[] decrypt(Cipher cipher, byte[] data, String key, String iv) {
        return process(cipher, data, key, iv, 2);
    }

    public static byte[] decryptFromHex(Cipher cipher, String data, String key, String iv) {
        try {
            return process(cipher, Hex.decodeHex(data), key, iv, 2);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static byte[] decryptFromBase64(Cipher cipher, String data, String key, String iv) {
        return process(cipher, Base64.decodeBase64(data), key, iv, 2);
    }

    public static String decryptAsString(Cipher cipher, byte[] data, Key key, IvParameterSpec iv) {
        return new String(process(cipher, data, key, iv, 2), DEFAULT_CHARSET_UTF8);
    }

    public static String decryptAsStringFromHex(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        try {
            return new String(process(cipher, Hex.decodeHex(data), key, iv, 2), DEFAULT_CHARSET_UTF8);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static String decryptAsStringFromBase64(Cipher cipher, String data, Key key, IvParameterSpec iv) {
        return new String(process(cipher, Base64.decodeBase64(data), key, iv, 2), DEFAULT_CHARSET_UTF8);
    }

    public static String decryptAsString(Cipher cipher, byte[] data, byte[] key, byte[] iv) {
        return new String(process(cipher, data, key, iv, 2), DEFAULT_CHARSET_UTF8);
    }

    public static String decryptAsStringFromHex(Cipher cipher, String data, byte[] key, byte[] iv) {
        try {
            return new String(process(cipher, Hex.decodeHex(data), key, iv, 2), DEFAULT_CHARSET_UTF8);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static String decryptAsStringFromBase64(Cipher cipher, String data, byte[] key, byte[] iv) {
        return new String(process(cipher, Base64.decodeBase64(data), key, iv, 2), DEFAULT_CHARSET_UTF8);
    }

    public static String decryptAsString(Cipher cipher, byte[] data, String key, String iv) {
        return new String(process(cipher, data, key, iv, 2), DEFAULT_CHARSET_UTF8);
    }

    public static String decryptAsStringFromHex(Cipher cipher, String data, String key, String iv) {
        try {
            return new String(process(cipher, Hex.decodeHex(data), key, iv, 2), DEFAULT_CHARSET_UTF8);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static String decryptAsStringFromBase64(Cipher cipher, String data, String key, String iv) {
        return new String(process(cipher, Base64.decodeBase64(data), key, iv, 2), DEFAULT_CHARSET_UTF8);
    }

    public static byte[] aesEcbEncrypt(byte[] data, byte[] key) {
        return encrypt(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbEncryptAsHex(byte[] data, byte[] key) {
        return encryptAsHex(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbEncryptAsBase64(byte[] data, byte[] key) {
        return encryptAsBase64(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] aesEcbEncrypt(byte[] data, String key) {
        return encrypt(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesEcbEncryptAsHex(byte[] data, String key) {
        return encryptAsHex(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesEcbEncryptAsBase64(byte[] data, String key) {
        return encryptAsBase64(getAesEcbCipher(), data, key, (String)null);
    }

    public static byte[] aesCbcEncrypt(byte[] data, byte[] key, byte[] iv) {
        return encrypt(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsHex(byte[] data, byte[] key, byte[] iv) {
        return encryptAsHex(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsBase64(byte[] data, byte[] key, byte[] iv) {
        return encryptAsBase64(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcEncrypt(byte[] data, String key, String iv) {
        return encrypt(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsHex(byte[] data, String key, String iv) {
        return encryptAsHex(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsBase64(byte[] data, String key, String iv) {
        return encryptAsBase64(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesEcbEncryptFromString(String data, byte[] key) {
        return encryptFromString(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbEncryptAsHexFromString(String data, byte[] key) {
        return encryptAsHexFromString(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbEncryptAsBase64FromString(String data, byte[] key) {
        return encryptAsBase64FromString(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] aesEcbEncryptFromString(String data, String key) {
        return encryptFromString(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesEcbEncryptAsHexFromString(String data, String key) {
        return encryptAsHexFromString(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesEcbEncryptAsBase64FromString(String data, String key) {
        return encryptAsBase64FromString(getAesEcbCipher(), data, key, (String)null);
    }

    public static byte[] aesCbcEncryptFromString(String data, byte[] key, byte[] iv) {
        return encryptFromString(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsHexFromString(String data, byte[] key, byte[] iv) {
        return encryptAsHexFromString(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsBase64FromString(String data, byte[] key, byte[] iv) {
        return encryptAsBase64FromString(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcEncryptFromString(String data, String key, String iv) {
        return encryptFromString(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsHexFromString(String data, String key, String iv) {
        return encryptAsHexFromString(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcEncryptAsBase64FromString(String data, String key, String iv) {
        return encryptAsBase64FromString(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesEcbDecrypt(byte[] data, byte[] key) {
        return decrypt(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] aesEcbDecryptFromHex(String data, byte[] key) {
        return decryptFromHex(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] aesEcbDecryptFromBase64(String data, byte[] key) {
        return decryptFromBase64(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] aesEcbDecrypt(byte[] data, String key) {
        return decrypt(getAesEcbCipher(), data, key, (String)null);
    }

    public static byte[] aesEcbDecryptFromHex(String data, String key) {
        return decryptFromHex(getAesEcbCipher(), data, key, (String)null);
    }

    public static byte[] aesEcbDecryptFromBase64(String data, String key) {
        return decryptFromBase64(getAesEcbCipher(), data, key, (String)null);
    }

    public static byte[] aesCbcDecrypt(byte[] data, byte[] key, byte[] iv) {
        return decrypt(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcDecryptFromHex(String data, byte[] key, byte[] iv) {
        return decryptFromHex(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcDecryptFromBase64(String data, byte[] key, byte[] iv) {
        return decryptFromBase64(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcDecrypt(byte[] data, String key, String iv) {
        return decrypt(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcDecryptFromHex(String data, String key, String iv) {
        return decryptFromHex(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcDecryptFromBase64(String data, String key, String iv) {
        return decryptFromBase64(getAesCbcCipher(), data, key, iv);
    }

    public static String aesEcbDecryptAsString(byte[] data, byte[] key) {
        return decryptAsString(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbDecryptAsStringFromHex(String data, byte[] key) {
        return decryptAsStringFromHex(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbDecryptAsStringFromBase64(String data, byte[] key) {
        return decryptAsStringFromBase64(getAesEcbCipher(), data, key, (byte[])null);
    }

    public static String aesEcbDecryptAsString(byte[] data, String key) {
        return decryptAsString(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesEcbDecryptAsStringFromHex(String data, String key) {
        return decryptAsStringFromHex(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesEcbDecryptAsStringFromBase64(String data, String key) {
        return decryptAsStringFromBase64(getAesEcbCipher(), data, key, (String)null);
    }

    public static String aesCbcDecryptAsString(byte[] data, byte[] key, byte[] iv) {
        return decryptAsString(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcDecryptAsStringFromHex(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromHex(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcDecryptAsStringFromBase64(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromBase64(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] aesCbcDecryptAsString(byte[] data, String key, String iv) {
        return decrypt(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcDecryptAsStringFromHex(String data, String key, String iv) {
        return decryptAsStringFromHex(getAesCbcCipher(), data, key, iv);
    }

    public static String aesCbcDecryptAsStringFromBase64(String data, String key, String iv) {
        return decryptAsStringFromBase64(getAesCbcCipher(), data, key, iv);
    }

    public static byte[] desEcbEncrypt(byte[] data, byte[] key) {
        return encrypt(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbEncryptAsHex(byte[] data, byte[] key) {
        return encryptAsHex(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbEncryptAsBase64(byte[] data, byte[] key) {
        return encryptAsBase64(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desEcbEncrypt(byte[] data, String key) {
        return encrypt(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desEcbEncryptAsHex(byte[] data, String key) {
        return encryptAsHex(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desEcbEncryptAsBase64(byte[] data, String key) {
        return encryptAsBase64(getDesEcbCipher(), data, key, (String)null);
    }

    public static byte[] desCbcEncrypt(byte[] data, byte[] key, byte[] iv) {
        return encrypt(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsHex(byte[] data, byte[] key, byte[] iv) {
        return encryptAsHex(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsBase64(byte[] data, byte[] key, byte[] iv) {
        return encryptAsBase64(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcEncrypt(byte[] data, String key, String iv) {
        return encrypt(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsHex(byte[] data, String key, String iv) {
        return encryptAsHex(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsBase64(byte[] data, String key, String iv) {
        return encryptAsBase64(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desEcbEncryptFromString(String data, byte[] key) {
        return encryptFromString(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbEncryptAsHexFromString(String data, byte[] key) {
        return encryptAsHexFromString(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbEncryptAsBase64FromString(String data, byte[] key) {
        return encryptAsBase64FromString(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desEcbEncryptFromString(String data, String key) {
        return encryptFromString(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desEcbEncryptAsHexFromString(String data, String key) {
        return encryptAsHexFromString(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desEcbEncryptAsBase64FromString(String data, String key) {
        return encryptAsBase64FromString(getDesEcbCipher(), data, key, (String)null);
    }

    public static byte[] desCbcEncryptFromString(String data, byte[] key, byte[] iv) {
        return encryptFromString(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsHexFromString(String data, byte[] key, byte[] iv) {
        return encryptAsHexFromString(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsBase64FromString(String data, byte[] key, byte[] iv) {
        return encryptAsBase64FromString(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcEncryptFromString(String data, String key, String iv) {
        return encryptFromString(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsHexFromString(String data, String key, String iv) {
        return encryptAsHexFromString(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcEncryptAsBase64FromString(String data, String key, String iv) {
        return encryptAsBase64FromString(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desEcbDecrypt(byte[] data, byte[] key) {
        return decrypt(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desEcbDecryptFromHex(String data, byte[] key) {
        return decryptFromHex(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desEcbDecryptFromBase64(String data, byte[] key) {
        return decryptFromBase64(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desEcbDecrypt(byte[] data, String key) {
        return decrypt(getDesEcbCipher(), data, key, (String)null);
    }

    public static byte[] desEcbDecryptFromHex(String data, String key) {
        return decryptFromHex(getDesEcbCipher(), data, key, (String)null);
    }

    public static byte[] desEcbDecryptFromBase64(String data, String key) {
        return decryptFromBase64(getDesEcbCipher(), data, key, (String)null);
    }

    public static byte[] desCbcDecrypt(byte[] data, byte[] key, byte[] iv) {
        return decrypt(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcDecryptFromHex(String data, byte[] key, byte[] iv) {
        return decryptFromHex(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcDecryptFromBase64(String data, byte[] key, byte[] iv) {
        return decryptFromBase64(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcDecrypt(byte[] data, String key, String iv) {
        return decrypt(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcDecryptFromHex(String data, String key, String iv) {
        return decryptFromHex(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcDecryptFromBase64(String data, String key, String iv) {
        return decryptFromBase64(getDesCbcCipher(), data, key, iv);
    }

    public static String desEcbDecryptAsString(byte[] data, byte[] key) {
        return decryptAsString(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbDecryptAsStringFromHex(String data, byte[] key) {
        return decryptAsStringFromHex(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbDecryptAsStringFromBase64(String data, byte[] key) {
        return decryptAsStringFromBase64(getDesEcbCipher(), data, key, (byte[])null);
    }

    public static String desEcbDecryptAsString(byte[] data, String key) {
        return decryptAsString(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desEcbDecryptAsStringFromHex(String data, String key) {
        return decryptAsStringFromHex(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desEcbDecryptAsStringFromBase64(String data, String key) {
        return decryptAsStringFromBase64(getDesEcbCipher(), data, key, (String)null);
    }

    public static String desCbcDecryptAsString(byte[] data, byte[] key, byte[] iv) {
        return decryptAsString(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcDecryptAsStringFromHex(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromHex(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcDecryptAsStringFromBase64(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromBase64(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desCbcDecryptAsString(byte[] data, String key, String iv) {
        return decrypt(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcDecryptAsStringFromHex(String data, String key, String iv) {
        return decryptAsStringFromHex(getDesCbcCipher(), data, key, iv);
    }

    public static String desCbcDecryptAsStringFromBase64(String data, String key, String iv) {
        return decryptAsStringFromBase64(getDesCbcCipher(), data, key, iv);
    }

    public static byte[] desedeEcbEncrypt(byte[] data, byte[] key) {
        return encrypt(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbEncryptAsHex(byte[] data, byte[] key) {
        return encryptAsHex(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbEncryptAsBase64(byte[] data, byte[] key) {
        return encryptAsBase64(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desedeEcbEncrypt(byte[] data, String key) {
        return encrypt(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeEcbEncryptAsHex(byte[] data, String key) {
        return encryptAsHex(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeEcbEncryptAsBase64(byte[] data, String key) {
        return encryptAsBase64(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static byte[] desedeCbcEncrypt(byte[] data, byte[] key, byte[] iv) {
        return encrypt(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsHex(byte[] data, byte[] key, byte[] iv) {
        return encryptAsHex(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsBase64(byte[] data, byte[] key, byte[] iv) {
        return encryptAsBase64(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcEncrypt(byte[] data, String key, String iv) {
        return encrypt(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsHex(byte[] data, String key, String iv) {
        return encryptAsHex(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsBase64(byte[] data, String key, String iv) {
        return encryptAsBase64(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeEcbEncryptFromString(String data, byte[] key) {
        return encryptFromString(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbEncryptAsHexFromString(String data, byte[] key) {
        return encryptAsHexFromString(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbEncryptAsBase64FromString(String data, byte[] key) {
        return encryptAsBase64FromString(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desedeEcbEncryptFromString(String data, String key) {
        return encryptFromString(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeEcbEncryptAsHexFromString(String data, String key) {
        return encryptAsHexFromString(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeEcbEncryptAsBase64FromString(String data, String key) {
        return encryptAsBase64FromString(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static byte[] desedeCbcEncryptFromString(String data, byte[] key, byte[] iv) {
        return encryptFromString(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsHexFromString(String data, byte[] key, byte[] iv) {
        return encryptAsHexFromString(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsBase64FromString(String data, byte[] key, byte[] iv) {
        return encryptAsBase64FromString(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcEncryptFromString(String data, String key, String iv) {
        return encryptFromString(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsHexFromString(String data, String key, String iv) {
        return encryptAsHexFromString(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcEncryptAsBase64FromString(String data, String key, String iv) {
        return encryptAsBase64FromString(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeEcbDecrypt(byte[] data, byte[] key) {
        return decrypt(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desedeEcbDecryptFromHex(String data, byte[] key) {
        return decryptFromHex(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desedeEcbDecryptFromBase64(String data, byte[] key) {
        return decryptFromBase64(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static byte[] desedeEcbDecrypt(byte[] data, String key) {
        return decrypt(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static byte[] desedeEcbDecryptFromHex(String data, String key) {
        return decryptFromHex(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static byte[] desedeEcbDecryptFromBase64(String data, String key) {
        return decryptFromBase64(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static byte[] desedeCbcDecrypt(byte[] data, byte[] key, byte[] iv) {
        return decrypt(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcDecryptFromHex(String data, byte[] key, byte[] iv) {
        return decryptFromHex(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcDecryptFromBase64(String data, byte[] key, byte[] iv) {
        return decryptFromBase64(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcDecrypt(byte[] data, String key, String iv) {
        return decrypt(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcDecryptFromHex(String data, String key, String iv) {
        return decryptFromHex(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcDecryptFromBase64(String data, String key, String iv) {
        return decryptFromBase64(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeEcbDecryptAsString(byte[] data, byte[] key) {
        return decryptAsString(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbDecryptAsStringFromHex(String data, byte[] key) {
        return decryptAsStringFromHex(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbDecryptAsStringFromBase64(String data, byte[] key) {
        return decryptAsStringFromBase64(getDesedeEcbCipher(), data, key, (byte[])null);
    }

    public static String desedeEcbDecryptAsString(byte[] data, String key) {
        return decryptAsString(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeEcbDecryptAsStringFromHex(String data, String key) {
        return decryptAsStringFromHex(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeEcbDecryptAsStringFromBase64(String data, String key) {
        return decryptAsStringFromBase64(getDesedeEcbCipher(), data, key, (String)null);
    }

    public static String desedeCbcDecryptAsString(byte[] data, byte[] key, byte[] iv) {
        return decryptAsString(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcDecryptAsStringFromHex(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromHex(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcDecryptAsStringFromBase64(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromBase64(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] desedeCbcDecryptAsString(byte[] data, String key, String iv) {
        return decrypt(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcDecryptAsStringFromHex(String data, String key, String iv) {
        return decryptAsStringFromHex(getDesedeCbcCipher(), data, key, iv);
    }

    public static String desedeCbcDecryptAsStringFromBase64(String data, String key, String iv) {
        return decryptAsStringFromBase64(getDesedeCbcCipher(), data, key, iv);
    }

    public static byte[] sm4EcbEncrypt(byte[] data, byte[] key) {
        return encrypt(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbEncryptAsHex(byte[] data, byte[] key) {
        return encryptAsHex(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbEncryptAsBase64(byte[] data, byte[] key) {
        return encryptAsBase64(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static byte[] sm4EcbEncrypt(byte[] data, String key) {
        return encrypt(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4EcbEncryptAsHex(byte[] data, String key) {
        return encryptAsHex(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4EcbEncryptAsBase64(byte[] data, String key) {
        return encryptAsBase64(getSm4EcbCipher(), data, key, (String)null);
    }

    public static byte[] sm4CbcEncrypt(byte[] data, byte[] key, byte[] iv) {
        return encrypt(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsHex(byte[] data, byte[] key, byte[] iv) {
        return encryptAsHex(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsBase64(byte[] data, byte[] key, byte[] iv) {
        return encryptAsBase64(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcEncrypt(byte[] data, String key, String iv) {
        return encrypt(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsHex(byte[] data, String key, String iv) {
        return encryptAsHex(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsBase64(byte[] data, String key, String iv) {
        return encryptAsBase64(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4EcbEncryptFromString(String data, byte[] key) {
        return encryptFromString(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbEncryptAsHexFromString(String data, byte[] key) {
        return encryptAsHexFromString(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbEncryptAsBase64FromString(String data, byte[] key) {
        return encryptAsBase64FromString(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static byte[] sm4EcbEncryptFromString(String data, String key) {
        return encryptFromString(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4EcbEncryptAsHexFromString(String data, String key) {
        return encryptAsHexFromString(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4EcbEncryptAsBase64FromString(String data, String key) {
        return encryptAsBase64FromString(getSm4EcbCipher(), data, key, (String)null);
    }

    public static byte[] sm4CbcEncryptFromString(String data, byte[] key, byte[] iv) {
        return encryptFromString(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsHexFromString(String data, byte[] key, byte[] iv) {
        return encryptAsHexFromString(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsBase64FromString(String data, byte[] key, byte[] iv) {
        return encryptAsBase64FromString(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcEncryptFromString(String data, String key, String iv) {
        return encryptFromString(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsHexFromString(String data, String key, String iv) {
        return encryptAsHexFromString(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcEncryptAsBase64FromString(String data, String key, String iv) {
        return encryptAsBase64FromString(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4EcbDecrypt(byte[] data, byte[] key) {
        return decrypt(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static byte[] sm4EcbDecryptFromHex(String data, byte[] key) {
        return decryptFromHex(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static byte[] sm4EcbDecryptFromBase64(String data, byte[] key) {
        return decryptFromBase64(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static byte[] sm4EcbDecrypt(byte[] data, String key) {
        return decrypt(getSm4EcbCipher(), data, key, (String)null);
    }

    public static byte[] sm4EcbDecryptFromHex(String data, String key) {
        return decryptFromHex(getSm4EcbCipher(), data, key, (String)null);
    }

    public static byte[] sm4EcbDecryptFromBase64(String data, String key) {
        return decryptFromBase64(getSm4EcbCipher(), data, key, (String)null);
    }

    public static byte[] sm4CbcDecrypt(byte[] data, byte[] key, byte[] iv) {
        return decrypt(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcDecryptFromHex(String data, byte[] key, byte[] iv) {
        return decryptFromHex(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcDecryptFromBase64(String data, byte[] key, byte[] iv) {
        return decryptFromBase64(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcDecrypt(byte[] data, String key, String iv) {
        return decrypt(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcDecryptFromHex(String data, String key, String iv) {
        return decryptFromHex(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcDecryptFromBase64(String data, String key, String iv) {
        return decryptFromBase64(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4EcbDecryptAsString(byte[] data, byte[] key) {
        return decryptAsString(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbDecryptAsStringFromHex(String data, byte[] key) {
        return decryptAsStringFromHex(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbDecryptAsStringFromBase64(String data, byte[] key) {
        return decryptAsStringFromBase64(getSm4EcbCipher(), data, key, (byte[])null);
    }

    public static String sm4EcbDecryptAsString(byte[] data, String key) {
        return decryptAsString(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4EcbDecryptAsStringFromHex(String data, String key) {
        return decryptAsStringFromHex(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4EcbDecryptAsStringFromBase64(String data, String key) {
        return decryptAsStringFromBase64(getSm4EcbCipher(), data, key, (String)null);
    }

    public static String sm4CbcDecryptAsString(byte[] data, byte[] key, byte[] iv) {
        return decryptAsString(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcDecryptAsStringFromHex(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromHex(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcDecryptAsStringFromBase64(String data, byte[] key, byte[] iv) {
        return decryptAsStringFromBase64(getSm4CbcCipher(), data, key, iv);
    }

    public static byte[] sm4CbcDecryptAsString(byte[] data, String key, String iv) {
        return decrypt(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcDecryptAsStringFromHex(String data, String key, String iv) {
        return decryptAsStringFromHex(getSm4CbcCipher(), data, key, iv);
    }

    public static String sm4CbcDecryptAsStringFromBase64(String data, String key, String iv) {
        return decryptAsStringFromBase64(getSm4CbcCipher(), data, key, iv);
    }

    static {
        ALGORITHM_KEY_LENS.put("AES", Integer.valueOf(16));
        ALGORITHM_KEY_LENS.put("DES", Integer.valueOf(8));
        ALGORITHM_KEY_LENS.put("DESede", Integer.valueOf(24));
        ALGORITHM_KEY_LENS.put("SM4", Integer.valueOf(16));
    }

    private static IvParameterSpec AES_IV_DEFAULT = new IvParameterSpec("0102030405060708".getBytes());

    private static IvParameterSpec DES_IV_DEFAULT = new IvParameterSpec("01020304".getBytes());

    private static IvParameterSpec DESEDE_IV_DEFAULT = new IvParameterSpec("01020304".getBytes());

    private static IvParameterSpec SM4_IV_DEFAULT = new IvParameterSpec("0102030405060708".getBytes());

    private static Map<String, IvParameterSpec> ALGORITHM_IV_DEFAULTS = new ConcurrentHashMap<>();

    static {
        ALGORITHM_IV_DEFAULTS.put("AES", AES_IV_DEFAULT);
        ALGORITHM_IV_DEFAULTS.put("DES", DES_IV_DEFAULT);
        ALGORITHM_IV_DEFAULTS.put("DESede", DESEDE_IV_DEFAULT);
        ALGORITHM_IV_DEFAULTS.put("SM4", SM4_IV_DEFAULT);
    }

    private static Map<String, Integer> ALGORITHM_IV_LENS = new ConcurrentHashMap<>();

    static {
        ALGORITHM_IV_LENS.put("AES", Integer.valueOf(16));
        ALGORITHM_IV_LENS.put("DES", Integer.valueOf(8));
        ALGORITHM_IV_LENS.put("DESede", Integer.valueOf(8));
        ALGORITHM_IV_LENS.put("SM4", Integer.valueOf(16));
    }
}
