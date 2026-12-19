package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;

/**
 * 参数配置表 sys_param
 *
 * @author apple
 * @date 2022/03/23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "参数配置表 sys_param")
public class SysParam extends BaseModel<Long> {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 参数名称
     */
    @NotBlank(message = "参数名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 100, message = "参数名称长度不能超过100个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "参数名称", width = 20)
    @Schema(description = "参数名称")
    private String name;
    /**
     * 参数键名
     */
    @NotBlank(message = "参数键名不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 100, message = "参数键名长度不能超过100个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "参数键名", width = 20)
    @Schema(description = "参数键名")
    private String code;
    /**
     * 参数键值
     */
    @NotBlank(message = "参数键值不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 500, message = "参数键值长度不能超过500个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "参数键值", width = 30)
    @Schema(description = "参数键值")
    private String value;
    /**
     * 系统内置（1是 0否）
     */

    @NotNull(message = "是否系统内置不能为空", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "系统内置", replace = {"否_false", "是_true"})
    @Schema(description = "系统内置（1是 0否）")
    private Boolean isBuiltin;

    /**
     * 备注
     */
    @Excel(name = "备注", width = 100)
    @Schema(description = "备注")
    private String remark;
}
