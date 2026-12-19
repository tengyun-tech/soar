import { ElMessage, ElMessageBox, ElNotification } from "element-plus";

const toast = {
    error(msg: string) {
        return ElMessage.error({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    warning(msg: string) {
        return ElMessage.warning({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    success(msg: string) {
        return ElMessage.success({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    info(msg: string) {
        return ElMessage.info({
            message: msg,
            grouping: true,
            showClose: true,
        });
    },
    confirm(msg: string, title?: string, options?: any) {
        return ElMessageBox.confirm(msg, title, {
            type: "warning",
            ...options,
        });
    },
    alert(msg: string, title?: string, options?: any) {
        return ElMessageBox.alert(msg, title || "", options);
    },
    notice(msg: string, title?: string, duration = 0) {
        ElNotification({
            title,
            message: msg,
            duration,
            dangerouslyUseHTMLString: true,
        });
    },
};

export default toast;
