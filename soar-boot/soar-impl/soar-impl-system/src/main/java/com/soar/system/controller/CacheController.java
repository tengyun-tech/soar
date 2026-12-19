package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.cache.service.ICacheDataService;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.page.PageInfo;
import com.soar.core.page.PapeHelper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/system/cache")
@Tag(name = "缓存管理")
public class CacheController extends SecurityController {
    private final ICacheDataService cacheDataService;

    /**
     * 获取所有缓存信息
     *
     * @param type 类型,0-全部,1-业务数据,2-非业务数据,3-缓存自动更新管理数据
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/25 21:46
     */
    @PreAuthorize("hasAuthority('system:cache:list')")
    @GetMapping("/list")
    @Operation(summary = "获取所有缓存信息", parameters = {
            @Parameter(name = "name", description = "名称"),
            @Parameter(name = "type", description = "类型,0-全部,1-业务数据,2-非业务数据")
    })
    public TypedResult<TypedListData<Map<String, Object>>> list(@RequestParam(required = false) String name,
                                                                @RequestParam(required = false) String type) {
        PageInfo pageInfo = PapeHelper.buildPageRequest();
        Map<String, Object> page = cacheDataService.selectList(name, type, pageInfo.getPageNum(), pageInfo.getPageSize());
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) page.getOrDefault("rows", List.of());
        Object total = page.get("total");
        long totalCount = total instanceof Number ? ((Number) total).longValue() : 0L;
        return TypedResult.list(rows, totalCount);
    }

    /**
     * 删除缓存
     *
     * @param key
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/25 21:49
     */
    @PreAuthorize("hasAuthority('system:cache:remove')")
    @PostMapping("/remove")
    @Operation(summary = "删除缓存", parameters = {
            @Parameter(name = "key", description = "缓存key", required = true)
    })
    public TypedResult<Boolean> remove(@RequestParam("key") String key) {
        boolean flag;
        try {
            flag = cacheDataService.remove(key);
        } catch (Exception e) {
            return TypedResult.error(e.getMessage(), Boolean.FALSE);
        }
        return flag ? TypedResult.success("删除成功", Boolean.TRUE) : TypedResult.error("删除失败", Boolean.FALSE);
    }

    /**
     * 刷新缓存
     *
     * @param key
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/25 21:59
     */
    @PreAuthorize("hasAuthority('system:cache:refresh')")
    @GetMapping("/refresh")
    @Operation(summary = "刷新缓存", parameters = {
            @Parameter(name = "key", description = "缓存key")
    })
    public TypedResult<Boolean> refresh(@RequestParam String key) {
        boolean flag = cacheDataService.refresh(key);
        return flag ? TypedResult.success("刷新成功", Boolean.TRUE) : TypedResult.error("刷新失败", Boolean.FALSE);
    }

    /**
     * 缓存详情
     *
     * @param key
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/1/25 21:59
     */
    @PreAuthorize("hasAuthority('system:cache:info')")
    @GetMapping("/info")
    @Operation(summary = "刷新缓存", parameters = {
            @Parameter(name = "key", description = "缓存key")
    })
    public TypedResult<Object> cacheInfo(@RequestParam String key) {
        return TypedResult.success(cacheDataService.info(key));
    }
}
