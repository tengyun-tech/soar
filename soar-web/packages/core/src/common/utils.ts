import type { ElForm } from "element-plus";
import type { BindingResultObject, Result } from "model";

import { buildApiUrl } from "../api/common";
import toast from "./toast";

export function resetForm(formRef: any): void {
    if (formRef && formRef.value) {
        formRef.value.resetFields();
    }
}

export function download(fileName: string) {
    if (!fileName) {
        toast.warning("下载文件不存在");
        return;
    }
    if (fileName === "working") {
        toast.info("正在异步处理数据，请稍等...");
        return;
    }

    const downloadPath = `/file/download?fileName=${encodeURI(fileName)}&_=${new Date().getTime()}`;
    window.location.href = buildApiUrl(downloadPath);
}

export function filterParams(obj: any) {
    const nextParams: any = {};
    for (const key in obj) {
        if (
            Object.hasOwnProperty.call(obj, key) &&
            (obj[key] === 0 || obj[key] === false || obj[key]) &&
            obj[key].toString().replace(/(^\s*)|(\s*$)/g, "") !== ""
        ) {
            nextParams[key] = obj[key];
        }
    }
    return nextParams;
}

export const mimeMap = {
    xlsx: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    zip: "application/zip",
};

export function resolveBlob(res: any, mimeType: string) {
    const aLink = document.createElement("a");
    const blob = new Blob([res.data], { type: mimeType });
    const patt = new RegExp("filename=([^;]+\\.[^.;]+);*");
    const contentDisposition = decodeURI(res.headers["content-disposition"]);
    const result = patt.exec(contentDisposition);
    if (result) {
        let fileName = result[1];
        fileName = fileName.replace(/"/g, "");
        aLink.href = URL.createObjectURL(blob);
        aLink.setAttribute("download", fileName);
        document.body.appendChild(aLink);
        aLink.click();
        document.body.removeChild(aLink);
    }
}

export function validateClear(form?: typeof ElForm | null) {
    form && form.clearValidate();
}

export function validateForm(result: Result, form: typeof ElForm, rule: any) {
    if (result && result.code === 400) {
        const errMessage: BindingResultObject[] = result.data;
        if (errMessage && errMessage.length > 0) {
            const rules = JSON.parse(JSON.stringify(rule));
            const props: string[] = [];
            errMessage.forEach((item) => {
                props.push(item.field);
                if (rule[item.field]) {
                    rule[item.field].push({
                        validator: (_rule: any, _value: any, callback: (arg0: Error) => void) => {
                            callback(new Error(item.message ? item.message : "未知错误"));
                        },
                        trigger: "blur",
                    });
                }
            });
            form.validateField(props, function (_errorMessage: string) {
            });

            errMessage.forEach((item) => {
                rule[item.field] = rules[item.field];
            });
        }
    }
}

export function changeMem(limit: any) {
    let size = "";
    if (limit < 0.1 * 1024) {
        size = `${limit.toFixed(2)}B`;
    } else if (limit < 0.1 * 1024 * 1024) {
        size = `${(limit / 1024).toFixed(2)}KB`;
    } else if (limit < 0.1 * 1024 * 1024 * 1024) {
        size = `${(limit / (1024 * 1024)).toFixed(2)}MB`;
    } else {
        size = `${(limit / (1024 * 1024 * 1024)).toFixed(2)}GB`;
    }

    const sizeStr = `${size}`;
    const index = sizeStr.indexOf(".");
    const decimals = sizeStr.substring(index + 1, index + 3);
    if (decimals === "00") {
        return sizeStr.substring(0, index) + sizeStr.substring(index + 3, 5);
    }
    return size;
}

export function formatSeconds(value: string) {
    let theTime = parseInt(value);
    let theTime1 = 0;
    let theTime2 = 0;
    let theTime3 = 0;
    if (theTime > 60) {
        theTime1 = parseInt(String(theTime / 60));
        theTime = parseInt(String(theTime % 60));
        if (theTime1 > 60) {
            theTime2 = parseInt(String(theTime1 / 60));
            theTime1 = parseInt(String(theTime1 % 60));
            if (theTime2 > 24) {
                theTime3 = parseInt(String(theTime2 / 24));
                theTime2 = parseInt(String(theTime2 % 24));
            }
        }
    }
    let result = "";
    if (theTime > 0) {
        result = `${parseInt(String(theTime))}秒`;
    }
    if (theTime1 > 0) {
        result = `${parseInt(String(theTime1))}分${result}`;
    }
    if (theTime2 > 0) {
        result = `${parseInt(String(theTime2))}小时${result}`;
    }
    if (theTime3 > 0) {
        result = `${parseInt(String(theTime3))}天${result}`;
    }
    return result;
}

export function buildMenuTree(nodes: any, needRoot = true) {
    const buildMenuNode = function (menuNodes: any[]) {
        if (!!menuNodes && menuNodes.length > 0) {
            for (let i = 0; i < menuNodes.length; i++) {
                const node = menuNodes[i];
                node.value = node.id;
                if (node.children && node.children.length > 0) {
                    buildMenuNode(node.children);
                }
            }
        }
        return menuNodes;
    };

    const menuNodes = buildMenuNode(nodes);
    if (needRoot) {
        return [{ value: "", label: "根目录", children: menuNodes }];
    }
    return menuNodes;
}

export function treeSelectFilter(txt: string, node: any) {
    return node.label.indexOf(txt) > -1;
}
