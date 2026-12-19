package com.soar.crypto.provider;

import org.bouncycastle.jcajce.spec.SM2ParameterSpec;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.security.Provider;
import java.security.spec.AlgorithmParameterSpec;

public class BCProviderService implements ProviderService {
    public Provider createProvider() {
        return new BouncyCastleProvider();
    }

    public String transferKeyAlgorithm(String algorithm) {
        return "SM2".equalsIgnoreCase(algorithm) ? "EC" : algorithm;
    }

    public AlgorithmParameterSpec createAlgorithmParameterSpec(String algorithm, byte[] uid) {
        return (!"SM2".equalsIgnoreCase(algorithm) && !"EC".equalsIgnoreCase(algorithm)) ? null : new SM2ParameterSpec(uid);
    }
}
