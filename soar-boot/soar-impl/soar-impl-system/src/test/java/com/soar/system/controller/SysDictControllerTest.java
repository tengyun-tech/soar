package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysDict;
import com.soar.system.service.ISysDictService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysDictControllerTest {

    private final ISysDictService sysDictService = mock(ISysDictService.class);
    private final TestableSysDictController controller = new TestableSysDictController(sysDictService);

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
    void listWrapsPagedRowsIntoTypedListDataAndSupportsNameFallback() {
        Page<SysDict> dicts = new Page<>(1, 10);
        dicts.setTotal(6);
        dicts.add(dict("sys_theme", "系统主题"));

        when(sysDictService.selectList("sys_theme", "", 1)).thenReturn(dicts);

        TypedResult<TypedListData<SysDict>> response = controller.list(null, "sys_theme", 1);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(6);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getDictCode()).isEqualTo("sys_theme");
    }

    @Test
    void byIdAndByCodeUseTypedBridgeResponses() {
        SysDict detail = dict("sys_theme", "系统主题");
        when(sysDictService.selectById(1L)).thenReturn(detail);
        when(sysDictService.selectByCode("sys_theme")).thenReturn(detail);

        TypedResult<SysDict> byId = controller.byid(1L);
        TypedResult<SysDict> byCode = controller.getDictByCode("sys_theme");

        assertThat(byId.getCode()).isZero();
        assertThat(byId.getMsg()).isEmpty();
        assertThat(byId.getData().getDictName()).isEqualTo("系统主题");

        assertThat(byCode.getCode()).isZero();
        assertThat(byCode.getMsg()).isEmpty();
        assertThat(byCode.getData().getDictCode()).isEqualTo("sys_theme");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysDict dict = dict("sys_theme", "系统主题");
        Long[] ids = {1L, 2L};
        Long[] missingIds = {9L};

        when(sysDictService.insert(dict)).thenReturn(true);
        when(sysDictService.update(dict)).thenReturn(false);
        when(sysDictService.deleteByIds(ids)).thenReturn(true);
        when(sysDictService.deleteByIds(missingIds)).thenReturn(false);

        TypedResult<Boolean> add = controller.addSave(dict);
        TypedResult<Boolean> edit = controller.editSave(dict);
        TypedResult<Boolean> remove = controller.remove(ids);
        TypedResult<Boolean> removeFailure = controller.remove(missingIds);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增字典分类成功");
        assertThat(add.getData()).isTrue();
        assertThat(dict.getCreatedBy()).isEqualTo(99L);
        assertThat(dict.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改字典分类失败");
        assertThat(edit.getData()).isFalse();
        assertThat(dict.getUpdatedBy()).isEqualTo(99L);
        assertThat(dict.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除字典分类成功");
        assertThat(remove.getData()).isTrue();

        assertThat(removeFailure.getCode()).isEqualTo(1);
        assertThat(removeFailure.getMsg()).isEqualTo("删除字典分类失败");
        assertThat(removeFailure.getData()).isFalse();
    }

    private SysDict dict(String code, String name) {
        SysDict dict = new SysDict();
        dict.setDictCode(code);
        dict.setDictName(name);
        dict.setStatus(1);
        return dict;
    }

    static class TestableSysDictController extends SysDictController {
        TestableSysDictController(ISysDictService sysDictService) {
            super(sysDictService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }
    }
}
