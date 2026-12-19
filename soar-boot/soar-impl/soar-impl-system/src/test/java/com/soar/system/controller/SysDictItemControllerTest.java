package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysDictItem;
import com.soar.system.service.ISysDictItemService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysDictItemControllerTest {

    private final ISysDictItemService sysDictItemService = mock(ISysDictItemService.class);
    private final TestableSysDictItemController controller = new TestableSysDictItemController(sysDictItemService);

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
    void listWrapsPagedRowsIntoTypedListDataAndSupportsFallbackRules() {
        Page<SysDictItem> items = new Page<>(1, 10);
        items.setTotal(8);
        items.add(item(5L, "primary", "主色"));

        when(sysDictItemService.selectList(5L, "primary", "", "0", 1)).thenReturn(items);

        TypedResult<TypedListData<SysDictItem>> response = controller.list(5L, null, "primary", "0", 1);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData().getTotal()).isEqualTo(8);
        assertThat(response.getData().getRows()).hasSize(1);
        assertThat(response.getData().getRows().get(0).getItemCode()).isEqualTo("primary");
    }

    @Test
    void listUsesNegativeDictIdWhenMissingAndByIdUsesTypedBridgeResponse() {
        Page<SysDictItem> items = new Page<>(1, 10);
        items.add(item(-1L, "fallback", "兜底"));
        SysDictItem detail = item(3L, "secondary", "辅色");

        when(sysDictItemService.selectList(-1L, null, null, null, null)).thenReturn(items);
        when(sysDictItemService.selectById(3L)).thenReturn(detail);

        TypedResult<TypedListData<SysDictItem>> listResponse = controller.list(null, null, null, null, null);
        TypedResult<SysDictItem> byId = controller.byid(3L);

        assertThat(listResponse.getCode()).isZero();
        assertThat(listResponse.getData().getRows()).hasSize(1);
        assertThat(listResponse.getData().getRows().get(0).getDictId()).isEqualTo(-1L);

        assertThat(byId.getCode()).isZero();
        assertThat(byId.getMsg()).isEmpty();
        assertThat(byId.getData().getItemName()).isEqualTo("辅色");
    }

    @Test
    void addEditAndRemoveReturnTypedBooleanPayloads() {
        SysDictItem item = item(5L, "primary", "主色");
        Long[] ids = {1L, 2L};
        Long[] missingIds = {9L};

        when(sysDictItemService.insert(item)).thenReturn(true);
        when(sysDictItemService.update(item)).thenReturn(false);
        when(sysDictItemService.deleteByIds(ids)).thenReturn(true);
        when(sysDictItemService.deleteByIds(missingIds)).thenReturn(false);

        TypedResult<Boolean> add = controller.addSave(item);
        TypedResult<Boolean> edit = controller.editSave(item);
        TypedResult<Boolean> remove = controller.remove(ids);
        TypedResult<Boolean> removeFailure = controller.remove(missingIds);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增字典明细成功");
        assertThat(add.getData()).isTrue();
        assertThat(item.getCreatedBy()).isEqualTo(99L);
        assertThat(item.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改字典明细失败");
        assertThat(edit.getData()).isFalse();
        assertThat(item.getUpdatedBy()).isEqualTo(99L);
        assertThat(item.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除字典明细成功");
        assertThat(remove.getData()).isTrue();

        assertThat(removeFailure.getCode()).isEqualTo(1);
        assertThat(removeFailure.getMsg()).isEqualTo("删除字典明细失败");
        assertThat(removeFailure.getData()).isFalse();
    }

    private SysDictItem item(Long dictId, String code, String name) {
        SysDictItem item = new SysDictItem();
        item.setDictId(dictId);
        item.setItemCode(code);
        item.setItemName(name);
        item.setParentId(0L);
        item.setStatus(1);
        return item;
    }

    static class TestableSysDictItemController extends SysDictItemController {
        TestableSysDictItemController(ISysDictItemService sysDictItemService) {
            super(sysDictItemService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }
    }
}
