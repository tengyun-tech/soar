package com.soar.system.controller;

import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.ISysUserSettingService;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SysUserSettingControllerTest {

    private final ISysUserSettingService sysUserSettingService = mock(ISysUserSettingService.class);

    @Test
    void listAndDetailUseTypedResponses() {
        SysUserSetting setting = setting(1L, 99L, "ocean");
        when(sysUserSettingService.selectList(99L, "1,2", "ocean")).thenReturn(List.of(setting));
        when(sysUserSettingService.selectById(1L)).thenReturn(setting);

        TestableSysUserSettingController controller = new TestableSysUserSettingController(sysUserSettingService, 99L);

        TypedResult<TypedListData<SysUserSetting>> list = controller.list(99L, "1,2", "ocean");
        TypedResult<SysUserSetting> detail = controller.byid(1L);

        assertThat(list.getCode()).isZero();
        assertThat(list.getData().getRows()).containsExactly(setting);
        assertThat(list.getData().getTotal()).isEqualTo(1);

        assertThat(detail.getCode()).isZero();
        assertThat(detail.getData()).isEqualTo(setting);
    }

    @Test
    void saveCrudAndThemeUseTypedResponses() throws IOException {
        SysUserSetting setting = setting(1L, 99L, "ocean");
        when(sysUserSettingService.save(setting)).thenReturn(true);
        when(sysUserSettingService.insert(setting)).thenReturn(true);
        when(sysUserSettingService.update(setting)).thenReturn(false);
        when(sysUserSettingService.deleteByIds(new Long[]{1L, 2L})).thenReturn(true);
        when(sysUserSettingService.saveTheme(99L, ".page { color: red; }")).thenReturn(true);

        TestableSysUserSettingController controller = new TestableSysUserSettingController(sysUserSettingService, 99L);

        TypedResult<Boolean> save = controller.save(setting);
        TypedResult<Boolean> add = controller.addSave(setting);
        TypedResult<Boolean> edit = controller.editSave(setting);
        TypedResult<Boolean> remove = controller.remove(new Long[]{1L, 2L});
        TypedResult<Void> theme = controller.themeSave(".page { color: red; }");

        assertThat(save.getCode()).isZero();
        assertThat(save.getMsg()).isEqualTo("保存用户设置成功");
        assertThat(save.getData()).isTrue();

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("新增用户设置成功");
        assertThat(add.getData()).isTrue();
        assertThat(setting.getCreatedBy()).isEqualTo(99L);
        assertThat(setting.getCreatedAt()).isNotNull();

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("修改用户设置失败");
        assertThat(edit.getData()).isFalse();
        assertThat(setting.getUpdatedBy()).isEqualTo(99L);
        assertThat(setting.getUpdatedAt()).isNotNull();

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("删除用户设置成功");
        assertThat(remove.getData()).isTrue();

        assertThat(theme.getCode()).isZero();
        assertThat(theme.getData()).isNull();
    }

    @Test
    void themeSaveWrapsIoFailures() throws IOException {
        when(sysUserSettingService.saveTheme(99L, ".page {}")).thenThrow(new IOException("disk full"));
        TestableSysUserSettingController controller = new TestableSysUserSettingController(sysUserSettingService, 99L);

        assertThatThrownBy(() -> controller.themeSave(".page {}"))
                .isInstanceOf(RuntimeException.class)
                .hasCauseInstanceOf(IOException.class);
    }

    private SysUserSetting setting(Long id, Long userId, String skin) {
        SysUserSetting setting = new SysUserSetting();
        setting.setId(id);
        setting.setUserId(userId);
        setting.setSkin(skin);
        setting.setFavMenu("1,2");
        return setting;
    }

    static class TestableSysUserSettingController extends SysUserSettingController {
        private final Long userId;

        TestableSysUserSettingController(ISysUserSettingService sysUserSettingService, Long userId) {
            super(sysUserSettingService);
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
