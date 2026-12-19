package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.core.config.ServerConfig;
import com.soar.system.domain.SysIdea;
import com.soar.system.domain.SysIdeaReply;
import com.soar.system.service.ISysIdeaReplyService;
import com.soar.system.service.ISysIdeaService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysIdeaControllerTest {

    private final ISysIdeaService sysIdeaService = mock(ISysIdeaService.class);
    private final ISysIdeaReplyService sysIdeaReplyService = mock(ISysIdeaReplyService.class);

    @Test
    void listUserListDetailAndReplyListUseTypedResponses() {
        SysIdea idea = idea(1L, 1L, "建议内容");
        SysIdeaReply reply = reply(1L, 1L, "收到");

        when(sysIdeaService.selectList("1", "建议", "13800138000", 0, null)).thenReturn(List.of(idea));
        when(sysIdeaService.selectList(null, null, null, null, 99L)).thenReturn(List.of(idea));
        when(sysIdeaService.selectById(1L)).thenReturn(idea);
        when(sysIdeaService.selectById(2L)).thenReturn(null);
        when(sysIdeaReplyService.selectByIdea(1L)).thenReturn(List.of(reply));

        TestableSysIdeaController controller = new TestableSysIdeaController(sysIdeaService, sysIdeaReplyService, 99L);

        TypedResult<TypedListData<SysIdea>> list = controller.list("1", "建议", "13800138000", 0);
        TypedResult<TypedListData<SysIdea>> userList = controller.listByUser();
        TypedResult<SysIdea> detail = controller.byid(1L);
        TypedResult<List<SysIdeaReply>> replies = controller.replyList(1L);
        TypedResult<List<SysIdeaReply>> emptyReplies = controller.replyList(2L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(idea);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(userList.getCode()).isZero();
        assertThat(userList.getData().getRows()).containsExactly(idea);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(idea);

        assertThat(replies.getCode()).isZero();
        assertThat(replies.getData()).containsExactly(reply);

        assertThat(emptyReplies.getCode()).isZero();
        assertThat(emptyReplies.getData()).isEmpty();
    }

    @Test
    void addEditRemoveAndReplyUseTypedResponses() {
        SysIdea idea = idea(1L, 1L, "建议内容");
        SysIdeaReply reply = reply(1L, 1L, "收到");

        when(sysIdeaService.insert(idea)).thenReturn(true);
        when(sysIdeaService.update(idea)).thenReturn(false);
        when(sysIdeaService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);
        when(sysIdeaService.reply("idea-1", "已处理", 99L, 100L)).thenReturn(reply);

        TestableSysIdeaController controller = new TestableSysIdeaController(sysIdeaService, sysIdeaReplyService, 99L);

        TypedResult<Boolean> add = controller.addSave(idea);
        TypedResult<Boolean> edit = controller.editSave(idea);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});
        TypedResult<SysIdeaReply> replyResponse = controller.reply("idea-1", "已处理", 100L);

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统意见建议成功");
        assertThat(add.getData()).isTrue();
        assertThat(idea.getStatus()).isZero();
        assertThat(idea.getCreatedBy()).isEqualTo(99L);
        assertThat(idea.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统意见建议失败");
        assertThat(edit.getData()).isFalse();
        assertThat(idea.getUpdatedBy()).isEqualTo(99L);
        assertThat(idea.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统意见建议成功");
        assertThat(remove.getData()).isTrue();

        assertThat(replyResponse.getCode()).isZero();
        assertThat(replyResponse.getData()).isEqualTo(reply);
    }

    private SysIdea idea(Long id, Long unusedId, String content) {
        SysIdea idea = new SysIdea();
        idea.setId(id);
        idea.setType("1");
        idea.setContent(content);
        idea.setContact("13800138000");
        idea.setStatus(0);
        return idea;
    }

    private SysIdeaReply reply(Long id, Long ideaId, String content) {
        SysIdeaReply reply = new SysIdeaReply();
        reply.setId(id);
        reply.setIdea(ideaId);
        reply.setContent(content);
        reply.setReplyTo(100L);
        return reply;
    }

    static class TestableSysIdeaController extends SysIdeaController {
        private final Long userId;

        TestableSysIdeaController(
                ISysIdeaService sysIdeaService,
                ISysIdeaReplyService sysIdeaReplyService,
                Long userId
        ) {
            super(sysIdeaService, sysIdeaReplyService, new ServerConfig());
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
