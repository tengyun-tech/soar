/// <reference types="vite/client" />

interface ImportMetaEnv {
    readonly VITE_APP_USE_STATIC_MENUS?: string;
    readonly VITE_APP_APPID?: string;
    readonly VITE_APP_APPKEY?: string;
    readonly VITE_APP_SM4KEY?: string;
    readonly VITE_APP_PUBKEY?: string;
}

interface ImportMeta {
    readonly env: ImportMetaEnv;
}

declare module "system/*"{}

declare module 'model' {
    export interface MyDialog {
        dialogFormVisible: boolean;
        title: string;
    }

    export interface Result {
        code: number;
        result: boolean;
        msg: string;
        data: any;
    }

    export interface Params {
        key: string;
    }

    export interface TableDataInfo {
        total: number;
        code: number;
        rows: any[];
    }

    export interface BindingResultObject {
        field: string,
        message: string
    }
}
