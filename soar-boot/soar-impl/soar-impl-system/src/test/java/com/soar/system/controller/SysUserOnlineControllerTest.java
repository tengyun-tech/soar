package com.soar.system.controller;

import com.soar.auth.model.LoginUser;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.model.UserPrincipal;
import com.soar.auth.service.TokenService;
import com.soar.cache.redis.ICacheService;
import com.soar.common.constants.Constants;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysUserOnline;
import com.soar.system.service.ISysUserOnlineService;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysUserOnlineControllerTest {

    private final ICacheService cacheService = mock(ICacheService.class);
    private final ISysUserOnlineService sysUserOnlineService = mock(ISysUserOnlineService.class);
    @Test
    void listReturnsTypedRowsAndFiltersNullEntries() {
        RecordingTokenService tokenService = new RecordingTokenService(cacheService);
        LoginUser matched = loginUser("alice", "10.0.0.1");
        LoginUser skippedByIp = loginUser("bob", "10.0.0.2");
        SysUserOnline aliceOnline = onlineUser("alice", "10.0.0.1", 2_000L);

        Set<String> keys = new LinkedHashSet<>(List.of("account:1", "account:2", "account:3"));
        when(cacheService.keys(Constants.ACCOUNT + "*")).thenReturn(keys);
        when(cacheService.multiGet(keys))
                .thenReturn(Arrays.asList(matched, null, skippedByIp));
        when(sysUserOnlineService.loginUserToUserOnline(matched)).thenReturn(aliceOnline);

        SysUserOnlineController controller = new SysUserOnlineController(cacheService, sysUserOnlineService, tokenService);

        TypedResult<TypedListData<SysUserOnline>> response = controller.list("10.0.0.1", "alice");

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(1);
        assertThat(response.getData().getRows()).containsExactly(aliceOnline);
    }

    @Test
    void listClearsKeysWhenCacheReadFails() {
        RecordingTokenService tokenService = new RecordingTokenService(cacheService);
        Set<String> keys = new LinkedHashSet<>(List.of("account:1", "account:2"));
        when(cacheService.keys(Constants.ACCOUNT + "*")).thenReturn(keys);
        when(cacheService.multiGet(keys)).thenThrow(new IllegalStateException("boom"));

        SysUserOnlineController controller = new SysUserOnlineController(cacheService, sysUserOnlineService, tokenService);

        TypedResult<TypedListData<SysUserOnline>> response = controller.list(null, null);

        assertThat(response.getCode()).isZero();
        assertThat(response.getData().getRows()).isEmpty();
        assertThat(response.getData().getTotal()).isZero();
        verify(cacheService).remove("account:1");
        verify(cacheService).remove("account:2");
    }

    @Test
    void forceLogoutReturnsTypedVoidResponse() {
        RecordingTokenService tokenService = new RecordingTokenService(cacheService);
        SysUserOnlineController controller = new SysUserOnlineController(cacheService, sysUserOnlineService, tokenService);

        TypedResult<Void> response = controller.forceLogout("alice");

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData()).isNull();
        assertThat(tokenService.deletedUserName).isEqualTo("alice");
    }

    private LoginUser loginUser(String userName, String ipaddr) {
        LoginUser loginUser = new LoginUser();
        loginUser.setIpaddr(ipaddr);
        UserPrincipal user = new UserPrincipal();
        user.setUserName(userName);
        loginUser.setUser(user);
        return loginUser;
    }

    private SysUserOnline onlineUser(String loginName, String ipaddr, long lastAccessTimeMillis) {
        SysUserOnline userOnline = new SysUserOnline();
        userOnline.setLoginName(loginName);
        userOnline.setIpaddr(ipaddr);
        userOnline.setLastAccessTime(new Date(lastAccessTimeMillis));
        return userOnline;
    }

    static class RecordingTokenService extends TokenService {
        private String deletedUserName;

        RecordingTokenService(ICacheService cacheService) {
            super(cacheService, new JwtProperties());
        }

        @Override
        public void delLoginUsersByUserName(String userName) {
            deletedUserName = userName;
        }
    }
}
