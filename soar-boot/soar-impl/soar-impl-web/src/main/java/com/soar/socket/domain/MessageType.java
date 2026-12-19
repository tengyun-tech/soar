package com.soar.socket.domain;

public enum MessageType {
    TIP("tip", "提示"),
    ECHO("echo", "系统响应"),
    NEWS("news", "新闻"),
    MSG("msg", "消息"),
    EXPORT("export", "导出"),
    PROGRESS("progress", "进度"),
    EVENT("event", "事件");
    private String code;
    private String desc;

    MessageType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    @Override
    public String toString() {
        return code;
    }
}
