package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.github.pagehelper.PageInfo;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysArticle;
import com.soar.system.service.ISysArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 文章发布 Controller
 *
 * @author apple
 * @date 2023/07/23 10:42
 */
@RestController
@RequestMapping("/system/article")
@Tag(name = "文章发布")
public class SysArticleController extends SecurityController {

    private final ISysArticleService sysArticleService;

    public SysArticleController(ISysArticleService sysArticleService) {
        this.sysArticleService = sysArticleService;
    }

    /**
     * 查询文章发布列表
     *
     * @param type       类型
     * @param topic      主题
     * @param topicTitle 主题文字
     * @param title      标题
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 10:42
     */
    @PreAuthorize("hasAuthority('system:article:list')")
    @GetMapping("/list")
    @Operation(summary = "查询文章发布列表", parameters = {
            @Parameter(name = "type", description = "类型"),
            @Parameter(name = "topic", description = "主题"),
            @Parameter(name = "topicTitle", description = "主题文字"),
            @Parameter(name = "title", description = "标题")
    })
    public TypedResult<TypedListData<SysArticle>> list(
            @RequestParam(value = "type", required = false) Integer type,
            @RequestParam(value = "topic", required = false) String topic,
            @RequestParam(value = "topicTitle", required = false) String topicTitle,
            @RequestParam(value = "title", required = false) String title) {
        startPage();
        List<SysArticle> list = sysArticleService.selectList(null, topic, topicTitle, type, title);
        return TypedResult.list(list, new PageInfo<>(list).getTotal());
    }

    /**
     * 查询文章树形列表
     *
     * @param type       类型
     * @param topic      主题
     * @param topicTitle 主题文字
     * @param title      标题
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 10:42
     */
    @PreAuthorize("hasAuthority('system:article:list')")
    @GetMapping("/tree")
    @Operation(summary = "查询文章发布列表", parameters = {
            @Parameter(name = "type", description = "类型"),
            @Parameter(name = "topic", description = "主题"),
            @Parameter(name = "topicTitle", description = "主题文字"),
            @Parameter(name = "title", description = "标题")
    })
    public TypedResult<List<SysArticle>> treeList(@RequestParam(value = "type", required = false) Integer type,
                                                  @RequestParam(value = "topic", required = false) String topic,
                                                  @RequestParam(value = "topicTitle", required = false) String topicTitle,
                                                  @RequestParam(value = "title", required = false) String title) {
        return TypedResult.success(sysArticleService.treeList(type, topicTitle, title));
    }

    /**
     * 主题列表
     *
     * @return 响应结果
     * @author apple
     * @date 2023/7/23 12:58
     */
    @PreAuthorize("hasAuthority('system:article:list')")
    @GetMapping("topics")
    @Operation(summary = "主题列表")
    public TypedResult<List<Map<String, String>>> topicList() {
        List<Map<String, String>> topics = sysArticleService.topicList();
        return TypedResult.success(topics);
    }

    /**
     * 获取文章发布详情
     *
     * @param id 文章发布ID
     * @return 响应结果
     * @author apple
     * @date 2023/5/27 18:36
     */
    @PreAuthorize("hasAuthority('system:article:list')")
    @GetMapping("/byid")
    @Operation(summary = "获取文章发布详情", parameters = {
            @Parameter(name = "id", description = "文章发布ID")
    })
    public TypedResult<SysArticle> byid(@RequestParam("id") Long id) {
        return TypedResult.success(sysArticleService.selectById(id));
    }

    /**
     * 新增文章发布
     *
     * @param sysArticle 文章发布
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 10:42
     */
    @Log(title = "文章发布", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:article:add')")
    @PostMapping("/add")
    @Operation(summary = "新增文章发布")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysArticle sysArticle) {
        sysArticle.setCreatedBy(getUserId());
        sysArticle.setCreatedAt(new Date());
        boolean success = sysArticleService.insert(sysArticle);
        return success
                ? TypedResult.success("新增文章发布成功", true)
                : TypedResult.error("新增文章发布失败", false);
    }

    /**
     * 保存编辑文章发布
     *
     * @param sysArticle 文章发布
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 10:42
     */
    @Log(title = "文章发布", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:article:edit')")
    @PutMapping("/edit")
    @Operation(summary = "保存编辑文章发布")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysArticle sysArticle) {
        sysArticle.setUpdatedBy(getUserId());
        sysArticle.setUpdatedAt(new Date());
        boolean success = sysArticleService.update(sysArticle);
        return success
                ? TypedResult.success("修改文章发布成功！", true)
                : TypedResult.error("修改文章发布失败", false);
    }

    /**
     * 删除文章发布
     *
     * @param uids 文章发布ID
     * @return 操作结果
     * @author apple
     * @date 2023/07/23 10:42
     */
    @Log(title = "文章发布", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:article:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除文章发布", parameters = {
            @Parameter(name = "uids", description = "id列表，逗号分隔", required = true)
    })
    public TypedResult<Boolean> remove(
            @RequestParam("ids") Long[] ids) {
        boolean success = sysArticleService.deleteByIds(ids);
        return success
                ? TypedResult.success("删除文章发布成功", true)
                : TypedResult.error("删除文章发布失败", false);
    }

    /**
     * 获取目录树
     *
     * @return 响应结果
     * @author apple
     * @date 2023/7/23 11:45
     */
    @PreAuthorize("hasAuthority('system:article:list')")
    @GetMapping("/catalog")
    @Operation(summary = "获取目录树")
    public TypedResult<List<SysArticle>> catalog() {
        List<SysArticle> list = sysArticleService.treeList(1, null, null);
        return TypedResult.success(list);
    }
}
