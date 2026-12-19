package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.cache.redis.ICacheService;
import com.soar.common.model.TypedResult;
import com.soar.web.domain.Server;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 服务器监控
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/monitor")
@Tag(name = "通用信息")
public class MonitorController extends SecurityController {

    private final ICacheService cacheService;

    public MonitorController(ICacheService cacheService) {
        this.cacheService = cacheService;
    }

    /**
     * 获取服务器运行信息
     *
     * @return 服务器运行信息
     */
    @PreAuthorize("hasAuthority('monitor:server:list')")
    @GetMapping("server")
    @Operation(summary = "获取服务器运行信息")
    public TypedResult<Server> server() {
        Server server = createServer();
        server.copyTo();
        server.setCache(cacheService.getCacheInfo());
        return TypedResult.success(server);
    }

    protected Server createServer() {
        return new Server();
    }
}
