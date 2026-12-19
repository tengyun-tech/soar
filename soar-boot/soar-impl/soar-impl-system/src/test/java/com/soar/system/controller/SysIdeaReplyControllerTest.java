package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysIdeaReply;
import com.soar.system.service.ISysIdeaReplyService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysIdeaReplyControllerTest {

    private final ISysIdeaReplyService sysIdeaReplyService = mock(ISysIdeaReplyService.class);

    @Test
    void listAndDetailUseTypedResponses() {
        SysIdeaReply reply = reply(1L, 7L, "收到", 100L);
        when(sysIdeaReplyService.selectList(7L, "收到", "100", 3L)).thenReturn(List.of(reply));
        when(sysIdeaReplyService.selectById(1L)).thenReturn(reply);

        TestableSysIdeaReplyController controller = new TestableSysIdeaReplyController(sysIdeaReplyService, 99L);

        TypedResult<TypedListData<SysIdeaReply>> list = controller.list(7L, "收到", "100", 3L);
        TypedResult<SysIdeaReply> detail = controller.byid(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(reply);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(reply);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysIdeaReply reply = reply(1L, 7L, "收到", 100L);
        when(sysIdeaReplyService.insert(reply)).thenReturn(true);
        when(sysIdeaReplyService.update(reply)).thenReturn(false);
        when(sysIdeaReplyService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysIdeaReplyController controller = new TestableSysIdeaReplyController(sysIdeaReplyService, 99L);

        TypedResult<Boolean> add = controller.addSave(reply);
        TypedResult<Boolean> edit = controller.editSave(reply);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增系统意见建议回复成功");
        assertThat(add.getData()).isTrue();
        assertThat(reply.getCreatedBy()).isEqualTo(99L);
        assertThat(reply.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统意见建议回复失败");
        assertThat(edit.getData()).isFalse();
        assertThat(reply.getUpdatedBy()).isEqualTo(99L);
        assertThat(reply.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统意见建议回复成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysIdeaReply reply(Long id, Long ideaId, String content, Long replyTo) {
        SysIdeaReply reply = new SysIdeaReply();
        reply.setId(id);
        reply.setIdea(ideaId);
        reply.setContent(content);
        reply.setReplyTo(replyTo);
        reply.setPraise(3);
        return reply;
    }

    static class TestableSysIdeaReplyController extends SysIdeaReplyController {
        private final Long userId;

        TestableSysIdeaReplyController(ISysIdeaReplyService sysIdeaReplyService, Long userId) {
            super(sysIdeaReplyService);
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
