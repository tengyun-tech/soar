package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysOrg;
import com.soar.system.service.ISysOrgService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysOrgControllerTest {

    private final ISysOrgService sysOrgService = mock(ISysOrgService.class);
    private final TestableSysOrgController controller = new TestableSysOrgController(sysOrgService);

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
    void listWrapsPagedRowsIntoTypedListDataAndSupportsNameFallback() {
        Page<SysOrg> orgs = new Page<>(1, 10);
        orgs.setTotal(4);
        orgs.add(org("1001", "研发中心"));

        when(sysOrgService.selectList("1001", "", 1L, 2, 1)).thenReturn(orgs);

        TypedResult<TypedListData<SysOrg>> response = controller.list(null, "1001", 1L, 2, 1);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(4);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getOrgCode()).isEqualTo("1001");
    }

    @Test
    void byIdUsesTypedBridgeResponse() {
        SysOrg detail = org("1001", "研发中心");
        when(sysOrgService.selectById(1L)).thenReturn(detail);

        TypedResult<SysOrg> response = controller.byid(1L);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getOrgName()).isEqualTo("研发中心");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysOrg org = org("1001", "研发中心");
        Long[] ids = {1L, 2L};
        Long[] missingIds = {9L};

        when(sysOrgService.insert(org)).thenReturn(true);
        when(sysOrgService.update(org)).thenReturn(false);
        when(sysOrgService.deleteByIds(ids)).thenReturn(true);
        when(sysOrgService.deleteByIds(missingIds)).thenReturn(false);

        TypedResult<Boolean> add = controller.addSave(org);
        TypedResult<Boolean> edit = controller.editSave(org);
        TypedResult<Boolean> remove = controller.remove(ids);
        TypedResult<Boolean> removeFailure = controller.remove(missingIds);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统机构成功");
        assertThat(add.getData()).isTrue();
        assertThat(org.getCreatedBy()).isEqualTo(99L);
        assertThat(org.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统机构失败");
        assertThat(edit.getData()).isFalse();
        assertThat(org.getUpdatedBy()).isEqualTo(99L);
        assertThat(org.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统机构成功");
        assertThat(remove.getData()).isTrue();

        assertThat(removeFailure.getCode()).isEqualTo(1);
        assertThat(removeFailure.getMsg()).isEqualTo("删除系统机构失败");
        assertThat(removeFailure.getData()).isFalse();
    }

    private SysOrg org(String code, String name) {
        SysOrg org = new SysOrg();
        org.setOrgCode(code);
        org.setOrgName(name);
        org.setParentId(1L);
        org.setLevel(2);
        org.setStatus(1);
        return org;
    }

    static class TestableSysOrgController extends SysOrgController {
        TestableSysOrgController(ISysOrgService sysOrgService) {
            super(sysOrgService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }
    }
}
