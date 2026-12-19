package com.soar.system.controller;

import com.soar.common.model.TypedResult;
import com.soar.core.config.ServerConfig;
import com.soar.auth.model.UserPrincipal;
import com.soar.system.domain.SysUser;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.ISysDiskFileService;
import com.soar.system.service.ISysMenuService;
import com.soar.system.service.ISysRoleService;
import com.soar.system.service.ISysUserService;
import com.soar.system.service.ISysUserSettingService;
import com.soar.system.utils.AvatarHelper;
import com.soar.system.vo.MenuVo;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProfileControllerTest {

    private final ISysMenuService menuService = mock(ISysMenuService.class);
    private final ISysUserService userService = mock(ISysUserService.class);
    private final ServerConfig serverConfig = new ServerConfig();
    private final ISysDiskFileService diskFileService = mock(ISysDiskFileService.class);
    private final ISysRoleService roleService = mock(ISysRoleService.class);
    private final ISysUserSettingService userSettingService = mock(ISysUserSettingService.class);

    @Test
    void getLoginUserInfoAndGetUserInfoUseTypedBridgeResponses() {
        SysUser current = user(99L, "tester");
        SysUser copied = user(99L, "tester");
        copied.setName("测试用户");
        SysUserSetting setting = new SysUserSetting();
        setting.setSkin("ocean");

        when(menuService.selectPermsByUser(99L, false)).thenReturn(Set.of("system:user:list"));
        when(menuService.selectByUser(99L, false)).thenReturn(List.of(menuVo("仪表盘")));
        Map<String, Object> roleMapping = new HashMap<>();
        roleMapping.put("roles", List.of("admin"));
        roleMapping.put("roleIds", List.of(1L));
        when(roleService.selectMapByUserId(99L)).thenReturn(roleMapping);
        when(userSettingService.selectByUserId(99L)).thenReturn(setting);
        when(userService.selectById(99L)).thenReturn(copied);

        TestableProfileController controller = controller(current);

        TypedResult<Map<String, Object>> loginInfo = controller.getLoginUserInfo();
        TypedResult<SysUser> userInfo = controller.getUserInfo();
        Map<String, Object> loginPayload = loginInfo.getData();
        Set<String> permissions = (Set<String>) loginPayload.get("permission");
        Map<String, Object> roles = (Map<String, Object>) loginPayload.get("roles");

        assertThat(loginInfo.getCode()).isZero();
        assertThat(loginPayload).containsKeys("menu", "permission", "user", "roles", "setting");
        assertThat(permissions).contains("system:user:list");
        assertThat(roles).containsEntry("roleIds", List.of(1L));
        assertThat(roles).doesNotContainKey("roles");

        assertThat(userInfo.getCode()).isZero();
        assertThat(userInfo.getData().getName()).isEqualTo("测试用户");
    }

    @Test
    void updateAndModifyPasswordPreserveTypedResponses() {
        SysUser current = user(99L, "tester");
        SysUser updated = user(99L, "tester");
        updated.setName("新名字");

        when(userService.update(updated, false)).thenReturn(true);
        when(userService.selectById(99L)).thenReturn(updated);
        when(userService.modifyPassword(current, "old", "new")).thenReturn(true);

        TestableProfileController controller = controller(current);
        controller.decryptedPasswords.put("app-1:old-enc", "old");
        controller.decryptedPasswords.put("app-1:new-enc", "new");

        TypedResult<SysUser> update = controller.update(updated);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("appid", "app-1");
        TypedResult<Void> modifyPassword = controller.modifyPassword(request, "new-enc", "old-enc");

        assertThat(update.getCode()).isZero();
        assertThat(update.getData().getName()).isEqualTo("新名字");
        assertThat(controller.lastSetUser).isEqualTo(updated);
        assertThat(controller.lastClearSession).isTrue();

        assertThat(modifyPassword.getCode()).isZero();
        assertThat(modifyPassword.getMsg()).isEqualTo("密码设置成功");
        assertThat(modifyPassword.getData()).isNull();
    }

    @Test
    void updateAndModifyPasswordFailureUseFailureMessages() {
        SysUser current = user(99L, "tester");
        SysUser pending = user(99L, "tester");

        when(userService.update(pending, false)).thenReturn(false);
        when(userService.modifyPassword(current, "old", "new")).thenReturn(false);

        TestableProfileController controller = controller(current);
        controller.decryptedPasswords.put("app-1:old-enc", "old");
        controller.decryptedPasswords.put("app-1:new-enc", "new");

        TypedResult<SysUser> update = controller.update(pending);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("appid", "app-1");
        TypedResult<Void> modifyPassword = controller.modifyPassword(request, "new-enc", "old-enc");

        assertThat(update.getCode()).isEqualTo(1);
        assertThat(update.getMsg()).isEqualTo("更新用户信息失败");
        assertThat(update.getData()).isNull();

        assertThat(modifyPassword.getCode()).isEqualTo(1);
        assertThat(modifyPassword.getMsg()).isEqualTo("密码设置失败");
        assertThat(modifyPassword.getData()).isNull();
    }

    @Test
    void updateAvatarAndSendMsgToUserUseTypedBridgeResponses() {
        SysUser current = user(99L, "tester");
        SysUser refreshed = user(99L, "tester");
        refreshed.setAvatar("/avatar/99.png");

        RecordingAvatarHelper helper = new RecordingAvatarHelper(99L, "/avatar/99.png");
        when(userService.update(org.mockito.ArgumentMatchers.any(SysUser.class), org.mockito.ArgumentMatchers.eq(false))).thenReturn(true);
        when(userService.selectById(99L)).thenReturn(refreshed);

        TestableProfileController controller = controller(current);
        controller.avatarHelper = helper;

        TypedResult<SysUser> avatar = controller.updateAvatar(99L, "tmp/avatar.png");
        TypedResult<Void> sendMsg = controller.sendMsgToUser(100L, "hello");

        assertThat(avatar.getCode()).isZero();
        assertThat(avatar.getData().getAvatar()).isEqualTo("/avatar/99.png");
        verify(diskFileService).deleteByFileName("tmp/avatar.png");
        assertThat(controller.lastSetUser).isEqualTo(refreshed);
        assertThat(controller.lastClearSession).isFalse();

        assertThat(sendMsg.getCode()).isZero();
        assertThat(sendMsg.getData()).isNull();
        assertThat(controller.lastMessageUserId).isEqualTo(100L);
        assertThat(controller.lastMessage).isEqualTo("hello");
    }

    @Test
    void updateAvatarFailureAndMissingUserReturnTypedErrors() {
        TestableProfileController controller = controller(null);
        controller.avatarHelper = new FailingAvatarHelper(99L, "保存失败");

        TypedResult<Map<String, Object>> missingUser = controller.getLoginUserInfo();
        TypedResult<SysUser> avatarFailure = controller.updateAvatar(99L, "tmp/avatar.png");

        assertThat(missingUser.getCode()).isEqualTo(11);
        assertThat(missingUser.getMsg()).isEqualTo("用户状态无效");
        assertThat(missingUser.getData()).isNull();

        assertThat(avatarFailure.getCode()).isEqualTo(1);
        assertThat(avatarFailure.getMsg()).isEqualTo("保存失败");
        assertThat(avatarFailure.getData()).isNull();
    }

    @Test
    void updateAvatarFailureAfterPersistenceUsesFailureMessage() {
        SysUser current = user(99L, "tester");
        RecordingAvatarHelper helper = new RecordingAvatarHelper(99L, "/avatar/99.png");
        when(userService.update(org.mockito.ArgumentMatchers.any(SysUser.class), org.mockito.ArgumentMatchers.eq(false))).thenReturn(false);

        TestableProfileController controller = controller(current);
        controller.avatarHelper = helper;

        TypedResult<SysUser> avatarFailure = controller.updateAvatar(99L, "tmp/avatar.png");

        assertThat(avatarFailure.getCode()).isEqualTo(1);
        assertThat(avatarFailure.getMsg()).isEqualTo("更新头像失败");
        assertThat(avatarFailure.getData()).isNull();
    }

    private TestableProfileController controller(SysUser currentUser) {
        return new TestableProfileController(
                menuService,
                userService,
                serverConfig,
                diskFileService,
                roleService,
                userSettingService,
                currentUser
        );
    }

    private SysUser user(Long id, String userName) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setUserName(userName);
        user.setName("测试用户");
        return user;
    }

    private MenuVo menuVo(String title) {
        MenuVo menu = new MenuVo();
        menu.setName(title);
        return menu;
    }

    static class TestableProfileController extends ProfileController {
        private final SysUser currentUser;
        private SysUser lastSetUser;
        private Boolean lastClearSession;
        private AvatarHelper avatarHelper;
        private Long lastMessageUserId;
        private String lastMessage;

        TestableProfileController(
                ISysMenuService sysMenuService,
                ISysUserService sysUserService,
                ServerConfig serverConfig,
                ISysDiskFileService sysDiskFileService,
                ISysRoleService sysUserRoleService,
                ISysUserSettingService sysUserSettingService,
                SysUser currentUser
        ) {
            super(sysMenuService, sysUserService, serverConfig, sysDiskFileService, sysUserRoleService,
                    sysUserSettingService, null, null);
            this.currentUser = currentUser;
        }

        private final Map<String, String> decryptedPasswords = new java.util.HashMap<>();
        @Override
        public <T> T getUser() {
            return (T) currentUser;
        }

        @Override
        public Long getUserId() {
            return currentUser == null ? null : currentUser.getId();
        }

        @Override
        protected void setUser(UserPrincipal user, boolean clearSession) {
            this.lastSetUser = (SysUser) user;
            this.lastClearSession = clearSession;
        }

        @Override
        protected AvatarHelper createAvatarHelper(Long userId, String avatarFile) {
            return avatarHelper == null ? super.createAvatarHelper(userId, avatarFile) : avatarHelper;
        }

        @Override
        protected String decryptPassword(String appid, String password) {
            return decryptedPasswords.getOrDefault(appid + ":" + password, password);
        }

        @Override
        protected void sendTipMessage(Long userId, String message) {
            this.lastMessageUserId = userId;
            this.lastMessage = message;
        }
    }

    static class RecordingAvatarHelper extends AvatarHelper {
        private final String avatarUrl;

        RecordingAvatarHelper(Long userId, String avatarUrl) {
            super(userId);
            this.avatarUrl = avatarUrl;
        }

        @Override
        public void saveAvatar() {
        }

        @Override
        public String getAvatarUrl() {
            return avatarUrl;
        }
    }

    static class FailingAvatarHelper extends AvatarHelper {
        private final String message;

        FailingAvatarHelper(Long userId, String message) {
            super(userId);
            this.message = message;
        }

        @Override
        public void saveAvatar() throws Exception {
            throw new Exception(message);
        }
    }
}
