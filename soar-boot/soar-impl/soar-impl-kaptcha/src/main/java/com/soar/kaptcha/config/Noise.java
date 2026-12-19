package com.soar.kaptcha.config;

import lombok.Data;

/**
 * 干扰
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
public class Noise {
    /**
     * 颜色
     */
    private String color = "white";
    /**
     * 干扰实现类
     */
    private String impl = "com.google.code.kaptcha.impl.NoNoise";
}
