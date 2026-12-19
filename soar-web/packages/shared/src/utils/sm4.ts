import smcrypto from 'sm-crypto'
import {bytesToBase64} from "./str";

export function encryptDataEcb(plain: string, key: any, outType: "hex" | "base64" = "base64") {
    let bytes = smcrypto.sm4.encrypt(plain, key, {output: "array"});
    return bytesToBase64(bytes);
}
