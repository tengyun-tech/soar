package com.soar.kaptcha.config;

import lombok.Data;

/**
 * 背景颜色
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
public class BackgroundColor {

    /**
     * 开始渐变色
     */
    private String from = "lightGray";
    /**
     * 结束渐变色
     */
    private String to = "white";

}