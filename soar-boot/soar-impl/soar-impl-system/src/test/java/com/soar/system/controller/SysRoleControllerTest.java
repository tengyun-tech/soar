package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysRole;
import com.soar.system.service.ISysMenuService;
import com.soar.system.service.ISysRoleService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class SysRoleControllerTest {

    private final ISysRoleService roleService = mock(ISysRoleService.class);
    private final ISysMenuService menuService = mock(ISysMenuService.class);
    private final TestableSysRoleController controller = new TestableSysRoleController(roleService, menuService);

    @BeforeEach
    void setUpRequestContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("pageNum", "1");
        request.setParameter("pageSize", "10");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("tester", "secret")
        );
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
        SecurityContextHolder.clearContext();
    }

    @Test
    void listWrapsPagedRowsIntoTypedListData() {
        Page<SysRole> roles = new Page<>(1, 10);
        roles.setTotal(5);
        roles.add(role("管理员", "admin"));

        when(roleService.selectList("管理员", "admin", 1)).thenReturn(roles);

        TypedResult<TypedListData<SysRole>> response = controller.list("管理员", "admin", 1);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(5);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getRoleKey()).isEqualTo("admin");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysRole role = role("管理员", "admin");
        Long[] ids = {1L, 2L};

        when(roleService.checkRoleNameUnique(null, "管理员")).thenReturn(true);
        when(roleService.checkRoleKeyUnique(null, "admin")).thenReturn(true);
        when(roleService.insert(role)).thenReturn(true);

        when(roleService.checkRoleNameUnique(1L, "管理员")).thenReturn(true);
        when(roleService.checkRoleKeyUnique(1L, "admin")).thenReturn(true);
        when(roleService.update(role)).thenReturn(false);
        when(roleService.deleteByIds(ids)).thenReturn(true);

        TypedResult<Boolean> add = controller.addSave(role);
        role.setId(1L);
        TypedResult<Boolean> edit = controller.editSave(role);
        TypedResult<Boolean> remove = controller.remove(ids);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("角色新增成功");
        assertThat(add.getData()).isTrue();
        assertThat(role.getCreatedBy()).isEqualTo(99L);

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("角色修改失败");
        assertThat(edit.getData()).isFalse();
        assertThat(role.getUpdatedBy()).isEqualTo(99L);

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("角色删除成功");
        assertThat(remove.getData()).isTrue();
    }

    @Test
    void menuTreeAndUniquenessChecksUseTypedBridgeResponses() {
        Map<String, Object> tree = Map.of(
                "checkedKeys", java.util.List.of(1L, 2L),
                "menus", java.util.List.of(Map.of("id", 1L, "label", "系统管理"))
        );
        when(menuService.roleMenuTreeData(3L)).thenReturn(tree);
        when(roleService.checkRoleNameUnique(3L, "审计员")).thenReturn(true);
        when(roleService.checkRoleKeyUnique(3L, "auditor")).thenReturn(false);

        TypedResult<Map<String, Object>> menuTree = controller.roleMenuTreeData(3L);
        TypedResult<Boolean> nameUnique = controller.checkRoleNameUnique(3L, "审计员");
        TypedResult<Boolean> keyUnique = controller.checkRoleKeyUnique(3L, "auditor");

        assertThat(menuTree.getCode()).isZero();
        assertThat(menuTree.getMsg()).isEmpty();
        assertThat(menuTree.getData()).containsEntry("checkedKeys", java.util.List.of(1L, 2L));

        assertThat(nameUnique.getCode()).isZero();
        assertThat(nameUnique.getData()).isTrue();

        assertThat(keyUnique.getCode()).isZero();
        assertThat(keyUnique.getData()).isFalse();
    }

    @Test
    void addSaveRejectsDuplicateRoleName() {
        SysRole role = role("管理员", "admin");

        when(roleService.checkRoleNameUnique(null, "管理员")).thenReturn(false);

        assertThatThrownBy(() -> controller.addSave(role))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增角色'管理员'失败，角色名称已存在");
    }

    @Test
    void editSaveRejectsDuplicateRoleKey() {
        SysRole role = role("审计员", "auditor");
        role.setId(3L);

        when(roleService.checkRoleNameUnique(3L, "审计员")).thenReturn(true);
        when(roleService.checkRoleKeyUnique(3L, "auditor")).thenReturn(false);

        assertThatThrownBy(() -> controller.editSave(role))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增角色'审计员'失败，权限字符已存在");
    }

    @Test
    void exportReturnsTypedFileNamePayload() {
        Page<SysRole> roles = new Page<>(1, 10);
        roles.setTotal(2);
        roles.add(role("管理员", "admin"));
        when(roleService.selectList("管理员", "admin", 1)).thenReturn(roles);

        try (MockedStatic<ExcelUtils> excelUtils = mockStatic(ExcelUtils.class)) {
            excelUtils.when(() -> ExcelUtils.exportExcelToFile(List.of(roles.get(0)), "角色管理", SysRole.class))
                    .thenReturn("roles.xlsx");

            TypedResult<Map<String, Object>> response = controller.export("管理员", "admin", 1);

            assertThat(response.getCode()).isZero();
            assertThat(response.getMsg()).isEmpty();
            assertThat(response.getData()).containsEntry("fileName", "roles.xlsx");
        }
    }

    private SysRole role(String name, String key) {
        SysRole role = new SysRole();
        role.setRoleName(name);
        role.setRoleKey(key);
        role.setStatus(1);
        return role;
    }

    static class TestableSysRoleController extends SysRoleController {
        TestableSysRoleController(ISysRoleService roleService, ISysMenuService menuService) {
            super(roleService, menuService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }
    }
}
