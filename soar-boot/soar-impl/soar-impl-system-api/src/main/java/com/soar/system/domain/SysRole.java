package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.io.Serial;

/**
 * 角色表 sys_role
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
@Schema(description = "角色表 sys_role")
public class SysRole extends BaseModel<Long> {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 角色名称
     */
    @NotBlank(message = "角色名称不能为空", groups = {AddGroup.class})
    @Size(max = 10, message = "角色名称长度不能超过10个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "角色名称")
    @Schema(description = "角色名称")
    private String roleName;

    /**
     * 角色权限
     */
    @NotBlank(message = "权限字符不能为空", groups = {AddGroup.class})
    @Size(max = 10, message = "权限字符长度不能超过10个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "权限字符")
    @Schema(description = "角色权限")
    private String roleKey;

    /**
     * 角色排序
     */
    @Min(value = 0, message = "角色排序不正确", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "角色排序")
    @Schema(description = "角色排序")
    private Integer roleSort;

    /**
     * 角色状态（0正常 1停用）
     */
    @Excel(name = "角色状态", replace = {"正常_0", "停用_1"})
    @Schema(description = "角色状态（0正常 1停用）")
    private Integer status;

    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @Schema(description = "删除标志（0代表存在 1代表删除）")
    private Integer delFlag;

    /**
     * 菜单组
     */
    @Schema(description = "菜单组")
    private Long[] menuIds;
}
