package com.soar.kaptcha;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.awt.image.BufferedImage;

/**
 * 验证码对象实体
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
public class KaptchaCode {
    @JsonIgnore
    @JSONField(serialize = false)
    private BufferedImage codeBufferedImage;

    private String base64Image;
    private String key;
}
