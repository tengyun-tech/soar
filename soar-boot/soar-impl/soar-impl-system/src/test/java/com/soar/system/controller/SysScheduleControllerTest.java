package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysSchedule;
import com.soar.system.service.ISysScheduleService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysScheduleControllerTest {

    private final ISysScheduleService scheduleService = mock(ISysScheduleService.class);

    @Test
    void listCalendarAndDetailUseTypedResponses() {
        SysSchedule schedule = schedule(1L, "写周报");
        Map<LocalDate, List<Map<String, Object>>> calendar = Map.of(
                LocalDate.of(2026, 7, 1),
                List.of(Map.of("title", "写周报"))
        );

        when(scheduleService.selectList("写周报", "TODO", "HIGH", 99L)).thenReturn(List.of(schedule));
        when(scheduleService.getCalender(99L, "2026-07")).thenReturn(calendar);
        when(scheduleService.selectById(1L)).thenReturn(schedule);

        TestableSysScheduleController controller = new TestableSysScheduleController(scheduleService, 99L, "测试员");

        TypedResult<TypedListData<SysSchedule>> list = controller.list("写周报", "TODO", "HIGH");
        TypedResult<Map<LocalDate, List<Map<String, Object>>>> calendarResponse = controller.getCalendar("2026-07");
        TypedResult<SysSchedule> detail = controller.byid(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(schedule);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(calendarResponse.getCode()).isZero();
        assertThat(calendarResponse.getData()).isEqualTo(calendar);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(schedule);
    }

    @Test
    void addEditFinishAndRemoveUseTypedResponses() {
        SysSchedule schedule = schedule(1L, "写周报");
        when(scheduleService.insert(schedule)).thenReturn(true);
        when(scheduleService.update(schedule)).thenReturn(false);
        when(scheduleService.finishByIds(new Long[]{1L, 2L})).thenReturn(true);
        when(scheduleService.deleteByIds(new Long[]{1L, 2L})).thenReturn(false);

        TestableSysScheduleController controller = new TestableSysScheduleController(scheduleService, 99L, "测试员");

        TypedResult<Boolean> add = controller.addSave(schedule);
        TypedResult<Boolean> edit = controller.editSave(schedule);
        TypedResult<Boolean> finish = controller.finish(new Long[]{1L, 2L});
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增成功");
        assertThat(add.getData()).isTrue();
        assertThat(schedule.getCreatedBy()).isEqualTo(99L);
        assertThat(schedule.getCreateByName()).isEqualTo("测试员");
        assertThat(schedule.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改失败");
        assertThat(edit.getData()).isFalse();
        assertThat(schedule.getUpdatedBy()).isEqualTo(99L);
        assertThat(schedule.getUpdateByName()).isEqualTo("测试员");
        assertThat(schedule.getUpdatedAt()).isNotNull();

        assertThat(finish.getCode()).isZero();
        assertThat(finish.getMsg()).isEqualTo("请求成功");
        assertThat(finish.getData()).isTrue();

        assertThat(remove.getCode()).isEqualTo(1);
        assertThat(remove.getMsg()).isEqualTo("删除失败");
        assertThat(remove.getData()).isFalse();
    }

    private SysSchedule schedule(Long id, String title) {
        SysSchedule schedule = new SysSchedule();
        schedule.setId(id);
        schedule.setTitle(title);
        schedule.setState("TODO");
        schedule.setPriority("HIGH");
        return schedule;
    }

    static class TestableSysScheduleController extends SysScheduleController {
        private final Long userId;
        private final String name;

        TestableSysScheduleController(ISysScheduleService scheduleService, Long userId, String name) {
            super(scheduleService);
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
