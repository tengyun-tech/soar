package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.system.domain.SysLoginLog;
import com.soar.system.service.ISysLoginLogService;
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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysLoginLogControllerTest {

    private final ISysLoginLogService loginLogService = mock(ISysLoginLogService.class);
    private final SysLoginLogController controller = new SysLoginLogController(loginLogService);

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
        Page<SysLoginLog> logs = new Page<>(1, 10);
        logs.setTotal(3);
        logs.add(loginLog("alice", "0", "127.0.0.1"));

        when(loginLogService.selectList("127.0.0.1", "alice", "0")).thenReturn(logs);

        TypedResult<TypedListData<SysLoginLog>> response = controller.list("127.0.0.1", "alice", "0");

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(3);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getUserName()).isEqualTo("alice");
    }

    @Test
    void removeAndCleanUseTypedBridgeResponses() {
        Long[] ids = {1L, 2L};
        when(loginLogService.deleteByIds(ids)).thenReturn(2);

        TypedResult<Integer> remove = controller.remove(ids);
        TypedResult<Void> clean = controller.clean();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEmpty();
        assertThat(remove.getData()).isEqualTo(2);

        assertThat(clean.getCode()).isZero();
        assertThat(clean.getMsg()).isEmpty();
        assertThat(clean.getData()).isNull();

        verify(loginLogService).clean();
    }

    @Test
    void exportReturnsTypedFileNamePayload() {
        Page<SysLoginLog> logs = new Page<>(1, 10);
        logs.setTotal(1);
        logs.add(loginLog("alice", "0", "127.0.0.1"));

        when(loginLogService.selectList("127.0.0.1", "alice", "0")).thenReturn(logs);

        try (MockedStatic<ExcelUtils> excelUtils = mockStatic(ExcelUtils.class)) {
            excelUtils.when(() -> ExcelUtils.exportExcelToFile(List.of(logs.get(0)), "登录日志", SysLoginLog.class))
                    .thenReturn("login-log.xlsx");

            TypedResult<Map<String, Object>> response = controller.export("127.0.0.1", "alice", "0");

            assertThat(response.getCode()).isZero();
            assertThat(response.getMsg()).isEmpty();
            assertThat(response.getData()).containsEntry("fileName", "login-log.xlsx");
        }
    }

    private SysLoginLog loginLog(String userName, String status, String ipaddr) {
        SysLoginLog log = new SysLoginLog();
        log.setUserName(userName);
        log.setStatus(status);
        log.setIpaddr(ipaddr);
        return log;
    }
}
