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
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单权限表 sys_menu
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = false)
@Schema(description = "菜单权限表 sys_menu")
public class SysMenu extends BaseModel<Long> {
    private static final long serialVersionUID = 1L;

    /**
     * 菜单名称
     */
    @NotBlank(message = "菜单名称不能为空", groups = {AddGroup.class})
    @Size(max = 50, message = "菜单名称长度不能超过50个字符", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "菜单名称")
    private String menuName;

    /**
     * 父菜单名称
     */
    @Schema(description = "父菜单名称")
    private String parentName;

    /**
     * 父菜单ID
     */
    @Schema(description = "父菜单ID")
    private Long parentId;

    /**
     * 显示顺序
     */
    @Min(value = 0, message = "菜单排序不正确", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "显示顺序")
    private Integer orderNum;

    /**
     * 菜单URL
     */
    @Size(max = 200, message = "菜单地址长度不能超过200个字符", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "菜单URL")
    private String url;

    /**
     * 类型:M目录,C菜单,F按钮
     */
    @NotBlank(message = "菜单类型不能为空", groups = {AddGroup.class})
    @Pattern(regexp = "^M|C|F$", message = "菜单类型错误", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "类型:M目录,C菜单,F按钮")
    private String menuType;

    /**
     * 菜单状态:0隐藏,1显示
     */
    @Schema(description = "菜单状态:false-隐藏,true-显示")
    private Boolean visible;

    /**
     * 权限字符串
     */
    @Size(max = 100, message = "权限字符串长度不能超过100个字符", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "权限字符串")
    private String perms;

    /**
     * 菜单图标
     */
    @Schema(description = "菜单图标")
    private String icon;
    /**
     * 组件地址
     */
    @Size(max = 255, message = "组件地址长度不能超过255个字符", groups = {AddGroup.class, EditGroup.class})
    @Schema(description = "组件地址")
    private String component;
    /**
     * 菜单默认路由
     */
    @Schema(description = "菜单默认路由")
    private String redirect;

    /**
     * 目标方式
     */
    @Schema(description = "目标方式")
    private String target;

    /**
     * 子菜单
     */
    @Schema(description = "子菜单")
    private List<SysMenu> children = new ArrayList<>();

    public void addChild(SysMenu child) {
        if (this.children == null) {
            this.children = new ArrayList<>();
        }
        this.children.add(child);
    }
}
