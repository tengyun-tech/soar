package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysSmsRecords;
import com.soar.system.service.ISysSmsRecordsService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysSmsRecordsControllerTest {

    private final ISysSmsRecordsService sysSmsRecordsService = mock(ISysSmsRecordsService.class);

    @Test
    void listAndDetailUseTypedResponses() {
        SysSmsRecords record = record(1L, "tpl-1", "13800138000");
        when(sysSmsRecordsService.selectList("tpl-1", "13800138000", "SUCCESS")).thenReturn(List.of(record));
        when(sysSmsRecordsService.selectById(1L)).thenReturn(record);

        TestableSysSmsRecordsController controller = new TestableSysSmsRecordsController(sysSmsRecordsService, 99L, "测试员");

        TypedResult<TypedListData<SysSmsRecords>> list = controller.list("tpl-1", "13800138000", "SUCCESS");
        TypedResult<SysSmsRecords> detail = controller.byid(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(record);
        assertThat(list.getData().getTotal()).isEqualTo(1);
        assertThat(list.getData().getRows().get(0).getRecipientPhone()).isEqualTo("138****8000");

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(record);
        assertThat(detail.getData().getRecipientPhone()).isEqualTo("138****8000");
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysSmsRecords record = record(1L, "tpl-1", "13800138000");
        when(sysSmsRecordsService.insert(record)).thenReturn(true);
        when(sysSmsRecordsService.update(record)).thenReturn(false);
        when(sysSmsRecordsService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysSmsRecordsController controller = new TestableSysSmsRecordsController(sysSmsRecordsService, 99L, "测试员");

        TypedResult<Boolean> add = controller.addSave(record);
        TypedResult<Boolean> edit = controller.editSave(record);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统短信记录成功");
        assertThat(add.getData()).isTrue();
        assertThat(record.getCreatedBy()).isEqualTo(99L);
        assertThat(record.getCreateByName()).isEqualTo("测试员");

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统短信记录失败");
        assertThat(edit.getData()).isFalse();
        assertThat(record.getUpdatedBy()).isEqualTo(99L);
        assertThat(record.getUpdateByName()).isEqualTo("测试员");

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统短信记录成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysSmsRecords record(Long id, String templateId, String phone) {
        SysSmsRecords record = new SysSmsRecords();
        record.setId(id);
        record.setTemplateId(templateId);
        record.setRecipientPhone(phone);
        record.setStatus("SUCCESS");
        return record;
    }

    static class TestableSysSmsRecordsController extends SysSmsRecordsController {
        private final Long userId;
        private final String name;

        TestableSysSmsRecordsController(ISysSmsRecordsService sysSmsRecordsService, Long userId, String name) {
            super(sysSmsRecordsService);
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
