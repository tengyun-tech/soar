package com.soar.crypto.provider;

import javax.crypto.*;
import java.security.*;
import java.security.spec.AlgorithmParameterSpec;

public class ProviderUtils {
    private static Provider provider;

    private static ProviderService providerService;

    public static Provider getProvider() {
        if (provider == null) {
            createDefaultProvider();
        }
        return provider;
    }

    public static ProviderService getProviderService() {
        if (providerService == null) {
            createDefaultProviderService();
        }
        return providerService;
    }

    public static String getProviderName() {
        return getProvider().getName();
    }

    public static synchronized void setProviderService(ProviderService providerService1) {
        if (providerService1 != null) {
            providerService = providerService1;
        }
        if (provider != null) {
            Security.removeProvider(provider.getName());
        }
        createProvider();
        if (Security.getProvider(provider.getName()) != null) {
            Security.removeProvider(provider.getName());
        }
        Security.addProvider(provider);
    }

    private static synchronized Provider createDefaultProvider() {
        if (provider == null) {
            if (providerService == null) {
                providerService = new BCProviderService();
            }
            createProvider();
            if (Security.getProvider(provider.getName()) != null) {
                Security.removeProvider(provider.getName());
            }
            Security.addProvider(provider);
        }
        return provider;
    }

    public static synchronized void createProvider() {
        provider = providerService.createProvider();
    }

    private static synchronized ProviderService createDefaultProviderService() {
        if (providerService == null) {
            providerService = new BCProviderService();
        }
        return providerService;
    }

    public static Cipher getCipher(String algorithm) {
        try {
            return Cipher.getInstance(algorithm, getProviderName());
        } catch (NoSuchPaddingException|NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static KeyGenerator getKeyGenerator(String algorithm) {
        try {
            return KeyGenerator.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static KeyAgreement getKeyAgreement(String algorithm) {
        try {
            return KeyAgreement.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static SecretKeyFactory getSecretKeyFactory(String algorithm) {
        try {
            return SecretKeyFactory.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static MessageDigest getMessageDigest(String algorithm) {
        try {
            return MessageDigest.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static Signature getSignature(String algorithm) {
        try {
            return Signature.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static KeyPairGenerator getKeyPairGenerator(String algorithm) {
        try {
            return KeyPairGenerator.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static PrivateKey transferPrivateKey(PrivateKey privateKey, PublicKey publicKey) {
        return getProviderService().transferPrivateKey(privateKey, publicKey);
    }

    public static KeyPair genKeyPair(String algorithm) throws NoSuchAlgorithmException {
        return getProviderService().genKeyPair(getProvider(), algorithm, -1);
    }

    public static KeyPair genKeyPairByIndex(String algorithm, int index) throws NoSuchAlgorithmException {
        return getProviderService().genKeyPairByIndex(getProvider(), algorithm, -1, index);
    }

    public static KeyFactory getKeyFactory(String algorithm) {
        try {
            return KeyFactory.getInstance(getProviderService().transferKeyAlgorithm(algorithm), getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public static AlgorithmParameters getAlgorithmParameters(String algorithm) {
        try {
            return AlgorithmParameters.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var2) {
            throw new IllegalArgumentException(var2);
        }
    }

    public AlgorithmParameterGenerator getAlgorithmParameterGenerator(String algorithm) {
        try {
            return AlgorithmParameterGenerator.getInstance(algorithm, getProviderName());
        } catch (NoSuchProviderException|NoSuchAlgorithmException var3) {
            throw new IllegalArgumentException(var3);
        }
    }

    public static AlgorithmParameterSpec createAlgorithmParameterSpec(String algorithm, byte[] uid) {
        return getProviderService().createAlgorithmParameterSpec(algorithm, uid);
    }

    public static AlgorithmParameterSpec getDefaultId(String algorithm) {
        return (!"SM2".equalsIgnoreCase(algorithm) && !"EC".equalsIgnoreCase(algorithm)) ? null : createAlgorithmParameterSpec(algorithm, "1234567812345678".getBytes());
    }
}
