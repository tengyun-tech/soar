package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 角色和菜单关联 sys_role_menu
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
@Schema(description = "角色和菜单关联 sys_role_menu")
public class SysRoleMenu extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;
    /**
     * 角色ID
     */
    @Schema(description = "角色UID")
    private Long roleId;

    /**
     * 菜单ID
     */
    @Schema(description = "菜单ID")
    private Long menuId;
}
