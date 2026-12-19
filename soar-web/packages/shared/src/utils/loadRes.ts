export function loadDynamicCss(url: string) {
    // 防止重复加载
    if (document.querySelector(`link[href="${url}"]`)) {
        console.log("CSS 已存在，跳过加载");
        return;
    }

    const link = document.createElement("link");
    link.rel = "stylesheet";
    link.type = "text/css";
    link.href = url;

    // 可选：监听加载完成（生产环境建议加）
    link.onload = () => {
        //console.debug("动态 CSS 加载成功:", url);
    };
    link.onerror = () => {
        console.error("动态 CSS 加载失败:", url);
    };

    document.head.appendChild(link);
}
