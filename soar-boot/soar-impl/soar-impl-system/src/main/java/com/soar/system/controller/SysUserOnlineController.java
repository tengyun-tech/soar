package com.soar.system.controller;

import cn.hutool.core.util.ObjectUtil;
import com.github.pagehelper.PageInfo;
import com.soar.auth.controller.SecurityController;
import com.soar.auth.model.LoginUser;
import com.soar.auth.service.TokenService;
import com.soar.cache.redis.ICacheService;
import com.soar.common.constants.Constants;
import com.soar.common.enums.BusinessType;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.annotation.Log;
import com.soar.system.domain.SysUserOnline;
import com.soar.system.service.ISysUserOnlineService;
import com.soar.util.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 在线用户监控
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/monitor/online")
@Tag(name = "登录鉴权")
@Slf4j
public class SysUserOnlineController extends SecurityController {
    private final ICacheService iCacheService;
    private final ISysUserOnlineService sysUserOnlineService;
    private final TokenService tokenService;

    public SysUserOnlineController(ICacheService iCacheService, ISysUserOnlineService sysUserOnlineService, TokenService tokenService) {
        this.iCacheService = iCacheService;
        this.sysUserOnlineService = sysUserOnlineService;
        this.tokenService = tokenService;
    }

    /**
     * 在线用户列表
     *
     * @param ipaddr   查询条件，ip地址
     * @param userName 查询条件，用户名
     * @return 在线用户列表
     */
    @PreAuthorize("hasAuthority('monitor:online:list')")
    @GetMapping("/list")
    @Operation(summary = "在线用户列表", parameters = {@Parameter(name = "ipaddr", description = "ip地址"), @Parameter(name = "userName", description = "用户名称")})
    public TypedResult<TypedListData<SysUserOnline>> list(@RequestParam(value = "ipaddr", required = false) String ipaddr, @RequestParam(value = "userName", required = false) String userName) {
        Set<String> keys = iCacheService.keys(Constants.ACCOUNT + "*");
        List<SysUserOnline> userOnlineList = new ArrayList<>();
        if (ObjectUtil.isNotNull(keys)) {
            try {
                List<LoginUser> loginUserList = iCacheService.multiGet(keys);
                for (LoginUser loginUser : loginUserList) {
                    if (loginUser == null) {
                        continue;
                    }
                    if (StringUtils.isNotEmpty(ipaddr) && !StringUtils.equals(ipaddr, loginUser.getIpaddr())) {
                        continue;
                    }
                    if (StringUtils.isNotEmpty(userName) && !StringUtils.equals(userName, loginUser.getUser().getUserName())) {
                        continue;
                    }
                    SysUserOnline sysUserOnline = sysUserOnlineService.loginUserToUserOnline(loginUser);
                    userOnlineList.add(sysUserOnline);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
                for (String key : keys) {
                    iCacheService.remove(key);
                }
            }
        }
        userOnlineList.removeAll(Collections.singleton(null));
        Collections.sort(userOnlineList);
        return TypedResult.list(userOnlineList, new PageInfo<>(userOnlineList).getTotal());
    }

    /**
     * 强退用户
     *
     * @param userName 用户名
     * @return 强退结果
     */
    @PreAuthorize("hasAuthority('monitor:online:forceLogout')")
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @DeleteMapping("/{userName}")
    @Operation(summary = "强退用户", parameters = {
            @Parameter(name = "sessionId", description = "用户名", required = true)
    })
    public TypedResult<Void> forceLogout(@PathVariable("userName") String userName) {
        tokenService.delLoginUsersByUserName(userName);
        return TypedResult.success((Void) null);
    }
}
