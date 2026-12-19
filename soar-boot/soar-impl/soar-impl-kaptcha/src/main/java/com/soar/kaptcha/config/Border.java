package com.soar.kaptcha.config;

import lombok.Data;

/**
 * 边框
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
public class Border {

    /**
     * 是否开启
     */
    private Boolean enabled = true;
    /**
     * 颜色
     */
    private String color = "105,179,90";
    /**
     * 厚度
     */
    private Integer thickness = 1;

}
