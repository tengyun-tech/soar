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
import com.soar.system.domain.SysDictItem;
import com.soar.system.service.ISysDictItemService;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;

import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 字典明细 Controller
 *
 * @author admin
 * @date 2026/03/28 09:52
 */
@RestController
@RequestMapping("/system/dictitem")
@Tag(name = "字典明细")
public class SysDictItemController extends SecurityController {

    private final ISysDictItemService sysDictItemService;

    public SysDictItemController(ISysDictItemService sysDictItemService) {
        this.sysDictItemService = sysDictItemService;
    }

    /**
     * 查询字典明细列表
     *
     * @param dictId   字典ID
     * @param itemCode 编码
     * @param itemName 名称
     * @param parentId 上级ID
     * @param status   状态
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @PreAuthorize("hasAuthority('system:dictitem:list')")
    @GetMapping("/list")
    @Operation(summary = "查询字典明细列表", parameters = {
            @Parameter(name = "dictId", description = "字典ID"),
            @Parameter(name = "itemCode", description = "编码"),
            @Parameter(name = "itemName", description = "名称"),
            @Parameter(name = "parentId", description = "上级ID"),
            @Parameter(name = "status", description = "状态")})
    public TypedResult<TypedListData<SysDictItem>> list(
            @RequestParam(value = "dictId", required = false) Long dictId,
            @RequestParam(value = "itemCode", required = false) String itemCode,
            @RequestParam(value = "itemName", required = false) String itemName,
            @RequestParam(value = "parentId", required = false) String parentId,
            @RequestParam(value = "status", required = false) Integer status) {
        startPage();
        if (itemName != null && Pattern.compile("^\\w+$").matcher(itemName).matches()) {
            itemCode = itemName;
            itemName = "";
        }
        if (dictId == null) {
            dictId = -1L;
        }
        List<SysDictItem> list = sysDictItemService.selectList(dictId, itemCode, itemName, parentId, status);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取字典明细详情
     *
     * @param id 字典明细ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:dictitem:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取字典明细详情", parameters = {
            @Parameter(name = "id", description = "字典明细ID")
    })
    public TypedResult<SysDictItem> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysDictItemService.selectById(id));
    }

    /**
     * 新增字典明细
     *
     * @param sysDictItem 字典明细
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "字典明细", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:dictitem:add')")
    @PostMapping("/add")
    @Operation(summary = "新增字典明细")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysDictItem sysDictItem) {
        sysDictItem.setCreatedBy(getUserId());
        sysDictItem.setCreatedAt(new Date());
        boolean success = sysDictItemService.insert(sysDictItem);
        return success
                ? TypedResult.success("新增字典明细成功", true)
                : TypedResult.error("新增字典明细失败", false);
    }

    /**
     * 保存编辑字典明细
     *
     * @param sysDictItem 字典明细
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "字典明细", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:dictitem:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑字典明细")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysDictItem sysDictItem) {
        sysDictItem.setUpdatedBy(getUserId());
        sysDictItem.setUpdatedAt(new Date());
        boolean success = sysDictItemService.update(sysDictItem);
        return success
                ? TypedResult.success("修改字典明细成功！", true)
                : TypedResult.error("修改字典明细失败", false);
    }

    /**
     * 删除字典明细
     *
     * @param ids 字典明细ID
     * @return 操作结果
     * @author admin
     * @date 2026/03/28 09:52
     */
    @Log(title = "字典明细", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:dictitem:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除字典明细", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysDictItemService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除字典明细成功", true)
                : TypedResult.error("删除字典明细失败", false);
    }
}
