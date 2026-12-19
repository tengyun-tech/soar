import {JSEncrypt} from "jsencrypt";

const publicKey = `MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDNyR4MJsMoC1UQTVA6911zzVUn
PM0B42/IOIQR28GIBqXR1XQA2782YDGuWmJ63/O5XAVpYQCn62PmorFjDdxu3emE
cnMaCzcrKtDVS9g+XYYKw5tvUI8iH0zBEXx9bYGnDM/dRVivtmMXH0/qP6BxFUhr
1F1qH5wowSQM9DO83QIDAQAB`;

const privateKey = ``;

export function encrypt(txt: string) {
    const encryptor = new JSEncrypt();
    encryptor.setPublicKey(publicKey);
    return encryptor.encrypt(txt);
}

export function decrypt(txt: string) {
    const encryptor = new JSEncrypt();
    encryptor.setPrivateKey(privateKey);
    return encryptor.decrypt(txt);
}
