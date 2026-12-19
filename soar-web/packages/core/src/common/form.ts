import type { ElForm } from "element-plus";
import type { BindingResultObject, Result } from "model";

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
