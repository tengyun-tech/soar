package com.soar.system.controller;

import com.github.pagehelper.Page;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysMsg;
import com.soar.system.domain.SysUser;
import com.soar.system.service.ISysMsgService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysMsgControllerTest {

    private final ISysMsgService msgService = mock(ISysMsgService.class);
    private final TestableSysMsgController userController = new TestableSysMsgController(msgService, 99L);
    private final TestableSysMsgController adminController = new TestableSysMsgController(msgService, 1L);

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
    void listAndUnreadUseTypedListDataForUserAndAdminBranches() {
        Page<SysMsg> userMessages = new Page<>(1, 10);
        userMessages.setTotal(2);
        userMessages.add(msg("MSG-1", "用户消息"));

        Page<SysMsg> adminMessages = new Page<>(1, 10);
        adminMessages.setTotal(4);
        adminMessages.add(msg("MSG-2", "管理员消息"));

        when(msgService.userMsgList("MSG-1", 2L, "1", 99L, "内容", 0L)).thenReturn(userMessages);
        when(msgService.userMsgList(null, null, null, 99L, null, 0L)).thenReturn(userMessages);
        when(msgService.selectList("MSG-2", 2L, "1", 1L, 2L, "公告", 0L)).thenReturn(adminMessages);

        TypedResult<TypedListData<SysMsg>> userList = userController.list("MSG-1", 2L, "1", 1L, 2L, "内容", 0L);
        TypedResult<TypedListData<SysMsg>> unread = userController.getUnreadMsg();
        TypedResult<TypedListData<SysMsg>> adminList = adminController.list("MSG-2", 2L, "1", 1L, 2L, "公告", 0L);

        assertThat(userList.getCode()).isZero();
        assertThat(userList.getData().getTotal()).isEqualTo(2);
        assertThat(userList.getData().getRows().get(0).getMsgId()).isEqualTo("MSG-1");

        assertThat(unread.getCode()).isZero();
        assertThat(unread.getData().getRows()).hasSize(1);

        assertThat(adminList.getCode()).isZero();
        assertThat(adminList.getData().getTotal()).isEqualTo(4);
        assertThat(adminList.getData().getRows().get(0).getMsgId()).isEqualTo("MSG-2");
    }

    @Test
    void detailSendEditAndRemoveUseTypedBridgeResponses() {
        SysMsg detail = msg("MSG-3", "详情消息");
        detail.setId(3L);
        Long[] receivers = {99L, 100L};
        Long[] ids = {3L, 4L};

        when(msgService.selectById(3L)).thenReturn(detail);
        when(msgService.sendSystemMsg(receivers, "hello")).thenReturn(true);
        when(msgService.update(detail)).thenReturn(false);
        when(msgService.deleteByIds(ids)).thenReturn(true);

        TypedResult<SysMsg> byId = userController.byid(3L);
        TypedResult<Boolean> send = userController.send(receivers, "hello");
        TypedResult<Boolean> edit = userController.editSave(detail);
        TypedResult<Boolean> remove = userController.remove(ids);

        assertThat(byId.getCode()).isZero();
        assertThat(byId.getData().getContent()).isEqualTo("详情消息");

        assertThat(send.getCode()).isZero();
        assertThat(send.getMsg()).isEqualTo("发送系统消息成功");
        assertThat(send.getData()).isTrue();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改系统消息失败");
        assertThat(edit.getData()).isFalse();
        assertThat(detail.getUpdatedBy()).isEqualTo(99L);
        assertThat(detail.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除系统消息成功");
        assertThat(remove.getData()).isTrue();
    }

    @Test
    void readAndReadAllPreserveEmptyPayloadSemantics() {
        when(msgService.update(org.mockito.ArgumentMatchers.any(SysMsg.class))).thenReturn(true);
        when(msgService.readAll(99L)).thenReturn(true);

        TypedResult<Void> missingId = userController.read(null);
        TypedResult<Void> read = userController.read(8L);
        TypedResult<Void> readAll = userController.readAll();

        assertThat(missingId.getCode()).isEqualTo(1);
        assertThat(missingId.getMsg()).isEqualTo("msgId不能为空");
        assertThat(missingId.getData()).isNull();

        assertThat(read.getCode()).isZero();
        assertThat(read.getMsg()).isEmpty();
        assertThat(read.getData()).isNull();

        assertThat(readAll.getCode()).isZero();
        assertThat(readAll.getMsg()).isEmpty();
        assertThat(readAll.getData()).isNull();

        verify(msgService).readAll(99L);
        verify(msgService, org.mockito.Mockito.times(1)).update(org.mockito.ArgumentMatchers.argThat(msg ->
                msg.getId().equals(8L) && msg.getReaded().equals(1L) && msg.getUpdatedBy().equals(99L)
        ));
    }

    private SysMsg msg(String msgId, String content) {
        SysMsg msg = new SysMsg();
        msg.setMsgId(msgId);
        msg.setContent(content);
        msg.setReaded(0L);
        return msg;
    }

    static class TestableSysMsgController extends SysMsgController {
        private final Long userId;

        TestableSysMsgController(ISysMsgService sysMsgService, Long userId) {
            super(sysMsgService);
            this.userId = userId;
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        public <T> T getUser() {
            SysUser user = new SysUser();
            user.setId(userId);
            return (T) user;
        }
    }
}
