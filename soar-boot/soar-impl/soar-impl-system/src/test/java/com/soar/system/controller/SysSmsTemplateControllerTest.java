package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysSmsTemplate;
import com.soar.system.service.ISysSmsTemplateService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysSmsTemplateControllerTest {

    private final ISysSmsTemplateService sysSmsTemplateService = mock(ISysSmsTemplateService.class);
    private final TestableSysSmsTemplateController controller = new TestableSysSmsTemplateController(sysSmsTemplateService);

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
    void listAllAndDetailUseTypedBridgeResponses() {
        SysSmsTemplate template = template("TPL001", "注册验证码");
        when(sysSmsTemplateService.selectList("注册", "TPL001", "0")).thenReturn(List.of(template));
        when(sysSmsTemplateService.selectByTemplateId("TPL001")).thenReturn(template);

        TypedResult<List<SysSmsTemplate>> listAll = controller.listAll("注册", "TPL001", "0");
        TypedResult<SysSmsTemplate> detail = controller.detail("TPL001");

        assertThat(listAll.getCode()).isZero();
        assertThat(listAll.getMsg()).isEmpty();
        assertThat(listAll.getData()).hasSize(1);
        assertThat(listAll.getData().get(0).getTemplateId()).isEqualTo("TPL001");

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getMsg()).isEmpty();
        assertThat(detail.getData().getTemplateName()).isEqualTo("注册验证码");
    }

    @Test
    void listWrapsPagedRowsIntoTypedListData() {
        Page<SysSmsTemplate> templates = new Page<>(1, 10);
        templates.setTotal(3);
        templates.add(template("TPL001", "注册验证码"));
        when(sysSmsTemplateService.selectList("注册", "TPL001", "0")).thenReturn(templates);

        TypedResult<TypedListData<SysSmsTemplate>> response = controller.list("注册", "TPL001", "0");

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(3);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getTemplateName()).isEqualTo("注册验证码");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysSmsTemplate template = template("TPL001", "注册验证码");
        Long[] ids = {1L, 2L};

        when(sysSmsTemplateService.insert(template)).thenReturn(true);
        when(sysSmsTemplateService.update(template)).thenReturn(false);
        when(sysSmsTemplateService.deleteByIds(ids)).thenReturn(true);

        TypedResult<Boolean> add = controller.addSave(template);
        TypedResult<Boolean> edit = controller.editSave(template);
        TypedResult<Boolean> remove = controller.remove(ids);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统短信模板成功");
        assertThat(add.getData()).isTrue();
        assertThat(template.getCreatedBy()).isEqualTo(99L);
        assertThat(template.getCreateByName()).isEqualTo("测试用户");

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统短信模板失败");
        assertThat(edit.getData()).isFalse();
        assertThat(template.getUpdatedBy()).isEqualTo(99L);
        assertThat(template.getUpdateByName()).isEqualTo("测试用户");

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统短信模板成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysSmsTemplate template(String templateId, String templateName) {
        SysSmsTemplate template = new SysSmsTemplate();
        template.setTemplateId(templateId);
        template.setTemplateName(templateName);
        template.setTemplateSn(templateId);
        template.setStatus("0");
        return template;
    }

    static class TestableSysSmsTemplateController extends SysSmsTemplateController {
        TestableSysSmsTemplateController(ISysSmsTemplateService sysSmsTemplateService) {
            super(sysSmsTemplateService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }

        @Override
        public String getName() {
            return "测试用户";
        }
    }
}
