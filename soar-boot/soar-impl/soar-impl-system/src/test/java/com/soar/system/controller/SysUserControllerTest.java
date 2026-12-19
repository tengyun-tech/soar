package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.constants.Constants;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.system.domain.SysDept;
import com.soar.system.domain.SysPost;
import com.soar.system.domain.SysUser;
import com.soar.system.vo.UserExportVo;
import com.soar.system.service.ISysDeptService;
import com.soar.system.service.ISysParamService;
import com.soar.system.service.ISysPostService;
import com.soar.system.service.ISysRoleService;
import com.soar.system.service.ISysUserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysUserControllerTest {

    private final ISysUserService userService = mock(ISysUserService.class);
    private final ISysRoleService roleService = mock(ISysRoleService.class);
    private final ISysPostService postService = mock(ISysPostService.class);
    private final ISysParamService paramService = mock(ISysParamService.class);
    private final ISysDeptService deptService = mock(ISysDeptService.class);
    private final Kaptcha kaptcha = mock(Kaptcha.class);
    private final TestableSysUserController userController =
            new TestableSysUserController(userService, roleService, postService, paramService, deptService, false, 99L, 8L);
    private final TestableSysUserController adminController =
            new TestableSysUserController(userService, roleService, postService, paramService, deptService, true, 1L, 1L);

    @BeforeEach
    void setUpContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("pageNum", "1");
        request.setParameter("pageSize", "10");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("tester", "secret")
        );
        ReflectionTestUtils.setField(userController, "kaptcha", kaptcha);
        ReflectionTestUtils.setField(adminController, "kaptcha", kaptcha);
    }

    @AfterEach
    void clearContext() {
        RequestContextHolder.resetRequestAttributes();
        SecurityContextHolder.clearContext();
    }

    @Test
    void addEditRemoveAndResetPwdUseTypedBooleanPayloads() {
        SysUser user = user("alice", "Alice");
        user.setEmail("alice@example.com");
        user.setPhoneNumber("13800000000");
        user.setId(2L);
        Long[] ids = {2L};

        when(userService.checkUserNameUnique(null, "alice")).thenReturn(true);
        when(userService.checkPhoneUnique(null, "13800000000")).thenReturn(true);
        when(userService.checkEmailUnique(null, "alice@example.com")).thenReturn(true);
        when(userService.checkPhoneUnique(2L, "13800000000")).thenReturn(true);
        when(userService.checkEmailUnique(2L, "alice@example.com")).thenReturn(true);
        when(paramService.selectByCode(Constants.DEFAULT_PASSWORD_CONFIG_KEY)).thenReturn("pwd-123");
        when(userService.insert(user)).thenReturn(true);
        when(userService.update(user, true)).thenReturn(false);
        when(userService.selectById(2L)).thenReturn(user);
        when(userService.deleteByIds(ids, false)).thenReturn(1);
        when(userService.resetUserPwd(2L)).thenReturn(true);

        user.setId(null);
        TypedResult<Boolean> add = userController.addSave(user);
        user.setId(2L);
        TypedResult<Boolean> edit = userController.editSave(user);
        TypedResult<Boolean> remove = userController.remove(ids, false);
        TypedResult<Boolean> resetPwd = userController.resetPwd(2L);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("用户新增成功");
        assertThat(add.getData()).isTrue();
        assertThat(user.getCreatedBy()).isEqualTo(99L);
        assertThat(user.getPassword()).isEqualTo("pwd-123");

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("用户修改失败");
        assertThat(edit.getData()).isFalse();
        assertThat(user.getUpdatedBy()).isEqualTo(99L);
        assertThat(user.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("用户删除成功");
        assertThat(remove.getData()).isTrue();

        assertThat(resetPwd.getCode()).isZero();
        assertThat(resetPwd.getMsg()).isEqualTo("重置密码成功");
        assertThat(resetPwd.getData()).isTrue();
    }

    @Test
    void addSaveFallsBackToFrameworkDefaultPasswordWhenConfigMissing() {
        SysUser user = user("daisy", "Daisy");
        user.setEmail("daisy@example.com");
        user.setPhoneNumber("13800000002");

        when(userService.checkUserNameUnique(null, "daisy")).thenReturn(true);
        when(userService.checkPhoneUnique(null, "13800000002")).thenReturn(true);
        when(userService.checkEmailUnique(null, "daisy@example.com")).thenReturn(true);
        when(paramService.selectByCode(Constants.DEFAULT_PASSWORD_CONFIG_KEY)).thenReturn("");
        when(userService.insert(user)).thenReturn(true);

        TypedResult<Boolean> add = userController.addSave(user);

        assertThat(add.getCode()).isZero();
        assertThat(add.getData()).isTrue();
        assertThat(user.getPassword()).isEqualTo(Constants.DEFAULT_PASSWORD);
    }

    @Test
    void listAndByDeptsUseTypedResponsesForAdminAndScopedUser() {
        SysUser scopedUser = user("bob", "Bob");
        scopedUser.setDeptId(8L);
        scopedUser.setOrgId(10L);

        Page<SysUser> scopedList = new Page<>(1, 10);
        scopedList.setTotal(3);
        scopedList.add(scopedUser);

        Page<SysUser> adminList = new Page<>(1, 10);
        adminList.setTotal(5);
        adminList.add(user("admin-user", "Admin"));

        when(deptService.children(8L, 0)).thenReturn(List.of(dept(9L, "研发一部")));
        when(userService.selectList("bob", "Bob", 10L, 8L, "研发", 1, 0, "13800000000", 0, "staff", List.of(8L, 9L)))
                .thenReturn(scopedList);
        when(userService.selectList("admin-user", "Admin", 10L, 8L, "研发", 1, 0, "13800000000", 0, "staff", null))
                .thenReturn(adminList);
        when(userService.selectByDept(new Long[]{8L, 9L})).thenReturn(List.of(scopedUser));

        TypedResult<TypedListData<SysUser>> scoped = userController.list(
                "bob", "Bob", null, 8L, "研发", 1, 0, "13800000000", "staff", 0
        );
        TypedResult<TypedListData<SysUser>> admin = adminController.list(
                "admin-user", "Admin", 10L, 8L, "研发", 1, 0, "13800000000", "staff", 0
        );
        TypedResult<List<SysUser>> byDepts = userController.byDepts("8,9");
        TypedResult<List<SysUser>> missingDepts = userController.byDepts("");

        assertThat(scoped.getCode()).isZero();
        assertThat(scoped.getData().getTotal()).isEqualTo(3);
        assertThat(scoped.getData().getRows().get(0).getUserName()).isEqualTo("bob");

        assertThat(admin.getCode()).isZero();
        assertThat(admin.getData().getTotal()).isEqualTo(5);
        assertThat(admin.getData().getRows().get(0).getUserName()).isEqualTo("admin-user");

        assertThat(byDepts.getCode()).isZero();
        assertThat(byDepts.getData()).hasSize(1);

        assertThat(missingDepts.getCode()).isEqualTo(1);
        assertThat(missingDepts.getMsg()).isEqualTo("参数depts不能为空");
    }

    @Test
    void rolePostDetailsAndUniquenessChecksUseTypedBridgeResponses() {
        SysUser user = user("charlie", "Charlie");
        user.setId(6L);
        SysPost post = new SysPost();
        post.setId(7L);
        post.setPostName("开发");

        when(roleService.selectMapByUserId(6L)).thenReturn(Map.of("roles", List.of("admin")));
        when(postService.selectByUserId(6L)).thenReturn(Map.of("posts", List.of("dev")));
        when(postService.selectListByUserId(6L)).thenReturn(List.of(post));
        when(userService.checkUserNameUnique(6L, "charlie")).thenReturn(true);
        when(userService.checkPhoneUnique(6L, "13800000001")).thenReturn(false);
        when(userService.checkEmailUnique(6L, "charlie@example.com")).thenReturn(true);
        when(userService.selectById(6L)).thenReturn(user);
        when(userService.selectById(6L)).thenReturn(user);

        TypedResult<Map<String, Object>> role = userController.getUserRole(6L);
        TypedResult<Map<String, Object>> postMap = userController.getUserPost(6L);
        TypedResult<List<?>> postList = userController.getPostListByUserId(6L);
        TypedResult<Boolean> userNameUnique = userController.checkUserNameUnique(6L, "charlie");
        TypedResult<Boolean> phoneUnique = userController.checkPhoneUnique(6L, "13800000001");
        TypedResult<Boolean> emailUnique = userController.checkEmailUnique(6L, "charlie@example.com");
        TypedResult<SysUser> byUid = userController.userById(6L);
        TypedResult<SysUser> byId = userController.userById(6L);

        assertThat(role.getCode()).isZero();
        assertThat(role.getData()).containsEntry("roles", List.of("admin"));

        assertThat(postMap.getCode()).isZero();
        assertThat(postMap.getData()).containsEntry("posts", List.of("dev"));

        assertThat(postList.getCode()).isZero();
        assertThat(postList.getData()).hasSize(1);

        assertThat(userNameUnique.getCode()).isZero();
        assertThat(userNameUnique.getData()).isTrue();

        assertThat(phoneUnique.getCode()).isZero();
        assertThat(phoneUnique.getData()).isFalse();

        assertThat(emailUnique.getCode()).isZero();
        assertThat(emailUnique.getData()).isTrue();

        assertThat(byUid.getCode()).isZero();
        assertThat(byUid.getData().getUserName()).isEqualTo("charlie");

        assertThat(byId.getCode()).isZero();
        assertThat(byId.getData().getId()).isEqualTo(6L);
    }

    @Test
    void destroyUsesTypedEmptyPayloadAndValidatesCaptcha() {
        when(kaptcha.validate("key-1", "1234")).thenReturn(false);
        when(kaptcha.validate("key-2", "5678")).thenReturn(true);
        when(userService.destroy(9L)).thenReturn(false);
        when(userService.destroy(10L)).thenReturn(true);

        TypedResult<Void> invalidCaptcha = userController.destroy(9L, "key-1", "1234");
        TypedResult<Void> destroyFailed = userController.destroy(9L, "key-2", "5678");
        TypedResult<Void> destroySuccess = userController.destroy(10L, "key-2", "5678");

        assertThat(invalidCaptcha.getCode()).isEqualTo(1);
        assertThat(invalidCaptcha.getMsg()).isEqualTo("验证码不正确");
        assertThat(invalidCaptcha.getData()).isNull();

        assertThat(destroyFailed.getCode()).isEqualTo(1);
        assertThat(destroyFailed.getMsg()).isEqualTo("销毁账号失败");
        assertThat(destroyFailed.getData()).isNull();

        assertThat(destroySuccess.getCode()).isZero();
        assertThat(destroySuccess.getMsg()).isEmpty();
        assertThat(destroySuccess.getData()).isNull();
    }

    @Test
    void addSaveRejectsDuplicateUserNameBeforeInsert() {
        SysUser user = user("alice", "Alice");

        when(userService.checkUserNameUnique(null, "alice")).thenReturn(false);

        assertThatThrownBy(() -> userController.addSave(user))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增用户'alice'失败，登录账号已存在");
    }

    @Test
    void editSaveRejectsSuperAdminMutation() {
        SysUser user = user("root", "Root");
        user.setId(1L);

        assertThatThrownBy(() -> userController.editSave(user))
                .isInstanceOf(BusinessException.class)
                .hasMessage("不允许修改超级管理员用户");
    }

    @Test
    void exportReturnsTypedFileNamePayloadForScopedAndAdminUser() {
        SysUser scopedUser = user("bob", "Bob");
        scopedUser.setDeptName("研发一部");
        scopedUser.setSex(1);
        scopedUser.setStatus(0);
        SysUser adminUser = user("admin-user", "Admin");
        adminUser.setDeptName("平台部");
        adminUser.setSex(0);
        adminUser.setStatus(2);

        when(userService.selectList("bob", "Bob", 10L, 8L, "研发", 1, 0, "13800000000", 0, "staff"))
                .thenReturn(List.of(scopedUser));
        when(userService.selectList("admin-user", "Admin", null, 8L, "研发", 1, 0, "13800000000", 0, "staff"))
                .thenReturn(List.of(adminUser));

        try (MockedStatic<ExcelUtils> excelUtils = mockStatic(ExcelUtils.class)) {
            excelUtils.when(() -> ExcelUtils.exportExcelToFile(anyList(), org.mockito.ArgumentMatchers.eq("用户信息"), org.mockito.ArgumentMatchers.eq(UserExportVo.class)))
                    .thenAnswer(invocation -> {
                        @SuppressWarnings("unchecked")
                        List<UserExportVo> users = invocation.getArgument(0);
                        UserExportVo exportVo = users.get(0);
                        if ("admin-user".equals(exportVo.getUserName())) {
                            assertThat(exportVo.getEmail()).isEqualTo("a********r@example.com");
                            assertThat(exportVo.getPhoneNumber()).isEqualTo("138****0000");
                            assertThat(exportVo.getStatus()).isEqualTo(2);
                        } else {
                            assertThat(exportVo.getEmail()).isEqualTo("b*b@example.com");
                            assertThat(exportVo.getPhoneNumber()).isEqualTo("138****0000");
                            assertThat(exportVo.getDeptName()).isEqualTo("研发一部");
                        }
                        return "admin-user".equals(exportVo.getUserName())
                                ? "admin-users.xlsx"
                                : "scoped-users.xlsx";
                    });

            TypedResult<Map<String, Object>> scoped = userController.export(
                    "bob", "Bob", 8L, "研发", 1, 0, "13800000000", "staff"
            );
            TypedResult<Map<String, Object>> admin = adminController.export(
                    "admin-user", "Admin", 8L, "研发", 1, 0, "13800000000", "staff"
            );

            assertThat(scoped.getCode()).isZero();
            assertThat(scoped.getMsg()).isEmpty();
            assertThat(scoped.getData()).containsEntry("fileName", "scoped-users.xlsx");

            assertThat(admin.getCode()).isZero();
            assertThat(admin.getMsg()).isEmpty();
            assertThat(admin.getData()).containsEntry("fileName", "admin-users.xlsx");
        }
    }

    private SysUser user(String userName, String name) {
        SysUser user = new SysUser();
        user.setUserName(userName);
        user.setName(name);
        user.setPhoneNumber("13800000000");
        user.setEmail(userName + "@example.com");
        user.setDeptId(8L);
        user.setOrgId(10L);
        return user;
    }

    private SysDept dept(Long id, String name) {
        SysDept dept = new SysDept();
        dept.setId(id);
        dept.setDeptName(name);
        return dept;
    }

    static class TestableSysUserController extends SysUserController {
        private final ISysUserService sysUserService;
        private final boolean admin;
        private final Long userId;
        private final Long deptId;

        TestableSysUserController(
                ISysUserService sysUserService,
                ISysRoleService roleService,
                ISysPostService postService,
                ISysParamService configService,
                ISysDeptService sysDeptService,
                boolean admin,
                Long userId,
                Long deptId
        ) {
            super(sysUserService, roleService, postService, configService, sysDeptService);
            this.sysUserService = sysUserService;
            this.admin = admin;
            this.userId = userId;
            this.deptId = deptId;
        }

        @Override
        public TypedResult<Boolean> remove(Long[] ids, boolean force) {
            return sysUserService.deleteByIds(ids, force) > 0
                    ? TypedResult.success("用户删除成功", true)
                    : TypedResult.error("用户删除失败", false);
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        public boolean isAdmin() {
            return admin;
        }

        @Override
        public <T> T getUser() {
            SysUser user = new SysUser();
            user.setId(userId);
            user.setUserName(admin ? "admin" : "tester");
            user.setDeptId(deptId);
            user.setOrgId(10L);
            return (T) user;
        }
    }
}
