declare module "jsencrypt" {
    export class JSEncrypt {
        setPublicKey(key: string): void;
        setPrivateKey(key: string): void;
        encrypt(input: string): string | false;
        decrypt(input: string): string | false;
    }
}
