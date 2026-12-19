package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysNews;
import com.soar.system.service.ISysNewsService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysNewsControllerTest {

    private final ISysNewsService sysNewsService = mock(ISysNewsService.class);

    @Test
    void listNewestDetailAndReadUseTypedResponses() {
        SysNews news = news(1L, 1L, "平台新闻");

        when(sysNewsService.selectList("平台", "简介", "管理员")).thenReturn(List.of(news));
        when(sysNewsService.newest(3)).thenReturn(List.of(news));
        when(sysNewsService.selectById(1L)).thenReturn(news);
        when(sysNewsService.read(1L)).thenReturn(news);

        TestableSysNewsController controller = new TestableSysNewsController(sysNewsService, 99L);

        TypedResult<TypedListData<SysNews>> list = controller.list("平台", "简介", "管理员");
        TypedResult<TypedListData<SysNews>> newest = controller.newest(3);
        TypedResult<SysNews> detail = controller.byid(1L);
        TypedResult<SysNews> read = controller.read(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(news);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(newest.getCode()).isZero();
        assertThat(newest.getData().getRows()).containsExactly(news);
        assertThat(newest.getData().getTotal()).isEqualTo(1);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(news);

        assertThat(read.getCode()).isZero();
        assertThat(read.getData()).isEqualTo(news);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysNews news = news(1L, 1L, "平台新闻");

        when(sysNewsService.insert(news)).thenReturn(true);
        when(sysNewsService.update(news)).thenReturn(false);
        when(sysNewsService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysNewsController controller = new TestableSysNewsController(sysNewsService, 99L);

        TypedResult<Boolean> add = controller.addSave(news);
        TypedResult<Boolean> edit = controller.editSave(news);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统新闻成功");
        assertThat(add.getData()).isTrue();
        assertThat(news.getCreatedBy()).isEqualTo(99L);
        assertThat(news.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统新闻失败");
        assertThat(edit.getData()).isFalse();
        assertThat(news.getUpdatedBy()).isEqualTo(99L);
        assertThat(news.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统新闻成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysNews news(Long id, Long unusedId, String title) {
        SysNews news = new SysNews();
        news.setId(id);
        news.setTitle(title);
        news.setDescription("简介");
        news.setContent("内容");
        news.setAuthor("管理员");
        return news;
    }

    static class TestableSysNewsController extends SysNewsController {
        private final Long userId;

        TestableSysNewsController(ISysNewsService sysNewsService, Long userId) {
            super(sysNewsService);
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
