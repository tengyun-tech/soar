import smcrypto, {CipherMode} from 'sm-crypto'

/**
 * SM2非对称加密
 * @param plainText
 * @param pubkeyHex
 * @param cipherMode 0：C1C2C3, 1：C1C3C2
 */
export function encrypt(plainText: string, pubkeyHex: string, cipherMode: CipherMode = 1) {
    // 加密结果
    console.log(`encrypt ${pubkeyHex}:${cipherMode}`);
    return "04" + smcrypto.sm2.doEncrypt(plainText, pubkeyHex, cipherMode);
}

/**
 * SM2非对称解密
 * @param encText
 * @param prikeyHex
 * @param cipherMode 0：C1C2C3, 1：C1C3C2
 */
export function decrypt(encText: string, prikeyHex: string, cipherMode: CipherMode = 1) {
    // 解密结果，输出数组
    return smcrypto.sm2.doDecrypt(encText, prikeyHex, cipherMode, {output: 'string'})
}
