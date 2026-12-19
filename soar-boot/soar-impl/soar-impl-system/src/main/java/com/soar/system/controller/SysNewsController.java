package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.system.domain.SysNews;
import com.soar.system.service.ISysNewsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 系统新闻 Controller
 *
 * @author apple
 * @date 2023/05/27 14:36
 */
@RestController
@RequestMapping("/system/news")
@Tag(name = "系统新闻")
public class SysNewsController extends SecurityController {

    private final ISysNewsService sysNewsService;

    public SysNewsController(ISysNewsService sysNewsService) {
        this.sysNewsService = sysNewsService;
    }

    /**
     * 查询系统新闻列表
     *
     * @param title       标题
     * @param description 内容简介
     * @param author      作者
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 14:36
     */
    @PreAuthorize("hasAuthority('system:news:list')")
    @PostMapping("/list")
    @Operation(summary = "查询系统新闻列表", parameters = {
            @Parameter(name = "title", description = "标题"),
            @Parameter(name = "description", description = "内容简介"),
            @Parameter(name = "author", description = "作者")
    })
    public TypedResult<TypedListData<SysNews>> list(
            String title,
            String description,
            String author) {
        startPage();
        List<SysNews> list = sysNewsService.selectList(title, description, author);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 新增系统新闻
     *
     * @param sysNews 系统新闻
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 14:36
     */
    @Log(title = "系统新闻", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:news:add')")
    @PostMapping("/add")
    @Operation(summary = "新增系统新闻")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysNews sysNews) {
        sysNews.setCreatedBy(getUserId());
        sysNews.setCreatedAt(new Date());
        boolean success = sysNewsService.insert(sysNews);
        return success
                ? TypedResult.success("新增系统新闻成功", true)
                : TypedResult.error("新增系统新闻失败", false);
    }

    /**
     * 保存编辑系统新闻
     *
     * @param sysNews 系统新闻
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 14:36
     */
    @Log(title = "系统新闻", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:news:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑系统新闻")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysNews sysNews) {
        sysNews.setUpdatedBy(getUserId());
        sysNews.setUpdatedAt(new Date());
        boolean success = sysNewsService.update(sysNews);
        return success
                ? TypedResult.success("修改系统新闻成功！", true)
                : TypedResult.error("修改系统新闻失败", false);
    }

    /**
     * 删除系统新闻
     *
     * @param uids 系统新闻ID
     * @return 操作结果
     * @author apple
     * @date 2023/05/27 14:36
     */
    @Log(title = "系统新闻", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:news:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除系统新闻", parameters = {
            @Parameter(name = "uids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            Long[] ids) {
        boolean success = sysNewsService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除系统新闻成功", true)
                : TypedResult.error("删除系统新闻失败", false);
    }

    /**
     * 获取最新新闻
     *
     * @param num 获取条数
     * @return 最新新闻分页列表
     * @author apple
     * @date 2023/9/4 19:36
     */
    //@PreAuthorize("hasAuthority('system:news:list')")
    @GetMapping("/newest")
    @Operation(summary = "获取最新新闻", parameters = {
            @Parameter(name = "num", description = "获取条数")
    })
    public TypedResult<TypedListData<SysNews>> newest(Integer num) {
        List<SysNews> list = sysNewsService.newest(num);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 获取新闻详情
     *
     * @param id 新闻ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:news:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取通知公告详情", parameters = {
            @Parameter(name = "id", description = "新闻ID")
    })
    public TypedResult<SysNews> byid(Long id) {
        return TypedResult.success(sysNewsService.selectById(id));
    }

    /**
     * 阅读新闻
     *
     * @param id 新闻ID
     * @return 响应结果
     * @author apple
     * @date 2023/6/19 22:45
     */
    @PreAuthorize("hasAuthority('system:news:list')")
    @PostMapping("read")
    @Operation(summary = "阅读新闻", parameters = {
            @Parameter(name = "id", description = "新闻ID")
    })
    public TypedResult<SysNews> read(@RequestParam("id") Long id) {
        return TypedResult.success(sysNewsService.read(id));
    }
}
