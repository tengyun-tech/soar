package com.soar.system.domain;

import com.soar.common.model.BaseModel;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.util.ArrayList;
import java.util.List;

/**
 * 部门表 sys_dept
 *
 * @author apple
 * @date 2022/03/23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ToString
@Schema(description = "部门表 sys_dept")
public class SysDept extends BaseModel<Long> implements Comparable<SysDept> {
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 机构ID
     */
    @Schema(description = "机构ID")
    private Long orgId;
    @Schema(description = "机构名称")
    private String orgName;
    /**
     * 父部门ID
     */
    @Schema(description = "父部门ID")
    private Long parentId;

    /**
     * 祖级列表
     */
    @Schema(description = "祖级列表")
    private String ancestors;
    /**
     * 部门编码
     */
    @Size(max = 9, message = "部门编码长度不能超过9个字符", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "部门编码")
    private String deptCode;
    /**
     * 部门名称
     */
    @NotBlank(message = "部门名称不能为空", groups = {AddGroup.class, EditGroup.class})
    @Size(max = 200, message = "部门名称长度不能超过200个字符", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "部门名称")
    private String deptName;

    /**
     * 显示顺序
     */
    @Min(value = 0, message = "显示顺序不正确", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "显示顺序")
    private Integer orderNum;
    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @Schema(description = "删除标志（0代表存在 1代表删除）")
    private Integer delFlag;
    /**
     * 父部门名称
     */
    @Schema(description = "父部门名称")
    private String parentName;
    /**
     * 子部门
     */
    @Schema(description = "子部门")
    private List<SysDept> children;
    /**
     * 状态
     */
    @Schema(description = "状态")
    private Integer status;


    @Override
    public int compareTo(SysDept o) {
        if (this.getOrderNum() == null || o == null || o.getOrderNum() == null) {
            return 0;
        }
        return this.getOrderNum() - o.getOrderNum();
    }

    public void addChild(SysDept child) {
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(child);
    }
}
