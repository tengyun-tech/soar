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

/**
 * 岗位
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
@Schema(description = "岗位")
public class SysPost extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;

    /**
     * 岗位编码
     */
    @NotBlank(message = "岗位编码不能为空", groups = {AddGroup.class})
    @Size(max = 10, message = "岗位编码长度不能超过10个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "岗位编码")
    @Schema(description = "岗位编码")
    private String postCode;

    /**
     * 岗位名称
     */
    @NotBlank(message = "岗位编码不能为空", groups = {AddGroup.class})
    @Size(max = 10, message = "岗位编码长度不能超过10个字符", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "岗位名称")
    @Schema(description = "岗位名称")
    private String postName;

    /**
     * 岗位排序
     */
    @NotBlank(message = "岗位排序不能为空", groups = {AddGroup.class})
    @Min(value = 0, message = "岗位排序不正确", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "岗位排序")
    @Schema(description = "岗位排序")
    private String postSort;

    /**
     * 状态（0正常 1停用）
     */
    @NotBlank(message = "岗位状态不能为空", groups = {AddGroup.class})
    @Pattern(regexp = "^0|1$", message = "岗位状态错误", groups = {AddGroup.class, EditGroup.class})
    @Excel(name = "状态", replace = {"正常_0", "停用_1"})
    @Schema(description = "状态（0正常 1停用）")
    private String status;
}
