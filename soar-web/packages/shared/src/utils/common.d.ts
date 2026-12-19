import type { ElForm } from 'element-plus';
import type { Result } from 'model';
export declare function setBaseURL(url: string): void;
export declare function resetForm(formRef: any): void;
export declare function isMobile(): RegExpMatchArray | null;
export declare function download(fileName: string): void;
export declare const mimeMap: {
    xlsx: string;
    zip: string;
};
/**
 * 解析blob响应内容并下载
 * @param {*} res blob响应内容
 * @param {String} mimeType MIME类型
 */
export declare function resolveBlob(res: any, mimeType: string): void;
/**
 * 过滤对象参数为空或者null的属性
 * 这个方法不会影响原来的对象，而是返回一个新对象
 * @param obj
 */
export declare function filterParams(obj: any): any;
export declare function validateClear(form?: typeof ElForm | null): void;
/**
 * 回显后端表单校验错误结果
 * @param result 后端错误信息
 * @param form 表单对象
 * @param rule 校验函数
 */
export declare function validateForm(result: Result, form: typeof ElForm, rule: any): void;
export declare function changeMem(limit: any): string;
/**
 * 格式化秒
 * @param value 总秒数
 * @return string result 格式化后的字符串
 */
export declare function formatSeconds(value: string): string;
/** 转换菜单数据结构 */
export declare function buildMenuTree(nodes: any, needRoot?: boolean): any[];
export declare function treeSelectFilter(txt: string, node: any): boolean;
/**
 * 验证手机号码是否合格
 * @param mobile 手机号码
 * @returns
 */
export declare function isPhoneNumber(mobile: string): boolean;
export declare const isPhoneNumbers: RegExp;
//# sourceMappingURL=common.d.ts.map