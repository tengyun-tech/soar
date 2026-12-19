package com.soar.crypto.core;

import com.soar.crypto.provider.ProviderUtils;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.binary.Hex;

import java.security.*;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.InvalidKeySpecException;

public class EasySignerUtils {
    private static byte[] sign(Signature sign, PrivateKey privateKey, PublicKey publicKey, byte[] data, AlgorithmParameterSpec algorithmParameterSpec) {
        try {
            if (algorithmParameterSpec != null)
                sign.setParameter(algorithmParameterSpec);
            sign.initSign(ProviderUtils.transferPrivateKey(privateKey, publicKey), new SecureRandom());
            sign.update(data, 0, data.length);
            return sign.sign();
        } catch (InvalidKeyException|java.security.InvalidAlgorithmParameterException|java.security.SignatureException var6) {
            throw new IllegalArgumentException(var6.getMessage());
        }
    }

    private static boolean verify(Signature verify, PublicKey publicKey, byte[] data, byte[] signature, AlgorithmParameterSpec algorithmParameterSpec) {
        try {
            if (algorithmParameterSpec != null)
                verify.setParameter(algorithmParameterSpec);
            verify.initVerify(publicKey);
            verify.update(data, 0, data.length);
            return verify.verify(signature);
        } catch (InvalidKeyException|java.security.InvalidAlgorithmParameterException|java.security.SignatureException var6) {
            throw new IllegalArgumentException(var6.getMessage());
        }
    }

    public static Signature getSignature(String algorithm) {
        return ProviderUtils.getSignature(algorithm);
    }

    public static Signature getSHA256withRSASignature() {
        return getSignature("SHA256withRSA");
    }

    public static Signature getSM3withSM2Signature() {
        return getSignature("SM3withSM2");
    }

    public static byte[] signSHA256withRSA(PrivateKey privateKey, PublicKey publicKey, byte[] data) {
        return sign(getSHA256withRSASignature(), privateKey, publicKey, data, (AlgorithmParameterSpec)null);
    }

    public static byte[] signSHA256withRSAPkcs8(byte[] pkcs8Bytes, byte[] x509Bytes, byte[] data) {
        try {
            return signSHA256withRSA(CryptHelper.getPrivatekeyFromPkcs8("RSA", pkcs8Bytes), CryptHelper.getPublickeyFromX509Bytes("RSA", x509Bytes), data);
        } catch (InvalidKeySpecException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static byte[] signSHA256withRSAPkcs8(String pkcs8Base64, String x509Base64, byte[] data) {
        return signSHA256withRSAPkcs8(Base64.decodeBase64(pkcs8Base64), Base64.decodeBase64(x509Base64), data);
    }

    public static boolean verifySHA256withRSA(PublicKey publicKey, byte[] data, byte[] signature) {
        return verify(getSHA256withRSASignature(), publicKey, data, signature, (AlgorithmParameterSpec)null);
    }

    public static boolean verifySHA256withRSAX509(byte[] x509Bytes, byte[] data, byte[] signature) {
        try {
            return verifySHA256withRSA(CryptHelper.getPublickeyFromX509Bytes("RSA", x509Bytes), data, signature);
        } catch (InvalidKeySpecException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static boolean verifySHA256withRSAX509(String x509Base64, byte[] data, byte[] signature) {
        return verifySHA256withRSAX509(Base64.decodeBase64(x509Base64), data, signature);
    }

    public static byte[] signSM3withSM2(PrivateKey privateKey, PublicKey publicKey, byte[] data) {
        return CryptHelper.rsAsn1ToPlainByteArray(signSM3withSM2Asn1Rs(privateKey, publicKey, data));
    }

    public static byte[] signSM3withSM2Pkcs8(byte[] pkcs8Bytes, byte[] x509Bytes, byte[] data) {
        try {
            return signSM3withSM2(CryptHelper.getPrivatekeyFromPkcs8("EC", pkcs8Bytes), CryptHelper.getPublickeyFromX509Bytes("EC", x509Bytes), data);
        } catch (InvalidKeySpecException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static byte[] signSM3withSM2Pkcs8(String pkcs8Base64, String x509Base64, byte[] data) {
        return signSM3withSM2Pkcs8(Base64.decodeBase64(pkcs8Base64), Base64.decodeBase64(x509Base64), data);
    }

    public static byte[] signSM3withSM2DBytes(byte[] dBytes, byte[] xyBytes, byte[] data) {
        try {
            return signSM3withSM2(CryptHelper.getPrivatekeyFromDBytes(dBytes), CryptHelper.getPublickeyFromXYBytes(xyBytes), data);
        } catch (InvalidKeySpecException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static byte[] signSM3withSM2DHex(String dHex, String xyHex, byte[] data) {
        try {
            return signSM3withSM2DBytes(Hex.decodeHex(dHex), Hex.decodeHex(xyHex), data);
        } catch (DecoderException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static byte[] signSM3withSM2DBase64(String dBase64, String xyBase64, byte[] data) {
        return signSM3withSM2DBytes(Base64.decodeBase64(dBase64), Base64.decodeBase64(xyBase64), data);
    }

    public static boolean verifySM3withSM2(PublicKey publicKey, byte[] data, byte[] signature) {
        return verifySM3withSM2Asn1Rs(publicKey, data, CryptHelper.rsPlainByteArrayToAsn1(signature));
    }

    public static boolean verifySM3withSM2X509(byte[] x509Bytes, byte[] data, byte[] signature) {
        try {
            return verifySM3withSM2(CryptHelper.getPublickeyFromX509Bytes("EC", x509Bytes), data, signature);
        } catch (InvalidKeySpecException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static boolean verifySM3withSM2X509(String x509Base64, byte[] data, byte[] signature) {
        return verifySM3withSM2X509(Base64.decodeBase64(x509Base64), data, signature);
    }

    public static boolean verifySM3withSM2XYBytes(byte[] xyBytes, byte[] data, byte[] signature) {
        try {
            return verifySM3withSM2(CryptHelper.getPublickeyFromXYBytes(xyBytes), data, signature);
        } catch (InvalidKeySpecException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static boolean verifySM3withSM2XYHex(String xyHex, byte[] data, byte[] signature) {
        try {
            return verifySM3withSM2XYBytes(Hex.decodeHex(xyHex), data, signature);
        } catch (DecoderException var4) {
            throw new IllegalArgumentException(var4.getMessage());
        }
    }

    public static boolean verifySM3withSM2XYBase64(String xyBase64, byte[] data, byte[] signature) {
        return verifySM3withSM2XYBytes(Base64.decodeBase64(xyBase64), data, signature);
    }

    public static byte[] signSM3withSM2Asn1Rs(PrivateKey privateKey, PublicKey publicKey, byte[] data) {
        return sign(getSM3withSM2Signature(), privateKey, publicKey, data, ProviderUtils.getDefaultId("SM2"));
    }

    public static boolean verifySM3withSM2Asn1Rs(PublicKey publicKey, byte[] data, byte[] signature) {
        return verify(getSM3withSM2Signature(), publicKey, data, signature, ProviderUtils.getDefaultId("SM2"));
    }

    public static byte[] signSM3withSM2(PrivateKey privateKey, PublicKey publicKey, byte[] data, byte[] uid) {
        return CryptHelper.rsAsn1ToPlainByteArray(signSM3withSM2Asn1Rs(privateKey, publicKey, data, uid));
    }

    public static byte[] signSM3withSM2Pkcs8(byte[] pkcs8Bytes, byte[] x509Bytes, byte[] data, byte[] uid) {
        try {
            return signSM3withSM2(CryptHelper.getPrivatekeyFromPkcs8("EC", pkcs8Bytes), CryptHelper.getPublickeyFromX509Bytes("EC", x509Bytes), data, uid);
        } catch (InvalidKeySpecException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static byte[] signSM3withSM2Pkcs8(String pkcs8Base64, String x509Base64, byte[] data, byte[] uid) {
        return signSM3withSM2Pkcs8(Base64.decodeBase64(pkcs8Base64), Base64.decodeBase64(x509Base64), data, uid);
    }

    public static byte[] signSM3withSM2DBytes(byte[] dBytes, byte[] xyBytes, byte[] data, byte[] uid) {
        try {
            return signSM3withSM2(CryptHelper.getPrivatekeyFromDBytes(dBytes), CryptHelper.getPublickeyFromXYBytes(xyBytes), data, uid);
        } catch (InvalidKeySpecException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static byte[] signSM3withSM2DHex(String dHex, String xyHex, byte[] data, byte[] uid) {
        try {
            return signSM3withSM2DBytes(Hex.decodeHex(dHex), Hex.decodeHex(xyHex), data, uid);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static byte[] signSM3withSM2DBase64(String dBase64, String xyBase64, byte[] data, byte[] uid) {
        return signSM3withSM2DBytes(Base64.decodeBase64(dBase64), Base64.decodeBase64(xyBase64), data, uid);
    }

    public static boolean verifySM3withSM2(PublicKey publicKey, byte[] data, byte[] signature, byte[] uid) {
        return verifySM3withSM2Asn1Rs(publicKey, data, CryptHelper.rsPlainByteArrayToAsn1(signature), uid);
    }

    public static boolean verifySM3withSM2X509(byte[] x509Bytes, byte[] data, byte[] signature, byte[] uid) {
        try {
            return verifySM3withSM2(CryptHelper.getPublickeyFromX509Bytes("EC", x509Bytes), data, signature, uid);
        } catch (InvalidKeySpecException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static boolean verifySM3withSM2X509(String x509Base64, byte[] data, byte[] signature, byte[] uid) {
        return verifySM3withSM2X509(Base64.decodeBase64(x509Base64), data, signature, uid);
    }

    public static boolean verifySM3withSM2XYBytes(byte[] xyBytes, byte[] data, byte[] signature, byte[] uid) {
        try {
            return verifySM3withSM2(CryptHelper.getPublickeyFromXYBytes(xyBytes), data, signature, uid);
        } catch (InvalidKeySpecException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static boolean verifySM3withSM2XYHex(String xyHex, byte[] data, byte[] signature, byte[] uid) {
        try {
            return verifySM3withSM2XYBytes(Hex.decodeHex(xyHex), data, signature, uid);
        } catch (DecoderException var5) {
            throw new IllegalArgumentException(var5.getMessage());
        }
    }

    public static boolean verifySM3withSM2XYBase64(String xyBase64, byte[] data, byte[] signature, byte[] uid) {
        return verifySM3withSM2XYBytes(Base64.decodeBase64(xyBase64), data, signature, uid);
    }

    public static byte[] signSM3withSM2Asn1Rs(PrivateKey privateKey, PublicKey publicKey, byte[] data, byte[] uid) {
        return sign(getSM3withSM2Signature(), privateKey, publicKey, data, ProviderUtils.createAlgorithmParameterSpec("SM2", uid));
    }

    public static boolean verifySM3withSM2Asn1Rs(PublicKey publicKey, byte[] data, byte[] signature, byte[] uid) {
        return verify(getSM3withSM2Signature(), publicKey, data, signature, ProviderUtils.createAlgorithmParameterSpec("SM2", uid));
    }
}
