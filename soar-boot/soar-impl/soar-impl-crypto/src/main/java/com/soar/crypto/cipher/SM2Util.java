package com.soar.crypto.cipher;

import com.soar.crypto.core.CryptHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.bouncycastle.crypto.AsymmetricCipherKeyPair;
import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.generators.ECKeyPairGenerator;
import org.bouncycastle.crypto.params.*;
import org.bouncycastle.jcajce.provider.asymmetric.ec.BCECPublicKey;
import org.bouncycastle.jce.spec.ECParameterSpec;
import org.bouncycastle.math.ec.ECPoint;
import org.bouncycastle.util.encoders.Hex;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

/**
 * 类功能说明 (SM2CipherTool) 的实现类
 *
 * @author apple
 * @date 2022/6/29 20:17
 */
public class SM2Util {
    private static final Logger log = LoggerFactory.getLogger(SM2Util.class);

    /**
     * 生成公钥私钥对
     *
     * @param
     * @return java.lang.String["私钥","公钥"]
     * @author apple
     * @date 2022/6/29 21:11
     */
    public static String[] genKeyPair() {
        try {
            //生成密钥对
            ECDomainParameters domainParameters = new ECDomainParameters(CryptHelper.x9ECParameters.getCurve(), CryptHelper.x9ECParameters.getG(), CryptHelper.x9ECParameters.getN());
            ECKeyPairGenerator keyPairGenerator = new ECKeyPairGenerator();
            keyPairGenerator.init(new ECKeyGenerationParameters(domainParameters, SecureRandom.getInstance("SHA1PRNG")));
            AsymmetricCipherKeyPair asymmetricCipherKeyPair = keyPairGenerator.generateKeyPair();

            //私钥，16进制格式，自己保存，格式如a2081b5b81fbea0b6b973a3ab6dbbbc65b1164488bf22d8ae2ff0b8260f64853
            BigInteger privatekey = ((ECPrivateKeyParameters) asymmetricCipherKeyPair.getPrivate()).getD();
            String privateKeyHex = privatekey.toString(16);

            //公钥，16进制格式，发给前端，格式如04813d4d97ad31bd9d18d785f337f683233099d5abed09cb397152d50ac28cc0ba43711960e811d90453db5f5a9518d660858a8d0c57e359a8bf83427760ebcbba
            ECPoint ecPoint = ((ECPublicKeyParameters) asymmetricCipherKeyPair.getPublic()).getQ();
            String publicKeyHex = Hex.toHexString(ecPoint.getEncoded(false));

            return new String[]{privateKeyHex, publicKeyHex};
        }catch (Exception e){
            log.warn("生成 SM2 密钥对失败", e);
            return null;
        }
    }

    public static String decrypt(String privateKey, String cipherData) throws InvalidCipherTextException, InvalidKeySpecException {
        if(cipherData==null || cipherData.isEmpty()){
            return "";
        }
        byte[] cipherDataByte = Hex.decode(cipherData);

        //刚才的私钥Hex，先还原私钥
        BigInteger privateKeyD = new BigInteger(privateKey, 16);
        ECPrivateKeyParameters privateKeyParameters = new ECPrivateKeyParameters(privateKeyD, CryptHelper.ecDomainParameters);

        //用私钥解密
        SM2Engine sm2Engine = new SM2Engine(SM2Engine.Mode.C1C3C2);
        sm2Engine.init(false, privateKeyParameters);

        //processBlock得到Base64格式，记得解码
        byte[] arrayOfBytes = sm2Engine.processBlock(cipherDataByte, 0, cipherDataByte.length);
        //arrayOfBytes = Base64.getDecoder().decode(arrayOfBytes);
        //得到明文：SM2 Encryption Test
        return new String(arrayOfBytes);
    }

    public static String encrypt(String publicKey, String plainData){
        byte[] plainDataByte = plainData.getBytes(StandardCharsets.UTF_8);
        byte[] publicKeyByte = Hex.decode(publicKey);
        BCECPublicKey bcecPublicKey = CryptHelper.getBCECPublickeyFromXYBytes(publicKeyByte);
        return encrypt(bcecPublicKey, plainDataByte);
    }

    public static String encrypt(BCECPublicKey publicKey, byte[] data){
        //通过公钥对象获取公钥的基本域参数。
        ECParameterSpec ecParameterSpec = publicKey.getParameters();
        ECDomainParameters ecDomainParameters = new ECDomainParameters(ecParameterSpec.getCurve(),
                ecParameterSpec.getG(), ecParameterSpec.getN());
        //通过公钥值和公钥基本参数创建公钥参数对象
        ECPublicKeyParameters ecPublicKeyParameters = new ECPublicKeyParameters(publicKey.getQ(), ecDomainParameters);
        //根据加密模式实例化SM2公钥加密引擎
        SM2Engine sm2Engine = new SM2Engine(SM2Engine.Mode.C1C3C2);
        //初始化加密引擎
        sm2Engine.init(true, new ParametersWithRandom(ecPublicKeyParameters, new SecureRandom()));
        byte[] arrayOfBytes = null;
        try {
            //通过加密引擎对字节数串行加密
            arrayOfBytes = sm2Engine.processBlock(data, 0, data.length);
        } catch (Exception e) {
            log.warn("SM2 加密失败: dataLength={}", data == null ? 0 : data.length, e);
        }
        //将加密后的字节串转换为十六进制字符串
        return Hex.toHexString(arrayOfBytes);
    }

}
