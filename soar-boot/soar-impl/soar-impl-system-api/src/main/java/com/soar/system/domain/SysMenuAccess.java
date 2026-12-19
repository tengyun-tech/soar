package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜单访问表 sys_menu_access
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:55
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "菜单访问")
public class SysMenuAccess extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;

    /**
     * 用户
     */
    @Excel(name = "用户")
    @Schema(description = "用户")
    private Long userId;
    /**
     * 用户名
     */
    @Excel(name = "用户名")
    @Schema(description = "用户名")
    private String userName;
    /**
     * 菜单UID
     */
    @Excel(name = "菜单UID")
    @Schema(description = "菜单UID")
    private Long menuId;
    /**
     * 菜单名称
     */
    @Excel(name = "菜单名称")
    @Schema(description = "菜单名称")
    private String menuName;
    /**
     * 访问次数
     */
    @Excel(name = "访问次数")
    @Schema(description = "访问次数")
    private Long quantity;

}
