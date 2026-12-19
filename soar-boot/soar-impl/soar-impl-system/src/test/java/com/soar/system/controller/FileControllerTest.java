package com.soar.system.controller;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.core.config.ProjectConfig;
import com.soar.system.domain.SysDiskFile;
import com.soar.system.service.ISysDiskFileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileControllerTest {

    private final ISysDiskFileService sysDiskFileService = mock(ISysDiskFileService.class);

    @Test
    void uploadFileUsesTypedResponseForSuccessAndFailure() throws Exception {
        SysDiskFile diskFile = new SysDiskFile();
        diskFile.setId(7L);
        diskFile.setTitle("avatar.png");
        diskFile.setUrl("/tmp/avatar.png");
        diskFile.setFileName("avatar.png");
        diskFile.setLength(123L);

        when(sysDiskFileService.saveTmp(eq(99L), any(MockMultipartFile.class))).thenReturn(diskFile);

        TestableFileController controller = new TestableFileController(sysDiskFileService, 99L);
        MockMultipartFile file = new MockMultipartFile("file", "avatar.png", "image/png", new byte[]{1, 2, 3});

        TypedResult<Map<String, Object>> success = controller.uploadFile(file);

        doThrow(new IOException("磁盘已满")).when(sysDiskFileService).saveTmp(eq(99L), any(MockMultipartFile.class));
        TypedResult<Map<String, Object>> failure = controller.uploadFile(file);

        assertThat(success.getCode()).isZero();
        assertThat(success.getData()).containsEntry("title", "avatar.png");
        assertThat(success.getData()).containsEntry("url", "/tmp/avatar.png");
        assertThat(success.getData()).containsEntry("fid", 7L);
        assertThat(success.getData()).containsEntry("fname", "avatar.png");
        assertThat(success.getData()).containsEntry("size", 123L);

        assertThat(failure.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(failure.getMsg()).isEqualTo("磁盘已满");
        assertThat(failure.getData()).isNull();
    }

    @Test
    void fileDeleteUsesTypedResponseForSuccessAndFailure(@TempDir Path tempDir) throws Exception {
        ProjectConfig projectConfig = new ProjectConfig();
        projectConfig.setProfile(tempDir.toString());
        Files.createDirectories(tempDir.resolve("tmp"));
        Files.writeString(tempDir.resolve("tmp/demo.txt"), "hello");

        TestableFileController controller = new TestableFileController(sysDiskFileService, 99L);

        TypedResult<String> success = controller.fileDelete("tmp/demo.txt");
        TypedResult<String> failure = controller.fileDelete("");

        assertThat(success.getCode()).isZero();
        assertThat(success.getData()).isEqualTo("删除成功");
        assertThat(Files.exists(tempDir.resolve("tmp/demo.txt"))).isFalse();

        assertThat(failure.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(failure.getMsg()).isEqualTo("删除失败");
        assertThat(failure.getData()).isNull();

        verify(sysDiskFileService).deleteByFileName("tmp/demo.txt");
        verify(sysDiskFileService).deleteByFileName("");
    }

    static class TestableFileController extends FileController {
        private final Long userId;

        TestableFileController(ISysDiskFileService sysDiskFileService, Long userId) {
            super(sysDiskFileService);
            this.userId = userId;
        }

        @Override
        public Long getUserId() {
            return userId;
        }
    }
}
