package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户设置表 sys_user_setting
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:57
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "用户设置")
public class SysUserSetting extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;

    /**
     * 用户
     */
    @Excel(name = "用户ID")
    @Schema(description = "用户ID")
    private Long userId;
    /**
     * 用户名
     */
    @Excel(name = "用户名")
    @Schema(description = "用户名")
    private String userName;
    /**
     * 收藏的菜单
     */
    @Excel(name = "收藏的菜单")
    @Schema(description = "收藏的菜单")
    private String favMenu;
    /**
     * 收藏的菜单
     */
    @Excel(name = "收藏的菜单名称")
    @Schema(description = "收藏的菜单名称")
    private String favMenuName;
    /**
     * 系统皮肤
     */
    @Excel(name = "系统皮肤")
    @Schema(description = "系统皮肤")
    private String skin;
    /**
     * 用户自定义样式
     */
    @Excel(name = "用户自定义样式")
    @Schema(description = "用户自定义样式")
    private String theme;

}
