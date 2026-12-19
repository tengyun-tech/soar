package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysSmsTemplateParams;
import com.soar.system.service.ISysSmsTemplateParamsService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysSmsTemplateParamsControllerTest {

    private final ISysSmsTemplateParamsService sysSmsTemplateParamsService = mock(ISysSmsTemplateParamsService.class);

    @Test
    void listUsesTypedResponses() {
        SysSmsTemplateParams params = params(1L, "tpl-1", "name");
        when(sysSmsTemplateParamsService.selectList("tpl-1", "name", "string")).thenReturn(List.of(params));

        TestableSysSmsTemplateParamsController controller =
                new TestableSysSmsTemplateParamsController(sysSmsTemplateParamsService, 99L, "管理员");

        TypedResult<TypedListData<SysSmsTemplateParams>> list = controller.list("tpl-1", "name", "string");

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(params);
        assertThat(list.getData().getTotal()).isEqualTo(1);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysSmsTemplateParams params = params(1L, "tpl-1", "name");

        when(sysSmsTemplateParamsService.insert(params)).thenReturn(true);
        when(sysSmsTemplateParamsService.update(params)).thenReturn(false);
        when(sysSmsTemplateParamsService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysSmsTemplateParamsController controller =
                new TestableSysSmsTemplateParamsController(sysSmsTemplateParamsService, 99L, "管理员");

        TypedResult<Boolean> add = controller.addSave(params);
        TypedResult<Boolean> edit = controller.editSave(params);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统短信模板参数成功");
        assertThat(add.getData()).isTrue();
        assertThat(params.getCreatedBy()).isEqualTo(99L);
        assertThat(params.getCreateByName()).isEqualTo("管理员");

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统短信模板参数失败");
        assertThat(edit.getData()).isFalse();
        assertThat(params.getUpdatedBy()).isEqualTo(99L);
        assertThat(params.getUpdateByName()).isEqualTo("管理员");

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统短信模板参数成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysSmsTemplateParams params(Long id, String templateId, String paramName) {
        SysSmsTemplateParams params = new SysSmsTemplateParams();
        params.setId(id);
        params.setTemplateId(templateId);
        params.setTemplateParamId("param-1");
        params.setParamName(paramName);
        params.setParamType("string");
        params.setDescription("desc");
        return params;
    }

    static class TestableSysSmsTemplateParamsController extends SysSmsTemplateParamsController {
        private final Long userId;
        private final String name;

        TestableSysSmsTemplateParamsController(
                ISysSmsTemplateParamsService sysSmsTemplateParamsService,
                Long userId,
                String name
        ) {
            super(sysSmsTemplateParamsService);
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
    }
}
