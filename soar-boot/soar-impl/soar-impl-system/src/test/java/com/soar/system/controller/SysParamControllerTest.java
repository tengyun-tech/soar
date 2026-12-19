package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysParam;
import com.soar.system.service.ISysParamService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class SysParamControllerTest {

    private final ISysParamService sysParamService = mock(ISysParamService.class);
    private final SysParamController controller = new SysParamController(sysParamService);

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
        SysParam query = new SysParam();
        query.setCode("sys.theme");

        Page<SysParam> params = new Page<>(1, 10);
        params.setTotal(5);
        params.add(param("系统主题", "sys.theme", "light"));
        when(sysParamService.selectList(query)).thenReturn(params);

        TypedResult<TypedListData<SysParam>> response = controller.list(query);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(5);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getCode()).isEqualTo("sys.theme");
    }

    @Test
    void removeReturnsTypedBooleanPayloads() {
        Long[] ids = {1L, 2L};
        Long[] missingIds = {9L};
        when(sysParamService.deleteByIds(ids)).thenReturn(true);
        when(sysParamService.deleteByIds(missingIds)).thenReturn(false);

        TypedResult<Boolean> success = controller.remove(ids);
        TypedResult<Boolean> failure = controller.remove(missingIds);

        assertThat(success.getCode()).isZero();
        assertThat(success.getMsg()).isEqualTo("删除参数成功");
        assertThat(success.getData()).isTrue();

        assertThat(failure.getCode()).isEqualTo(1);
        assertThat(failure.getMsg()).isEqualTo("删除参数失败");
        assertThat(failure.getData()).isFalse();
    }

    @Test
    void checkKeyUniqueAndGetCodeUseTypedBridgeResponses() {
        SysParam query = new SysParam();
        query.setCode("sys.theme");

        when(sysParamService.checkKeyUnique(query)).thenReturn(true);
        when(sysParamService.selectByCode("sys.theme")).thenReturn("light");

        TypedResult<Boolean> unique = controller.checkKeyUnique(query);
        TypedResult<String> byCode = controller.getcode("sys.theme");

        assertThat(unique.getCode()).isZero();
        assertThat(unique.getMsg()).isEmpty();
        assertThat(unique.getData()).isTrue();

        assertThat(byCode.getCode()).isZero();
        assertThat(byCode.getMsg()).isEmpty();
        assertThat(byCode.getData()).isEqualTo("light");
    }

    @Test
    void addAndEditRejectDuplicateConfigKey() {
        SysParam add = param("系统主题", "sys.theme", "light");
        SysParam edit = param("系统主题", "sys.theme", "dark");
        edit.setId(1L);

        when(sysParamService.checkKeyUnique(add)).thenReturn(false);
        when(sysParamService.checkKeyUnique(edit)).thenReturn(false);

        assertThatThrownBy(() -> controller.addSave(add))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增参数'系统主题'失败，参数键名已存在");

        assertThatThrownBy(() -> controller.editSave(edit))
                .isInstanceOf(BusinessException.class)
                .hasMessage("修改参数'系统主题'失败，参数键名已存在");
    }

    @Test
    void exportReturnsTypedFileNamePayload() {
        SysParam query = new SysParam();
        query.setCode("sys.theme");

        Page<SysParam> params = new Page<>(1, 10);
        params.setTotal(1);
        params.add(param("系统主题", "sys.theme", "light"));
        when(sysParamService.selectList(query)).thenReturn(params);

        try (MockedStatic<ExcelUtils> excelUtils = mockStatic(ExcelUtils.class)) {
            excelUtils.when(() -> ExcelUtils.exportExcelToFile(List.of(params.get(0)), "参数管理", SysParam.class))
                    .thenReturn("params.xlsx");

            TypedResult<Map<String, Object>> response = controller.export(query);

            assertThat(response.getCode()).isZero();
            assertThat(response.getMsg()).isEmpty();
            assertThat(response.getData()).containsEntry("fileName", "params.xlsx");
        }
    }

    private SysParam param(String name, String code, String value) {
        SysParam param = new SysParam();
        param.setName(name);
        param.setCode(code);
        param.setValue(value);
        param.setIsBuiltin(Boolean.TRUE);
        return param;
    }
}
