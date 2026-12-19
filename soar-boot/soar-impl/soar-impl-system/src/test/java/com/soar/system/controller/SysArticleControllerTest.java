package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysArticle;
import com.soar.system.service.ISysArticleService;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysArticleControllerTest {

    private final ISysArticleService sysArticleService = mock(ISysArticleService.class);

    @Test
    void listTreeTopicsDetailAndCatalogUseTypedResponses() {
        SysArticle article = article(1L, 1L, "平台公告");
        Map<String, String> topic = new LinkedHashMap<>();
        topic.put("topic", "notice");
        topic.put("topicTitle", "通知公告");

        when(sysArticleService.selectList(null, "notice", "通知公告", 1, "平台")).thenReturn(List.of(article));
        when(sysArticleService.treeList(1, "通知公告", "平台")).thenReturn(List.of(article));
        when(sysArticleService.topicList()).thenReturn(List.of(topic));
        when(sysArticleService.selectById(1L)).thenReturn(article);
        when(sysArticleService.treeList(1, null, null)).thenReturn(List.of(article));

        TestableSysArticleController controller = new TestableSysArticleController(sysArticleService, 99L);

        TypedResult<TypedListData<SysArticle>> list = controller.list(1, "notice", "通知公告", "平台");
        TypedResult<List<SysArticle>> tree = controller.treeList(1, "notice", "通知公告", "平台");
        TypedResult<List<Map<String, String>>> topics = controller.topicList();
        TypedResult<SysArticle> detail = controller.byid(1L);
        TypedResult<List<SysArticle>> catalog = controller.catalog();

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(article);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(tree.getCode()).isZero();
        assertThat(tree.getData()).containsExactly(article);

        assertThat(topics.getCode()).isZero();
        assertThat(topics.getData()).containsExactly(topic);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(article);

        assertThat(catalog.getCode()).isZero();
        assertThat(catalog.getData()).containsExactly(article);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysArticle article = article(1L, 1L, "平台公告");

        when(sysArticleService.insert(article)).thenReturn(true);
        when(sysArticleService.update(article)).thenReturn(false);
        when(sysArticleService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysArticleController controller = new TestableSysArticleController(sysArticleService, 99L);

        TypedResult<Boolean> add = controller.addSave(article);
        TypedResult<Boolean> edit = controller.editSave(article);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增文章发布成功");
        assertThat(add.getData()).isTrue();
        assertThat(article.getCreatedBy()).isEqualTo(99L);
        assertThat(article.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改文章发布失败");
        assertThat(edit.getData()).isFalse();
        assertThat(article.getUpdatedBy()).isEqualTo(99L);
        assertThat(article.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除文章发布成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysArticle article(Long id, Long unusedId, String title) {
        SysArticle article = new SysArticle();
        article.setId(id);
        article.setTopic("notice");
        article.setTopicTitle("通知公告");
        article.setType(1);
        article.setTitle(title);
        article.setContent("content");
        return article;
    }

    static class TestableSysArticleController extends SysArticleController {
        private final Long userId;

        TestableSysArticleController(ISysArticleService sysArticleService, Long userId) {
            super(sysArticleService);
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
