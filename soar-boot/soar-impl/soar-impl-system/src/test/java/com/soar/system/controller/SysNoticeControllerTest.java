package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysNotice;
import com.soar.system.domain.SysNoticeFile;
import com.soar.system.service.ISysNoticeFileService;
import com.soar.system.service.ISysNoticeService;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysNoticeControllerTest {

    private final ISysNoticeService sysNoticeService = mock(ISysNoticeService.class);
    private final ISysNoticeFileService sysNoticeFileService = mock(ISysNoticeFileService.class);

    @Test
    void listMylistUnreadFilesReadAndDetailUseTypedResponses() {
        SysNotice notice = notice(1L, 1L, "系统通知");
        SysNoticeFile file = file(1L, 1L, "附件");
        Map<String, Integer> unread = new LinkedHashMap<>();
        unread.put("type", 1);
        unread.put("count", 2);

        when(sysNoticeService.selectList("1,2", "系统", "简介")).thenReturn(List.of(notice));
        when(sysNoticeService.selectListByUser(99L, "1,2", "系统", "简介")).thenReturn(List.of(notice));
        when(sysNoticeService.unreadForUser(99L, "1,2")).thenReturn(List.of(unread));
        when(sysNoticeService.selectById(1L)).thenReturn(notice);
        when(sysNoticeService.selectById(2L)).thenReturn(null);
        when(sysNoticeFileService.selectList(1L, null)).thenReturn(List.of(file));
        when(sysNoticeService.readNotice(99L, "1")).thenReturn(notice);

        TestableSysNoticeController controller = new TestableSysNoticeController(sysNoticeService, sysNoticeFileService);

        TypedResult<TypedListData<SysNotice>> list = controller.list("1,2", "系统", "简介");
        TypedResult<TypedListData<SysNotice>> myList = controller.mylist("1,2", "系统", "简介");
        TypedResult<List<Map<String, Integer>>> unreadResult = controller.unreadForUser("1,2");
        TypedResult<TypedListData<SysNoticeFile>> files = controller.files(1L);
        TypedResult<TypedListData<SysNoticeFile>> emptyFiles = controller.files(2L);
        TypedResult<SysNotice> read = controller.readNotice(1L);
        TypedResult<SysNotice> detail = controller.byid(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(notice);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(myList.getCode()).isZero();
        assertThat(myList.getData().getRows()).containsExactly(notice);

        assertThat(unreadResult.getCode()).isZero();
        assertThat(unreadResult.getData()).containsExactly(unread);

        assertThat(files.getCode()).isZero();
        assertThat(files.getData().getRows()).containsExactly(file);
        assertThat(files.getData().getTotal()).isEqualTo(1);

        assertThat(emptyFiles.getCode()).isZero();
        assertThat(emptyFiles.getData().getRows()).isEmpty();
        assertThat(emptyFiles.getData().getTotal()).isZero();

        assertThat(read.getCode()).isZero();
        assertThat(read.getData()).isEqualTo(notice);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(notice);
    }

    @Test
    void addEditAndRemoveUseTypedResponses() {
        SysNotice notice = notice(1L, 1L, "系统通知");

        when(sysNoticeService.insert(notice)).thenReturn(true);
        when(sysNoticeService.update(notice)).thenReturn(false);
        when(sysNoticeService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);

        TestableSysNoticeController controller = new TestableSysNoticeController(sysNoticeService, sysNoticeFileService);

        TypedResult<Boolean> add = controller.addSave(notice);
        TypedResult<Boolean> edit = controller.editSave(notice);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增通知公告成功");
        assertThat(add.getData()).isTrue();
        assertThat(notice.getCreatedBy()).isEqualTo(99L);
        assertThat(notice.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改通知公告失败");
        assertThat(edit.getData()).isFalse();
        assertThat(notice.getUpdatedBy()).isEqualTo(99L);
        assertThat(notice.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除通知公告成功");
        assertThat(remove.getData()).isTrue();
    }

    private SysNotice notice(Long id, Long unusedId, String title) {
        SysNotice notice = new SysNotice();
        notice.setId(id);
        notice.setType(1);
        notice.setTitle(title);
        notice.setDescription("简介");
        notice.setContent("内容");
        return notice;
    }

    private SysNoticeFile file(Long id, Long noticeId, String title) {
        SysNoticeFile file = new SysNoticeFile();
        file.setId(id);
        file.setNotice(noticeId);
        file.setTitle(title);
        file.setName("file.pdf");
        return file;
    }

    static class TestableSysNoticeController extends SysNoticeController {
        TestableSysNoticeController(ISysNoticeService sysNoticeService, ISysNoticeFileService sysNoticeFileService) {
            super(sysNoticeService, sysNoticeFileService);
        }

        @Override
        public Long getUserId() {
            return 99L;
        }

        @Override
        protected void startPage() {
        }
    }
}
