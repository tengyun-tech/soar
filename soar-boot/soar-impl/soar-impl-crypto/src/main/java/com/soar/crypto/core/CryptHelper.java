package com.soar.crypto.core;

import com.soar.crypto.provider.ProviderUtils;
import org.apache.commons.codec.binary.Hex;
import org.bouncycastle.asn1.*;
import org.bouncycastle.asn1.gm.GMNamedCurves;
import org.bouncycastle.asn1.x9.X9ECParameters;
import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPrivateKey;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPublicKey;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.jce.spec.ECPrivateKeySpec;
import org.bouncycastle.jce.spec.ECPublicKeySpec;
import org.bouncycastle.util.BigIntegers;

import java.io.IOException;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;

public final class CryptHelper {
    public static X9ECParameters x9ECParameters = GMNamedCurves.getByName("sm2p256v1");
    public static ECDomainParameters ecDomainParameters = new ECDomainParameters(x9ECParameters.getCurve(), x9ECParameters.getG(), x9ECParameters.getN());
    public static ECParameterSpec ecParameterSpec = new ECParameterSpec(x9ECParameters.getCurve(), x9ECParameters.getG(), x9ECParameters.getN());

    private static final int RS_LEN = 32;

    public static byte[] changeC1C2C3ToC1C3C2(byte[] c1c2c3) {
        byte[] result = new byte[c1c2c3.length];
        System.arraycopy(c1c2c3, 0, result, 0, 65);
        System.arraycopy(c1c2c3, c1c2c3.length - 32, result, 65, 32);
        System.arraycopy(c1c2c3, 65, result, 97, c1c2c3.length - 65 - 32);
        return result;
    }

    public static byte[] changeC1C3C2ToC1C2C3(byte[] c1c3c2) {
        byte[] result = new byte[c1c3c2.length];
        System.arraycopy(c1c3c2, 0, result, 0, 65);
        System.arraycopy(c1c3c2, 97, result, 65, c1c3c2.length - 65 - 32);
        System.arraycopy(c1c3c2, 65, result, c1c3c2.length - 32, 32);
        return result;
    }

    private static byte[] bigIntToFixexLengthBytes(BigInteger rOrS) {
        byte[] rs = rOrS.toByteArray();
        if (rs.length == 32) {
            return rs;
        }
        if (rs.length == 33 && rs[0] == 0) {
            return Arrays.copyOfRange(rs, 1, 33);
        }
        if (rs.length < 32) {
            byte[] result = new byte[32];
            Arrays.fill(result, (byte)0);
            System.arraycopy(rs, 0, result, 32 - rs.length, rs.length);
            return result;
        }
        throw new RuntimeException("err rs: " + Hex.encodeHexString(rs));
    }

    public static byte[] rsAsn1ToPlainByteArray(byte[] rsDer) {
        ASN1Sequence seq = ASN1Sequence.getInstance(rsDer);
        byte[] r = bigIntToFixexLengthBytes(ASN1Integer.getInstance(seq.getObjectAt(0)).getValue());
        byte[] s = bigIntToFixexLengthBytes(ASN1Integer.getInstance(seq.getObjectAt(1)).getValue());
        byte[] result = new byte[64];
        System.arraycopy(r, 0, result, 0, r.length);
        System.arraycopy(s, 0, result, 32, s.length);
        return result;
    }

    public static byte[] rsPlainByteArrayToAsn1(byte[] sign) {
        if (sign.length != 64)
            throw new RuntimeException("err rs. ");
        BigInteger r = new BigInteger(1, Arrays.copyOfRange(sign, 0, 32));
        BigInteger s = new BigInteger(1, Arrays.copyOfRange(sign, 32, 64));
        ASN1EncodableVector v = new ASN1EncodableVector();
        v.add(new ASN1Integer(r));
        v.add(new ASN1Integer(s));
        try {
            return (new DERSequence(v)).getEncoded("DER");
        } catch (IOException var5) {
            throw new RuntimeException(var5);
        }
    }

    public static BCECPrivateKey getBCECPrivatekeyFromD(BigInteger d) {
        ECPrivateKeySpec ecPrivateKeySpec = new ECPrivateKeySpec(d, ecParameterSpec);
        return new BCECPrivateKey("EC", ecPrivateKeySpec, BouncyCastleProvider.CONFIGURATION);
    }

    public static BCECPrivateKey getBCECPrivatekeyFromDBytes(byte[] dBytes) {
        BigInteger d = BigIntegers.fromUnsignedByteArray(dBytes);
        return getBCECPrivatekeyFromD(d);
    }

    public static PrivateKey getPrivatekeyFromD(BigInteger d) throws InvalidKeySpecException {
        BCECPrivateKey bcecPrivateKey = getBCECPrivatekeyFromD(d);
        byte[] pkcs8Bytes = bcecPrivateKey.getEncoded();
        return getPrivatekeyFromPkcs8("EC", pkcs8Bytes);
    }

    public static PrivateKey getPrivatekeyFromDBytes(byte[] dBytes) throws InvalidKeySpecException {
        BCECPrivateKey bcecPrivateKey = getBCECPrivatekeyFromDBytes(dBytes);
        byte[] pkcs8Bytes = bcecPrivateKey.getEncoded();
        return getPrivatekeyFromPkcs8("EC", pkcs8Bytes);
    }

    public static PrivateKey getPrivatekeyFromPkcs8(String algorithm, byte[] pkcs8Bytes) throws InvalidKeySpecException {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(pkcs8Bytes);
        KeyFactory keyFactory = ProviderUtils.getKeyFactory(algorithm);
        return keyFactory.generatePrivate(pkcs8EncodedKeySpec);
    }

    public static BCECPublicKey getBCECPublickeyFromXY(BigInteger x, BigInteger y) {
        ECPublicKeySpec ecPublicKeySpec = new ECPublicKeySpec(x9ECParameters.getCurve().createPoint(x, y), ecParameterSpec);
        return new BCECPublicKey("EC", ecPublicKeySpec, BouncyCastleProvider.CONFIGURATION);
    }

    public static BCECPublicKey getBCECPublickeyFromXYBytes(byte[] xyBytes) {
        BigInteger x;
        BigInteger y;
        if (xyBytes.length != 64 && xyBytes.length != 65) {
            throw new RuntimeException("err key length");
        }
        if (xyBytes.length > 64) {
            x = BigIntegers.fromUnsignedByteArray(xyBytes, 1, 32);
            y = BigIntegers.fromUnsignedByteArray(xyBytes, 33, 32);
        } else {
            x = BigIntegers.fromUnsignedByteArray(xyBytes, 0, 32);
            y = BigIntegers.fromUnsignedByteArray(xyBytes, 32, 32);
        }
        return getBCECPublickeyFromXY(x, y);
    }

    public static PublicKey getPublickeyFromXY(BigInteger x, BigInteger y) throws InvalidKeySpecException {
        BCECPublicKey bcecPublicKey = getBCECPublickeyFromXY(x, y);
        byte[] x509Bytes = bcecPublicKey.getEncoded();
        return getPublickeyFromX509Bytes("EC", x509Bytes);
    }

    public static PublicKey getPublickeyFromXYBytes(byte[] xyBytes) throws InvalidKeySpecException {
        BCECPublicKey bcecPublicKey = getBCECPublickeyFromXYBytes(xyBytes);
        byte[] x509Bytes = bcecPublicKey.getEncoded();
        String algorithm = ProviderUtils.getProviderService().transferKeyAlgorithm("EC");
        KeyFactory keyFactory = ProviderUtils.getKeyFactory(algorithm);
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(x509Bytes);
        return keyFactory.generatePublic(x509EncodedKeySpec);
    }

    public static PublicKey getPublickeyFromX509Bytes(String algorithm, byte[] x509Bytes) throws InvalidKeySpecException {
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(x509Bytes);
        KeyFactory keyFactory = ProviderUtils.getKeyFactory(algorithm);
        return keyFactory.generatePublic(x509EncodedKeySpec);
    }

    public static byte[] getXYBytesFromXY(BigInteger x, BigInteger y) {
        byte[] bytes = new byte[65];
        bytes[0] = 4;
        System.arraycopy(BigIntegers.asUnsignedByteArray(32, x), 0, bytes, 1, 32);
        System.arraycopy(BigIntegers.asUnsignedByteArray(32, y), 0, bytes, 33, 32);
        return bytes;
    }

    public static byte[] getDbytesFromD(BigInteger d) {
        return BigIntegers.asUnsignedByteArray(d);
    }

    public static boolean isHexString(String content) {
        byte[] contentBytes = content.getBytes();
        byte[] var2 = contentBytes;
        int var3 = contentBytes.length;
        for (int var4 = 0; var4 < var3; var4++) {
            byte v = var2[var4];
            if ((v < 48 || v > 57) && (v < 65 || v > 70) && (v < 97 || v > 102)) {
                return false;
            }
        }
        return true;
    }
}
