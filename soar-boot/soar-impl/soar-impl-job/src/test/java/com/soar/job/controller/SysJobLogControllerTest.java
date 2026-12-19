package com.soar.job.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.job.domain.SysJobLog;
import com.soar.job.service.SysJobLogService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysJobLogControllerTest {

    private final SysJobLogService jobLogService = mock(SysJobLogService.class);

    @Test
    void listRemoveCleanAndExportUseTypedResponses() {
        SysJobLog jobLog = jobLog(1L, "日报同步");
        when(jobLogService.selectJobLogList(jobLog)).thenReturn(List.of(jobLog));
        when(jobLogService.deleteJobLogByIds(new Long[]{1L, 2L})).thenReturn(true);
        when(jobLogService.cleanJobLog()).thenReturn(false);

        TestableSysJobLogController controller = new TestableSysJobLogController(jobLogService, "job-log-export.xlsx");

        TypedResult<TypedListData<SysJobLog>> list = controller.list(jobLog);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});
        TypedResult<Boolean> clean = controller.clean();
        TypedResult<Map<String, Object>> export = controller.export(jobLog);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(jobLog);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getData()).isTrue();

        assertThat(clean.getCode()).isZero();
        assertThat(clean.getData()).isFalse();

        assertThat(export.getCode()).isZero();
        assertThat(export.getData()).containsEntry("fileName", "job-log-export.xlsx");
    }

    private SysJobLog jobLog(Long id, String jobName) {
        SysJobLog jobLog = new SysJobLog();
        jobLog.setId(id);
        jobLog.setJobName(jobName);
        jobLog.setJobGroup("DEFAULT");
        jobLog.setInvokeTarget("demoTask.execute()");
        jobLog.setJobMessage("ok");
        jobLog.setStatus("0");
        return jobLog;
    }

    static class TestableSysJobLogController extends SysJobLogController {
        private final String exportFileName;

        TestableSysJobLogController(SysJobLogService jobLogService, String exportFileName) {
            super(jobLogService);
            this.exportFileName = exportFileName;
        }

        @Override
        protected void startPage() {
        }

        @Override
        protected String exportJobLogList(List<SysJobLog> list) {
            return exportFileName;
        }
    }
}
