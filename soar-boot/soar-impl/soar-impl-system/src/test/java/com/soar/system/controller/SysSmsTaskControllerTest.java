package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysSmsTask;
import com.soar.system.service.ISysSmsTaskService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysSmsTaskControllerTest {

    private final ISysSmsTaskService sysSmsTaskService = mock(ISysSmsTaskService.class);

    @Test
    void listAndDetailUseTypedResponses() {
        SysSmsTask task = task(1L, "营销短信");
        when(sysSmsTaskService.selectList("营销", "WAITING")).thenReturn(List.of(task));
        when(sysSmsTaskService.selectById(1L)).thenReturn(task);

        TestableSysSmsTaskController controller = new TestableSysSmsTaskController(sysSmsTaskService, 99L, "管理员");

        TypedResult<TypedListData<SysSmsTask>> list = controller.list("营销", "WAITING");
        TypedResult<SysSmsTask> detail = controller.detail(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(task);
        assertThat(list.getData().getTotal()).isEqualTo(1);
        assertThat(list.getData().getRows().get(0).getRecipientPhone()).isEqualTo("138****8000");

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(task);
        assertThat(detail.getData().getRecipientPhone()).isEqualTo("138****8000");
    }

    @Test
    void addEditExecAndRemoveUseTypedResponses() {
        SysSmsTask task = task(1L, "营销短信");

        when(sysSmsTaskService.insert(task)).thenReturn(true);
        when(sysSmsTaskService.update(task)).thenReturn(false);
        when(sysSmsTaskService.execById(1L)).thenReturn(true);
        when(sysSmsTaskService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysSmsTaskController controller = new TestableSysSmsTaskController(sysSmsTaskService, 99L, "管理员");

        TypedResult<Boolean> add = controller.addSave(task);
        TypedResult<Boolean> edit = controller.editSave(task);
        TypedResult<Boolean> exec = controller.taskExec(1L);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增短信任务成功");
        assertThat(add.getData()).isTrue();
        assertThat(task.getCreatedBy()).isEqualTo(99L);
        assertThat(task.getCreateByName()).isEqualTo("管理员");

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改短信任务失败");
        assertThat(edit.getData()).isFalse();
        assertThat(task.getUpdatedBy()).isEqualTo(99L);
        assertThat(task.getUpdateByName()).isEqualTo("管理员");

        assertThat(exec.getCode()).isZero();
        assertThat(exec.getMsg()).isEqualTo("执行短信任务成功！");
        assertThat(exec.getData()).isTrue();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除短信任务成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysSmsTask task(Long id, String taskName) {
        SysSmsTask task = new SysSmsTask();
        task.setId(id);
        task.setTaskId("job-1");
        task.setTaskName(taskName);
        task.setTemplateId("tpl-1");
        task.setStatus("WAITING");
        task.setRecipientPhone("13800138000");
        return task;
    }

    static class TestableSysSmsTaskController extends SysSmsTaskController {
        private final Long userId;
        private final String name;

        TestableSysSmsTaskController(ISysSmsTaskService sysSmsTaskService, Long userId, String name) {
            super(sysSmsTaskService);
            this.userId = userId;
            this.name = name;
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        protected void startPage() {
        }
    }
}
