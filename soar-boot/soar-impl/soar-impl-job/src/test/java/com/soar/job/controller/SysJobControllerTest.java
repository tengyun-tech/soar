package com.soar.job.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.job.domain.SysJob;
import com.soar.job.service.SysJobService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysJobControllerTest {

    private final SysJobService jobService = mock(SysJobService.class);

    @Test
    void listRemoveChangeStatusAndRunUseTypedResponses() throws Exception {
        SysJob job = job(1L, "日报同步");
        SysJob stored = job(1L, "日报同步");
        stored.setStatus("0");

        when(jobService.selectJobList(job)).thenReturn(List.of(job));
        when(jobService.deleteJobByIds(new Long[]{1L, 2L})).thenReturn(true);
        when(jobService.selectJobById(1L)).thenReturn(stored);
        when(jobService.changeStatus(stored)).thenReturn(true);
        when(jobService.run(job)).thenReturn(false);

        TestableSysJobController controller = new TestableSysJobController(jobService, 99L, "job-export.xlsx");

        TypedResult<TypedListData<SysJob>> list = controller.list(job);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        SysJob statusUpdate = new SysJob();
        statusUpdate.setId(1L);
        statusUpdate.setStatus("1");
        TypedResult<Boolean> changeStatus = controller.changeStatus(statusUpdate);

        TypedResult<Boolean> run = controller.run(job);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(job);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getData()).isTrue();

        assertThat(changeStatus.getCode()).isZero();
        assertThat(changeStatus.getData()).isTrue();
        assertThat(stored.getStatus()).isEqualTo("1");

        assertThat(run.getCode()).isEqualTo(1);
        assertThat(run.getMsg()).isEqualTo("执行失败");
        assertThat(run.getData()).isFalse();
    }

    @Test
    void addEditCronCheckAndExportUseTypedResponses() throws Exception {
        SysJob job = job(1L, "日报同步");
        when(jobService.insertJob(job)).thenReturn(true);
        when(jobService.updateJob(job)).thenReturn(false);
        when(jobService.checkCronExpressionIsValid("0 0/5 * * * ?")).thenReturn(true);
        when(jobService.selectJobList(job)).thenReturn(List.of(job));

        TestableSysJobController controller = new TestableSysJobController(jobService, 99L, "job-export.xlsx");

        TypedResult<Boolean> add = controller.addSave(job);
        TypedResult<Boolean> edit = controller.editSave(job);

        SysJob cronJob = new SysJob();
        cronJob.setCronExpression("0 0/5 * * * ?");
        TypedResult<Boolean> cronCheck = controller.checkCronExpressionIsValid(cronJob);
        TypedResult<Map<String, Object>> export = controller.export(job);

        assertThat(add.getCode()).isZero();
        assertThat(add.getData()).isTrue();
        assertThat(job.getCreatedBy()).isEqualTo(99L);

        assertThat(edit.getCode()).isZero();
        assertThat(edit.getData()).isFalse();
        assertThat(job.getUpdatedBy()).isEqualTo(99L);

        assertThat(cronCheck.getCode()).isZero();
        assertThat(cronCheck.getData()).isTrue();

        assertThat(export.getCode()).isZero();
        assertThat(export.getData()).containsEntry("fileName", "job-export.xlsx");
    }

    private SysJob job(Long id, String jobName) {
        SysJob job = new SysJob();
        job.setId(id);
        job.setJobName(jobName);
        job.setJobGroup("DEFAULT");
        job.setInvokeTarget("demoTask.execute()");
        job.setCronExpression("0 0/5 * * * ?");
        job.setStatus("0");
        return job;
    }

    static class TestableSysJobController extends SysJobController {
        private final Long userId;
        private final String exportFileName;

        TestableSysJobController(SysJobService jobService, Long userId, String exportFileName) {
            super(jobService);
            this.userId = userId;
            this.exportFileName = exportFileName;
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        protected void startPage() {
        }

        @Override
        protected String exportJobList(List<SysJob> list) {
            return exportFileName;
        }
    }
}
