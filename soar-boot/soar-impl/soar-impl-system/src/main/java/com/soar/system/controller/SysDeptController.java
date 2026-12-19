package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.core.exception.business.BusinessException;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.model.TreeData;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysDept;
import com.soar.system.domain.SysUser;
import com.soar.system.service.ISysDeptService;
import com.soar.util.RegexpUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 部门信息
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/dept")
@Tag(name = "部门管理")
@RequiredArgsConstructor
public class SysDeptController extends SecurityController {
    private final ISysDeptService deptService;

    /**
     * 部门列表
     *
     * @param parentId
     * @param deptCode
     * @param deptName
     * @return
     */
    @PreAuthorize("hasAuthority('system:dept:list')")
    @GetMapping("/list")
    @Operation(summary = "部门列表", parameters = {
            @Parameter(name = "orgId", description = "机构ID"),
            @Parameter(name = "parentId", description = "上级ID"),
            @Parameter(name = "deptCode", description = "部门编码"),
            @Parameter(name = "deptName", description = "部门名称"),
    })
    public TypedResult<TypedListData<SysDept>> list(Long orgId, Long parentId, String deptCode, String deptName, Integer status) {
        startPage();
        if (RegexpUtil.isCode(deptName)) {
            deptCode = deptName;
            deptName = "";
        }
        List<SysDept> list = deptService.selectList(orgId, parentId, deptCode, deptName, 0, status);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 树形部门列表信息
     *
     * @param parentId 上级ID
     * @param deptCode 部门编码
     * @param deptName 部门名称
     * @return
     */
    @PreAuthorize("hasAuthority('system:dept:list')")
    @GetMapping("/deptTreeTableData")
    @Operation(summary = "树形部门列表信息", parameters = {
            @Parameter(name = "orgId", description = "机构ID"),
            @Parameter(name = "parentId", description = "上级ID"),
            @Parameter(name = "deptCode", description = "部门编码"),
            @Parameter(name = "deptName", description = "部门名称")
    })
    public TypedResult<List<SysDept>> deptTreeTableData(Long orgId, Long parentId, String deptCode, String deptName) {
        return TypedResult.success(deptService.deptTreeTableData(orgId, parentId, deptCode, deptName, 0, null));
    }

    /**
     * 查询用户树形部门列表信息
     *
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/3/5 16:29
     */
    @PreAuthorize("hasAuthority('system:dept:list')")
    @GetMapping("/deptTreeTableDataByUser")
    @Operation(summary = "查询用户树形部门列表信息")
    public TypedResult<List<SysDept>> deptTreeTableDataByUser() {
        SysUser user = getUser();
        List<SysDept> deptList = deptService.children(user.getDeptId(), 0);
        return TypedResult.success(deptService.buildTreeTableData(deptList));
    }

    /**
     * 新增保存部门
     *
     * @param dept 部门信息
     * @return 新增结果
     */
    @Log(title = "部门管理", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:dept:add')")
    @PostMapping("/add")
    @Operation(summary = "新增保存部门")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysDept dept) {
        if (!deptService.checkDeptNameUnique(dept.getId(), dept.getParentId(), dept.getDeptName())) {
            throw new BusinessException("新增部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        }
        return TypedResult.success(deptService.insert(dept));
    }

    /**
     * 编辑部门信息
     *
     * @param dept 部门信息
     * @return 修改结果
     */
    @Log(title = "部门管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:dept:edit')")
    @PutMapping("/edit")
    @Operation(summary = "编辑部门信息")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysDept dept) {
        if (!deptService.checkDeptNameUnique(dept.getId(), dept.getParentId(), dept.getDeptName())) {
            throw new BusinessException("修改部门'" + dept.getDeptName() + "'失败，部门名称已存在");
        } else if (dept.getParentId() != null && dept.getParentId().equals(dept.getId())) {
            throw new BusinessException("修改部门'" + dept.getDeptName() + "'失败，上级部门不能是自己");
        }
        return TypedResult.success(deptService.update(dept));
    }

    /**
     * 删除部门
     *
     * @param ids id集合，逗号分割
     * @return 操作结果
     */
    @Log(title = "部门管理", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:menu:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除部门", parameters = {
            @Parameter(name = "ids", description = "id列表,逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(Long[] ids) {
        return TypedResult.success(deptService.deleteByIds(ids, true));
    }


    /**
     * 校验部门名称是否可用
     *
     * @param id       ID，可空
     * @param parentId 上级ID，可空
     * @param deptName 部门名称
     * @return
     */
    @PostMapping("/checkDeptNameUnique")
    @Operation(summary = "校验部门名称是否可用", parameters = {
            @Parameter(name = "id", description = "ID", required = false),
            @Parameter(name = "parentId", description = "上级ID", required = false),
            @Parameter(name = "deptName", description = "部门名称", required = true)
    })
    public TypedResult<Boolean> checkDeptNameUnique(Long id, Long parentId, String deptName) {
        return TypedResult.success(deptService.checkDeptNameUnique(id, parentId, deptName));
    }

    /**
     * 校验部门ID是否可用
     *
     * @param id       ID，可空
     * @param deptCode 部门ID
     * @return
     */
    @PostMapping("/checkDeptCodeUnique")
    @Operation(summary = "校验部门ID是否可用", parameters = {
            @Parameter(name = "id", description = "ID", required = false),
            @Parameter(name = "deptCode", description = "部门编码", required = true)
    })
    public TypedResult<Boolean> checkDeptCodeUnique(Long id, String deptCode) {
        return TypedResult.success(deptService.checkDeptCodeUnique(id, deptCode));
    }

    /**
     * 加载部门列表树
     *
     * @return 部门列表树
     */
    @GetMapping("/deptTreeSelectData")
    @Operation(summary = "加载部门列表树")
    public TypedResult<List<TreeData>> treeData() {
        return TypedResult.success(deptService.deptTreeSelectData());
    }

    /**
     * 加载部门列表树
     *
     * @param label 显示标签的key
     * @param value 获取值的key
     * @return 部门树列表
     * @author Tengyun Tech
     * @date 2024/3/5 11:37
     */
    @GetMapping("/deptTreeSelectDataByUser")
    @Operation(summary = "根据用户加载部门列表树", parameters = {
            @Parameter(name = "label", description = "显示标签的key"),
            @Parameter(name = "value", description = "获取值的key")
    })
    public TypedResult<List<TreeData>> treeDataByUser(String label, String value) {
        SysUser user = getUser();
        List<SysDept> depts = deptService.children(user.getDeptId(), 0);
        if (depts != null && user.getDept() != null) {
            depts.add(user.getDept());
        }
        List<TreeData> tree = deptService.getTreeData(depts, label, value);
        return TypedResult.success(tree);
    }

    /**
     * 根据id查询部门
     *
     * @param id 主键
     * @return 部门信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据id查询部门", parameters = {
            @Parameter(name = "id", description = "ID", required = true)
    })
    public TypedResult<SysDept> getById(
            @PathVariable("id")
            @NotNull(message = "ID不能为空")
            @Min(value = 1, message = "ID必须大于0")
            Long id) {
        return TypedResult.success(deptService.selectById(id));
    }

    /**
     * 根据id查询部门的下级部门
     *
     * @param id
     * @param level
     * @return 响应结果
     * @author apple
     * @date 2023/9/12 14:05
     */
    @Operation(summary = "根据id查询部门的下级部门", parameters = {
            @Parameter(name = "id", description = "ID", required = true),
            @Parameter(name = "level", description = "层级数,0-所有,>0-层级数", required = true)
    })
    @GetMapping("/children")
    public TypedResult<List<SysDept>> children(
            @NotNull(message = "ID不能为空")
            Long id,
            Integer level) {
        SysDept d = deptService.selectById(id);
        List<SysDept> children = null;
        if (d != null) {
            children = deptService.children(d.getId(), level);
        }
        return TypedResult.success(children);
    }

    /**
     * 根据code查询
     *
     * @param code
     * @return 响应结果
     * @author yangzn
     * @date 2023/10/8 23:00
     */
    @Operation(summary = "根据部门编码模糊查询包括子级", parameters = {
            @Parameter(name = "code", description = "部门编码", required = true)
    })
    @GetMapping("bycode")
    public TypedResult<List<SysDept>> bycode(
            @NotNull(message = "部门编码不能为空")
            String code) {
        return TypedResult.success(deptService.selectByCode(code));
    }

}
