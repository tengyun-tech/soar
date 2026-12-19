package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysDiskFolder;
import com.soar.system.service.ISysDiskFolderService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysDiskFolderControllerTest {

    private final ISysDiskFolderService sysDiskFolderService = mock(ISysDiskFolderService.class);

    @Test
    void listUsesTypedResponses() {
        SysDiskFolder folder = folder(1L, 10L, "合同");
        when(sysDiskFolderService.selectList(10L, "合同")).thenReturn(List.of(folder));

        TestableSysDiskFolderController controller = new TestableSysDiskFolderController(sysDiskFolderService, 99L);

        TypedResult<TypedListData<SysDiskFolder>> response = controller.list(10L, "合同");

        assertThat(response.getCode()).isZero();
        assertThat(response.getData().getRows()).containsExactly(folder);
        assertThat(response.getData().getTotal()).isEqualTo(1);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysDiskFolder folder = folder(1L, 10L, "合同");
        when(sysDiskFolderService.insert(folder)).thenReturn(true);
        when(sysDiskFolderService.update(folder)).thenReturn(false);
        when(sysDiskFolderService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysDiskFolderController controller = new TestableSysDiskFolderController(sysDiskFolderService, 99L);

        TypedResult<Boolean> add = controller.addSave(folder);
        TypedResult<Boolean> edit = controller.editSave(folder);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统文件目录成功");
        assertThat(add.getData()).isTrue();
        assertThat(folder.getCreatedBy()).isEqualTo(99L);
        assertThat(folder.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统文件目录失败");
        assertThat(edit.getData()).isFalse();
        assertThat(folder.getUpdatedBy()).isEqualTo(99L);
        assertThat(folder.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统文件目录成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysDiskFolder folder(Long id, Long pid, String name) {
        SysDiskFolder folder = new SysDiskFolder();
        folder.setId(id);
        folder.setPid(pid);
        folder.setName(name);
        return folder;
    }

    static class TestableSysDiskFolderController extends SysDiskFolderController {
        private final Long userId;

        TestableSysDiskFolderController(ISysDiskFolderService sysDiskFolderService, Long userId) {
            super(sysDiskFolderService);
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
