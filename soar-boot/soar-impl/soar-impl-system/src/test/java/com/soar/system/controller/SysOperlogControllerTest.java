package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysOperLog;
import com.soar.system.service.ExportService;
import com.soar.system.service.ISysMsgService;
import com.soar.system.service.ISysOperLogService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysOperlogControllerTest {

    private final ISysOperLogService operLogService = mock(ISysOperLogService.class);
    private final RecordingExportService exportService = new RecordingExportService();
    private final TestableSysOperlogController controller = new TestableSysOperlogController(operLogService, exportService);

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
        SysOperLog query = new SysOperLog();
        query.setTitle("user");

        Page<SysOperLog> logs = new Page<>(1, 10);
        logs.setTotal(4);
        logs.add(operLog("用户管理", "alice"));
        when(operLogService.selectList(query)).thenReturn(logs);

        TypedResult<TypedListData<SysOperLog>> response = controller.list(query);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(4);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getTitle()).isEqualTo("用户管理");
    }

    @Test
    void removeAndCleanUseTypedBridgeResponses() {
        Integer[] ids = {1, 2};
        when(operLogService.deleteByIds(ids)).thenReturn(2);

        TypedResult<Integer> remove = controller.remove(ids);
        TypedResult<Void> clean = controller.clean();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEmpty();
        assertThat(remove.getData()).isEqualTo(2);

        assertThat(clean.getCode()).isZero();
        assertThat(clean.getMsg()).isEmpty();
        assertThat(clean.getData()).isNull();

        verify(operLogService).clean();
    }

    @Test
    void exportReturnsTypedAsyncPayloadAndPreservesUserContext() {
        SysOperLog query = new SysOperLog();
        query.setTitle("导出");

        TypedResult<java.util.Map<String, Object>> response = controller.exportAsync(query);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEqualTo("成功");
        assertThat(response.getData()).containsEntry("fileName", "working");
        assertThat(response.getData()).containsEntry("workId", "work-123");
        assertThat(exportService.lastReceiver.get()).isEqualTo(99L);
        assertThat(exportService.lastRunner.get()).isNotNull();
    }

    private SysOperLog operLog(String title, String operName) {
        SysOperLog log = new SysOperLog();
        log.setTitle(title);
        log.setOperName(operName);
        return log;
    }

    static class TestableSysOperlogController extends SysOperlogController {
        TestableSysOperlogController(ISysOperLogService operLogService, ExportService exportService) {
            super(operLogService, exportService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }
    }

    static class RecordingExportService extends ExportService {
        private final AtomicReference<Long> lastReceiver = new AtomicReference<>();
        private final AtomicReference<ExportRunner> lastRunner = new AtomicReference<>();

        RecordingExportService() {
            super(mock(ISysMsgService.class));
        }

        @Override
        public String run(Long receiver, ExportRunner runnable) {
            lastReceiver.set(receiver);
            lastRunner.set(runnable);
            return "work-123";
        }
    }
}
