declare const _default: {
    error: (msg: string) => import("element-plus").MessageHandler;
    warning: (msg: string) => import("element-plus").MessageHandler;
    success: (msg: string) => import("element-plus").MessageHandler;
    info: (msg: string) => import("element-plus").MessageHandler;
    confirm: (msg: string, title?: string, options?: any) => Promise<import("element-plus").MessageBoxData>;
    alert: (msg: string, title?: string, options?: any) => Promise<import("element-plus").MessageBoxData>;
    notice: (msg: string, title?: string, duration?: number) => void;
};
export default _default;
//# sourceMappingURL=toast.d.ts.map