package com.soar.crypto.provider;


import com.soar.crypto.core.EasySignerUtils;

import javax.crypto.KeyGenerator;
import java.security.*;
import java.security.spec.AlgorithmParameterSpec;

public interface ProviderService {
    Provider createProvider();

    default PrivateKey transferPrivateKey(PrivateKey privateKey, PublicKey publicKey) {
        return privateKey;
    }

    default String transferKeyAlgorithm(String algorithm) {
        return algorithm;
    }

    default AlgorithmParameterSpec createAlgorithmParameterSpec(String algorithm, byte[] uid) {
        if (!"SM2".equalsIgnoreCase(algorithm) && !"EC".equalsIgnoreCase(algorithm)) {
            return null;
        }
        throw new IllegalArgumentException("SM2 or EC AlgorithmParameterSpec must be implement.");
    }

    default Key genKey(Provider provider, String algorithm, int length) throws NoSuchAlgorithmException {
        KeyGenerator kg = KeyGenerator.getInstance(transferKeyAlgorithm(algorithm), provider);
        kg.init(length);
        return kg.generateKey();
    }

    default Key genKeyByIndex(Provider provider, String algorithm, int length, int index) throws NoSuchAlgorithmException {
        throw new IllegalArgumentException("NoByIndexSupport");
    }

    default KeyPair genKeyPair(Provider provider, String algorithm, int length) throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(transferKeyAlgorithm(algorithm), provider);
        return keyPairGenerator.genKeyPair();
    }

    default KeyPair genKeyPairByIndex(Provider provider, String algorithm, int length, int index) throws NoSuchAlgorithmException {
        throw new IllegalArgumentException("NoByIndexSupport");
    }

    default byte[] signSM3WithSM2(PrivateKey privateKey, PublicKey publicKey, byte[] msgBytes) {
        return EasySignerUtils.signSM3withSM2(privateKey, publicKey, msgBytes);
    }

    default boolean verifySM3withSM2(PublicKey clientPublicKey, byte[] msgBytes, byte[] signBytes) {
        return EasySignerUtils.verifySM3withSM2(clientPublicKey, msgBytes, signBytes);
    }
}
