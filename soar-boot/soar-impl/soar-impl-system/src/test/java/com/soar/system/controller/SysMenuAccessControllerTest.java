package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysMenuAccess;
import com.soar.system.service.ISysMenuAccessService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysMenuAccessControllerTest {

    private final ISysMenuAccessService sysMenuAccessService = mock(ISysMenuAccessService.class);
    private final TestableSysMenuAccessController controller = new TestableSysMenuAccessController(sysMenuAccessService);

    @BeforeEach
    void setUpRequestContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setParameter("pageNum", "1");
        request.setParameter("pageSize", "10");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void listWrapsPagedRowsIntoTypedListData() {
        Page<SysMenuAccess> accesses = new Page<>(1, 10);
        accesses.setTotal(4);
        accesses.add(access(99L, 7L, "工作台"));
        when(sysMenuAccessService.selectList(99L, 7L)).thenReturn(accesses);

        TypedResult<TypedListData<SysMenuAccess>> response = controller.list(99L, 7L);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(4);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getMenuName()).isEqualTo("工作台");
    }

    @Test
    void byIdAndFrequentlyUseTypedBridgeResponses() {
        SysMenuAccess detail = access(99L, 7L, "工作台");
        List<SysMenuAccess> frequent = List.of(access(99L, 8L, "报表中心"));

        when(sysMenuAccessService.selectById(1L)).thenReturn(detail);
        when(sysMenuAccessService.frequently(99L)).thenReturn(frequent);

        TypedResult<SysMenuAccess> byId = controller.byid(1L);
        TypedResult<List<SysMenuAccess>> frequentResponse = controller.frequently();

        assertThat(byId.getCode()).isZero();
        assertThat(byId.getMsg()).isEmpty();
        assertThat(byId.getData().getMenuId()).isEqualTo(7L);

        assertThat(frequentResponse.getCode()).isZero();
        assertThat(frequentResponse.getMsg()).isEmpty();
        assertThat(frequentResponse.getData()).hasSize(1);
        assertThat(frequentResponse.getData().get(0).getMenuName()).isEqualTo("报表中心");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysMenuAccess access = access(12L, 7L, "工作台");
        Long[] ids = {1L, 2L};
        Long[] missingIds = {9L};

        when(sysMenuAccessService.insert(access)).thenReturn(true);
        when(sysMenuAccessService.update(access)).thenReturn(false);
        when(sysMenuAccessService.deleteByIds(ids)).thenReturn(true);
        when(sysMenuAccessService.deleteByIds(missingIds)).thenReturn(false);

        TypedResult<Boolean> add = controller.addSave(access);
        TypedResult<Boolean> edit = controller.editSave(access);
        TypedResult<Boolean> remove = controller.remove(ids);
        TypedResult<Boolean> removeFailure = controller.remove(missingIds);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增菜单访问成功");
        assertThat(add.getData()).isTrue();
        assertThat(access.getCreatedBy()).isEqualTo(99L);
        assertThat(access.getCreatedAt()).isNotNull();
        assertThat(access.getUserId()).isEqualTo(99L);

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改菜单访问失败");
        assertThat(edit.getData()).isFalse();
        assertThat(access.getUpdatedBy()).isEqualTo(99L);
        assertThat(access.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除菜单访问成功");
        assertThat(remove.getData()).isTrue();

        assertThat(removeFailure.getCode()).isEqualTo(1);
        assertThat(removeFailure.getMsg()).isEqualTo("删除菜单访问失败");
        assertThat(removeFailure.getData()).isFalse();
    }

    private SysMenuAccess access(Long userId, Long menuId, String menuName) {
        SysMenuAccess access = new SysMenuAccess();
        access.setUserId(userId);
        access.setUserName("alice");
        access.setMenuId(menuId);
        access.setMenuName(menuName);
        access.setQuantity(3L);
        return access;
    }

    static class TestableSysMenuAccessController extends SysMenuAccessController {
        TestableSysMenuAccessController(ISysMenuAccessService sysMenuAccessService) {
            super(sysMenuAccessService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }

    }
}
