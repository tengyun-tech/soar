package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysDiskFile;
import com.soar.system.service.ISysDiskFileService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysDiskFileControllerTest {

    private final ISysDiskFileService sysDiskFileService = mock(ISysDiskFileService.class);

    @Test
    void listUsesTypedResponses() {
        SysDiskFile file = file(1L, 10L, "disk", "合同.pdf");
        when(sysDiskFileService.selectList(10L, "disk", "合同", "contract.pdf", "pdf")).thenReturn(List.of(file));

        TestableSysDiskFileController controller = new TestableSysDiskFileController(sysDiskFileService, 99L);

        TypedResult<TypedListData<SysDiskFile>> response = controller.list(10L, "disk", "合同", "contract.pdf", "pdf");

        assertThat(response.getCode()).isZero();
        assertThat(response.getData().getRows()).containsExactly(file);
        assertThat(response.getData().getTotal()).isEqualTo(1);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysDiskFile file = file(1L, 10L, "disk", "合同.pdf");
        when(sysDiskFileService.insert(file)).thenReturn(true);
        when(sysDiskFileService.update(file)).thenReturn(false);
        when(sysDiskFileService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysDiskFileController controller = new TestableSysDiskFileController(sysDiskFileService, 99L);

        TypedResult<Boolean> add = controller.addSave(file);
        TypedResult<Boolean> edit = controller.editSave(file);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统文件成功");
        assertThat(add.getData()).isTrue();
        assertThat(file.getCreatedBy()).isEqualTo(99L);
        assertThat(file.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统文件失败");
        assertThat(edit.getData()).isFalse();
        assertThat(file.getUpdatedBy()).isEqualTo(99L);
        assertThat(file.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统文件成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysDiskFile file(Long id, Long folder, String cate, String title) {
        SysDiskFile file = new SysDiskFile();
        file.setId(id);
        file.setFolder(folder);
        file.setCate(cate);
        file.setTitle(title);
        file.setFileName("contract.pdf");
        file.setSuffix("pdf");
        return file;
    }

    static class TestableSysDiskFileController extends SysDiskFileController {
        private final Long userId;

        TestableSysDiskFileController(ISysDiskFileService sysDiskFileService, Long userId) {
            super(sysDiskFileService);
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
}
