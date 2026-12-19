package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysArea;
import com.soar.system.service.ISysAreaService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysAreaControllerTest {

    private final ISysAreaService sysAreaService = mock(ISysAreaService.class);

    @Test
    void listAndByidUseTypedResponses() {
        SysArea area = area(1, 110000, "北京");
        when(sysAreaService.selectList(110000, "北京", 1, "0", "中国", 0)).thenReturn(List.of(area));
        when(sysAreaService.selectById(1)).thenReturn(area);

        TestableSysAreaController controller = new TestableSysAreaController(sysAreaService, 99L);

        TypedResult<TypedListData<SysArea>> list = controller.list(110000, "北京", 1, "0", "中国", 0);
        TypedResult<SysArea> detail = controller.byid(1);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(area);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(area);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysArea area = area(1, 110000, "北京");
        when(sysAreaService.insert(area)).thenReturn(true);
        when(sysAreaService.update(area)).thenReturn(false);
        when(sysAreaService.deleteByIds(new Integer[]{1, 2})).thenReturn(true);

        TestableSysAreaController controller = new TestableSysAreaController(sysAreaService, 99L);

        TypedResult<Boolean> add = controller.addSave(area);
        TypedResult<Boolean> edit = controller.editSave(area);
        TypedResult<Boolean> remove = controller.remove(new Integer[]{1, 2});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增地区成功");
        assertThat(add.getData()).isTrue();
        assertThat(area.getCreatedBy()).isEqualTo(99L);
        assertThat(area.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改地区失败");
        assertThat(edit.getData()).isFalse();
        assertThat(area.getUpdatedBy()).isEqualTo(99L);
        assertThat(area.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除地区成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysArea area(Integer id, Integer code, String name) {
        SysArea area = new SysArea();
        area.setId(id);
        area.setCode(code);
        area.setName(name);
        area.setLevel(1);
        return area;
    }

    static class TestableSysAreaController extends SysAreaController {
        private final Long userId;

        TestableSysAreaController(ISysAreaService sysAreaService, Long userId) {
            super(sysAreaService);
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
