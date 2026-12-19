package com.soar.kaptcha.config;

import lombok.Data;

/**
 * 字体
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
public class Font {
    /**
     * 名称  每个字体 "," 隔开
     */
    private String names = "Arial,Courier";
    /**
     * 颜色
     */
    private String color = "blue";
    /**
     * 大小
     */
    private Integer size = 35;

}
