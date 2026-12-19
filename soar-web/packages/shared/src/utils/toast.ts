import { ElMessage, ElMessageBox, ElNotification } from "element-plus";

export default {
    error: function (msg: string) {
        return ElMessage.error({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    warning: function (msg: string) {
        return ElMessage.warning({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    success: function (msg: string) {
        return ElMessage.success({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    info: function (msg: string) {
        return ElMessage.info({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    confirm: function (msg: string, title?: string, options?: any) {
        options = options || {};
        return ElMessageBox.confirm(msg, title, {
            type: "warning",
            ...options,
        });
    },
    alert: function (msg: string, title?: string, options?: any) {
        return ElMessageBox.alert(msg, title || "", options);
    },
    notice: (msg: string, title?: string, duration = 0) => {
        ElNotification({
            title: title,
            message: msg,
            duration: duration,
            dangerouslyUseHTMLString: true,
        });
    },
};
