package com.soar.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;

/**
 * 路由附带内容
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@Schema(description = "路由附带内容")
public class MetaVo implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 路由标题
     */
    @Schema(description = "路由标题")
    private String title;
    /**
     * 路由图标
     */
    @Schema(description = "路由图标")
    private String icon;
}
