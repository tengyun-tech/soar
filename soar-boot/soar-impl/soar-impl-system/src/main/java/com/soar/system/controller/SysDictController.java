package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.soar.system.domain.SysDict;
import com.soar.system.service.ISysDictService;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;

import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 字典分类 Controller
 *
 * @author admin
 * @date 2026/03/28 09:52
 */
@RestController
@RequestMapping("/system/dict")
@Tag(name = "字典分类")
public class SysDictController extends SecurityController {

    private final ISysDictService sysDictService;

    public SysDictController(ISysDictService sysDictService) {
        this.sysDictService = sysDictService;
    }

    /**
     * 查询字典分类列表
     *
     * @param dictCode 字典编码
     * @param dictName 字典名称
     * @param status   状态
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @PreAuthorize("hasAuthority('system:dict:list')")
    @GetMapping("/list")
    @Operation(summary = "查询字典分类列表", parameters = {
            @Parameter(name = "dictCode", description = "字典编码"),
            @Parameter(name = "dictName", description = "字典名称"),
            @Parameter(name = "status", description = "状态")})
    public TypedResult<TypedListData<SysDict>> list(
            @RequestParam(value = "dictCode", required = false) String dictCode,
            @RequestParam(value = "dictName", required = false) String dictName,
            @RequestParam(value = "status", required = false) Integer status) {
        startPage();
        if (dictName != null && Pattern.compile("^\\w+$").matcher(dictName).matches()) {
            dictCode = dictName;
            dictName = "";
        }
        List<SysDict> list = sysDictService.selectList(dictCode, dictName, status);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取字典分类详情
     *
     * @param id 字典分类ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:dict:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取字典分类详情", parameters = {
            @Parameter(name = "id", description = "字典分类ID")
    })
    public TypedResult<SysDict> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysDictService.selectById(id));
    }

    /**
     * 新增字典分类
     *
     * @param sysDict 字典分类
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "字典分类", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:dict:add')")
    @PostMapping("/add")
    @Operation(summary = "新增字典分类")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysDict sysDict) {
        sysDict.setCreatedBy(getUserId());
        sysDict.setCreatedAt(new Date());
        boolean success = sysDictService.insert(sysDict);
        return success
                ? TypedResult.success("新增字典分类成功", true)
                : TypedResult.error("新增字典分类失败", false);
    }

    /**
     * 保存编辑字典分类
     *
     * @param sysDict 字典分类
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "字典分类", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:dict:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑字典分类")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysDict sysDict) {
        sysDict.setUpdatedBy(getUserId());
        sysDict.setUpdatedAt(new Date());
        boolean success = sysDictService.update(sysDict);
        return success
                ? TypedResult.success("修改字典分类成功！", true)
                : TypedResult.error("修改字典分类失败", false);
    }

    /**
     * 删除字典分类
     *
     * @param ids 字典分类ID
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "字典分类", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:dict:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除字典分类", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysDictService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除字典分类成功", true)
                : TypedResult.error("删除字典分类失败", false);
    }

    /**
     * 获取字典的全部信息，包括明细
     *
     * @param dictCode 字典编码
     * @return java.util.List<com.soar.system.domain.SysDict>
     * @author Tengyun Tech
     * @date 2026/3/28 19:18
     */
    @Operation(summary = "获取字典的全部信息，包括明细", parameters = {
            @Parameter(name = "dictCode", description = "字典编码")
    })
    @GetMapping("/bycode")
    public TypedResult<SysDict> getDictByCode(@RequestParam("dictCode") String dictCode) {
        SysDict sysDict = sysDictService.selectByCode(dictCode);
        return TypedResult.success(sysDict);
    }
}
