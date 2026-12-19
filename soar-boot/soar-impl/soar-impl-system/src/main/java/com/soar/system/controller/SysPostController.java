package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.core.exception.business.BusinessException;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysPost;
import com.soar.system.service.ISysPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 岗位信息操作处理
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/post")
@Tag(name = "岗位管理")
public class SysPostController extends SecurityController {
    private final ISysPostService postService;

    public SysPostController(ISysPostService postService) {
        this.postService = postService;
    }

    /**
     * 获取岗位列表
     *
     * @param post 岗位查询条件
     * @return 岗位列表
     */
    @PreAuthorize("hasAuthority('system:post:list')")
    @GetMapping("/list")
    @Operation(summary = "获取岗位列表")
    public TypedResult<TypedListData<SysPost>> list(SysPost post) {
        startPage();
        List<SysPost> list = postService.selectList(post);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 删除岗位信息
     *
     * @param ids 岗位id数组
     * @return 删除结果
     */
    @PreAuthorize("hasAuthority('system:post:remove')")
    @Log(title = "岗位管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/remove")
    @Operation(summary = "删除岗位信息", parameters = {
            @Parameter(name = "ids", description = "id列表，逗号分隔")
    })
    public TypedResult<Boolean> remove(String ids) {
        return TypedResult.success(postService.deleteByIds(ids));
    }

    /**
     * 新增保存岗位
     *
     * @param post 岗位信息
     * @return 新增结果
     */
    @PreAuthorize("hasAuthority('system:post:add')")
    @Log(title = "岗位管理", businessType = BusinessType.INSERT)
    @PostMapping("/add")
    @Operation(summary = "新增保存岗位")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysPost post) {
        if (!postService.checkPostNameUnique(post.getId(), post.getPostName())) {
            throw new BusinessException("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post.getId(), post.getPostCode())) {
            throw new BusinessException("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        post.setCreatedBy(this.getUserId());
        return TypedResult.success(postService.insert(post));
    }


    /**
     * 修改保存岗位
     *
     * @param post 岗位信息
     * @return 修改结果
     */
    @PreAuthorize("hasAuthority('system:post:edit')")
    @Log(title = "岗位管理", businessType = BusinessType.UPDATE)
    @PutMapping("/edit")
    @Operation(summary = "修改保存岗位")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysPost post) {
        if (!postService.checkPostNameUnique(post.getId(), post.getPostName())) {
            throw new BusinessException("新增岗位'" + post.getPostName() + "'失败，岗位名称已存在");
        } else if (!postService.checkPostCodeUnique(post.getId(), post.getPostCode())) {
            throw new BusinessException("新增岗位'" + post.getPostName() + "'失败，岗位编码已存在");
        }
        post.setUpdatedBy(this.getUserId());
        return TypedResult.success(postService.update(post));
    }

    /**
     * 校验岗位名称
     *
     * @param id 岗位ID
     * @param postName 岗位名称
     */
    @PostMapping("/checkPostNameUnique")
    @Operation(summary = "校验岗位名称", parameters = {
            @Parameter(name = "id", description = "岗位ID", required = false),
            @Parameter(name = "postName", description = "岗位名称", required = true)
    })
    public TypedResult<Boolean> checkPostNameUnique(Long id, String postName) {
        return TypedResult.success(postService.checkPostNameUnique(id, postName));
    }

    /**
     * 校验岗位编码
     *
     * @param id 岗位ID
     * @param postCode 岗位编码
     */
    @PostMapping("/checkPostCodeUnique")
    @Operation(summary = "校验岗位编码", parameters = {
            @Parameter(name = "id", description = "岗位ID", required = false),
            @Parameter(name = "postCode", description = "岗位编码", required = true)
    })
    public TypedResult<Boolean> checkPostCodeUnique(Long id, String postCode) {
        return TypedResult.success(postService.checkPostCodeUnique(id, postCode));
    }

    /**
     * 导出岗位信息
     *
     * @param post 岗位查询条件
     * @return 导出结果
     */
    @Log(title = "岗位管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('system:post:export')")
    @GetMapping("/export")
    @Operation(summary = "导出岗位信息")
    public TypedResult<Map<String, Object>> export(SysPost post) {
        startPage();
        List<SysPost> postList = postService.selectList(post);
        String fileName = ExcelUtils.exportExcelToFile(postList, "岗位管理", SysPost.class);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }
}
