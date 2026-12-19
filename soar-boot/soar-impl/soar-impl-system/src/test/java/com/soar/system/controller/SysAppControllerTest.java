package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysApp;
import com.soar.system.service.ISysAppService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysAppControllerTest {

    private final ISysAppService sysAppService = mock(ISysAppService.class);
    private final SysAppController controller = new SysAppController(sysAppService);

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
        SysApp query = new SysApp();
        query.setType("web");

        Page<SysApp> apps = new Page<>(1, 10);
        apps.setTotal(2);
        apps.add(app("门户", "web"));
        when(sysAppService.selectList(query)).thenReturn(apps);

        TypedResult<TypedListData<SysApp>> response = controller.list(query);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(2);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getName()).isEqualTo("门户");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysApp app = app("门户", "web");
        Long[] ids = {1L, 2L};
        Long[] missingIds = {9L};

        when(sysAppService.insert(app)).thenReturn(true);
        when(sysAppService.update(app)).thenReturn(false);
        when(sysAppService.deleteByIds(ids)).thenReturn(true);
        when(sysAppService.deleteByIds(missingIds)).thenReturn(false);

        TypedResult<Boolean> add = controller.addSave(app);
        TypedResult<Boolean> edit = controller.editSave(app);
        TypedResult<Boolean> remove = controller.remove(ids);
        TypedResult<Boolean> removeFailure = controller.remove(missingIds);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增应用程序成功");
        assertThat(add.getData()).isTrue();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改应用程序失败");
        assertThat(edit.getData()).isFalse();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除应用程序成功");
        assertThat(remove.getData()).isTrue();

        assertThat(removeFailure.getCode()).isEqualTo(1);
        assertThat(removeFailure.getMsg()).isEqualTo("删除应用程序失败");
        assertThat(removeFailure.getData()).isFalse();
    }

    @Test
    void genkeyUsesTypedBridgeResponse() {
        Map<String, String> keys = Map.of(
                "pubkey", "pub",
                "prikey", "pri"
        );
        when(sysAppService.genkey()).thenReturn(keys);

        TypedResult<Map<String, String>> response = controller.genkey();

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData()).containsEntry("pubkey", "pub");
        assertThat(response.getData()).containsEntry("prikey", "pri");
    }

    private SysApp app(String name, String type) {
        SysApp app = new SysApp();
        app.setName(name);
        app.setType(type);
        app.setAppid("app-1");
        return app;
    }
}
