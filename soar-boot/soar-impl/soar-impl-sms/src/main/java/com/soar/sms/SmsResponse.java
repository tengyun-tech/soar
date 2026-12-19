package com.soar.sms;

import lombok.Data;
import lombok.experimental.Accessors;

@Data(staticConstructor = "build")
@Accessors(chain = true, makeFinal = true)
public class SmsResponse {
    /**
     * 0 代表发送成功
     */
    private String code;
    private String msg;
    /**
     * 发送成功短信的计费条数
     */
    private Integer count;
    /**
     * 扣费金额
     */
    private Double fee;
    /**
     * 计费单位
     */
    private String unit;
    /**
     * 发送手机号
     */
    private String mobile;
    /**
     * 短信回执
     */
    private String bizId;
    /**
     * 请求ID
     */
    private String requestId;

    public boolean isSuccess() {
        return "0".equals(code);
    }
}
