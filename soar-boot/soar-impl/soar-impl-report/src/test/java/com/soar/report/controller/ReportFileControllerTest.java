package com.soar.report.controller;

import com.bstek.ureport.provider.report.file.FileReportProvider;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.report.domain.ReportFile;
import com.soar.report.service.IReportFileService;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportFileControllerTest {

    private final IReportFileService reportFileService = mock(IReportFileService.class);

    @Test
    void listAddEditAndRemoveUseTypedResponses() throws Exception {
        ReportFile reportFile = reportFile(1L, "file:test.ureport.xml");
        when(reportFileService.selectList(reportFile)).thenReturn(List.of(reportFile));
        when(reportFileService.insert(reportFile)).thenReturn(true);
        when(reportFileService.update(reportFile)).thenReturn(false);
        when(reportFileService.batchDelete(new Long[]{1L, 2L})).thenReturn(true);

        ReportFileController controller = new TestableReportFileController(
                reportFileService,
                new TestFileReportProvider(),
                99L
        );

        TypedResult<TypedListData<ReportFile>> list = controller.list(reportFile);
        TypedResult<Boolean> add = controller.addSave(reportFile);
        TypedResult<Boolean> edit = controller.editSave(reportFile);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(reportFile);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增报表成功");
        assertThat(add.getData()).isTrue();

        assertThat(edit.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(edit.getMsg()).isEqualTo("修改报表失败");
        assertThat(edit.getData()).isFalse();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除报表成功");
        assertThat(remove.getData()).isTrue();
    }

    @Test
    void addEditAndSyncCoverExceptionDisabledAndImportFlow() throws Exception {
        ReportFile reportFile = reportFile(1L, "file:test.ureport.xml");
        when(reportFileService.insert(reportFile)).thenThrow(new IllegalStateException("写入失败"));
        when(reportFileService.update(reportFile)).thenThrow(new IllegalArgumentException("更新失败"));
        when(reportFileService.selectByName("file:monthly.ureport.xml")).thenReturn(null);

        TestFileReportProvider disabledProvider = new TestFileReportProvider();
        disabledProvider.disabled = true;
        ReportFileController disabledController = new TestableReportFileController(reportFileService, disabledProvider, 99L);

        TypedResult<Boolean> addFailure = disabledController.addSave(reportFile);
        TypedResult<Boolean> editFailure = disabledController.editSave(reportFile);
        TypedResult<Integer> disabledSync = disabledController.sync();

        TestFileReportProvider enabledProvider = new TestFileReportProvider();
        enabledProvider.reportFiles = List.of(
                new com.bstek.ureport.provider.report.ReportFile("monthly.ureport.xml", new Date(1_000L)),
                new com.bstek.ureport.provider.report.ReportFile("existing.ureport.xml", new Date(2_000L))
        );
        when(reportFileService.selectByName("file:existing.ureport.xml")).thenReturn(reportFile(2L, "file:existing.ureport.xml"));

        ReportFileController enabledController = new TestableReportFileController(reportFileService, enabledProvider, 99L);
        TypedResult<Integer> sync = enabledController.sync();

        assertThat(addFailure.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(addFailure.getMsg()).isEqualTo("写入失败");
        assertThat(addFailure.getData()).isNull();

        assertThat(editFailure.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(editFailure.getMsg()).isEqualTo("更新失败");
        assertThat(editFailure.getData()).isNull();

        assertThat(disabledSync.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(disabledSync.getMsg()).isEqualTo("文件存储系统未启用");
        assertThat(disabledSync.getData()).isNull();

        assertThat(sync.getCode()).isZero();
        assertThat(sync.getMsg()).isEqualTo("共更新【1】条记录");
        assertThat(sync.getData()).isEqualTo(1);
        verify(reportFileService).insertNoContent(org.mockito.ArgumentMatchers.argThat(file ->
                "monthly".equals(file.getCode())
                        && "file:monthly.ureport.xml".equals(file.getName())
                        && "1".equals(file.getType())
                        && Long.valueOf(99L).equals(file.getCreatedBy())
                        && Long.valueOf(99L).equals(file.getUpdatedBy())
        ));
    }

    private ReportFile reportFile(Long id, String name) {
        ReportFile reportFile = new ReportFile();
        reportFile.setId(id);
        reportFile.setCode("demo");
        reportFile.setName(name);
        reportFile.setType("1");
        return reportFile;
    }

    static class TestableReportFileController extends ReportFileController {
        private final Long userId;

        TestableReportFileController(IReportFileService reportFileService, FileReportProvider fileReportProvider, Long userId) {
            super(reportFileService, fileReportProvider);
            this.userId = userId;
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        protected void startPage() {
        }
    }

    static class TestFileReportProvider extends FileReportProvider {
        private boolean disabled;
        private List<com.bstek.ureport.provider.report.ReportFile> reportFiles = List.of();

        @Override
        public boolean disabled() {
            return disabled;
        }

        @Override
        public List<com.bstek.ureport.provider.report.ReportFile> getReportFiles() {
            return reportFiles;
        }

        @Override
        public String getPrefix() {
            return "file:";
        }
    }
}
