export {};
declare global {
    interface Window {
        skin: string;
        __APP_ENV__: string;
        echartsAutoToolTip: {
            loopShowTooltip: (chart, chartOption, options) => void;
        };
        SM2Utils: { encrypt: (data, pubkeyHex, cipherMode) => string };
        download: (fileName) => void;
        FEDERATION_REMOTES: { [key: string]: { name: string, entry: string, type: string } };
    }
}
