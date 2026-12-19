package com.soar.system.controller;

import com.soar.common.model.TreeData;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.business.BusinessException;
import com.soar.system.domain.SysMenu;
import com.soar.system.domain.SysUser;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.ISysMenuService;
import com.soar.system.service.ISysUserSettingService;
import com.soar.system.vo.MenuVo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SysMenuControllerTest {

    private final ISysMenuService menuService = mock(ISysMenuService.class);
    private final ISysUserSettingService userSettingService = mock(ISysUserSettingService.class);
    private final TestableSysMenuController controller = new TestableSysMenuController(menuService, userSettingService);

    @BeforeEach
    void setUpSecurityContext() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("tester", "secret")
        );
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void treeAndInfoEndpointsUseTypedBridgeResponses() {
        SysMenu root = menu("系统管理");
        root.setId(10L);
        TreeData treeData = tree(10L, "系统管理");

        when(menuService.menuTreeTableData("系统")).thenReturn(List.of(root));
        when(menuService.menuTreeData()).thenReturn(List.of(treeData));
        when(menuService.menuTreeSelectData()).thenReturn(List.of(treeData));
        when(menuService.selectById(10L)).thenReturn(root);
        when(menuService.checkMenuNameUnique(10L, 1L, "系统管理")).thenReturn(true);

        TypedResult<List<SysMenu>> table = controller.menuTreeTableData("系统");
        TypedResult<List<TreeData>> tree = controller.menuTreeData();
        TypedResult<List<TreeData>> selectTree = controller.menuTreeSelectData();
        TypedResult<SysMenu> info = controller.info(10L);
        TypedResult<Boolean> unique = controller.checkMenuNameUnique(10L, 1L, "系统管理");

        assertThat(table.getCode()).isZero();
        assertThat(table.getData()).hasSize(1);
        assertThat(table.getData().get(0).getMenuName()).isEqualTo("系统管理");

        assertThat(tree.getCode()).isZero();
        assertThat(tree.getData()).hasSize(1);
        assertThat(tree.getData().get(0).getLabel()).isEqualTo("系统管理");

        assertThat(selectTree.getCode()).isZero();
        assertThat(selectTree.getData()).hasSize(1);

        assertThat(info.getCode()).isZero();
        assertThat(info.getData().getId()).isEqualTo(10L);

        assertThat(unique.getCode()).isZero();
        assertThat(unique.getData()).isTrue();
    }

    @Test
    void addEditRemoveFavoriteAndUnfavoriteReturnTypedBridgeResponses() {
        SysMenu menu = menu("用户管理");
        menu.setId(11L);
        menu.setParentId(1L);
        Long[] ids = {11L};

        when(menuService.insert(menu)).thenReturn(true);
        when(menuService.checkMenuNameUnique(11L, 1L, "用户管理")).thenReturn(true);
        when(menuService.update(menu)).thenReturn(false);
        when(userSettingService.favorite(99L, 11L, "用户管理")).thenReturn(true);
        when(userSettingService.unfavorite(99L, 11L, "用户管理")).thenReturn(false);

        TypedResult<SysMenu> add = controller.addSave(menu);
        TypedResult<Boolean> edit = controller.editSave(menu);
        TypedResult<Boolean> remove = controller.remove(ids);
        TypedResult<Boolean> favorite = controller.favorite(11L, "用户管理");
        TypedResult<Boolean> unfavorite = controller.unfavorite(11L, "用户管理");

        assertThat(add.getCode()).isZero();
        assertThat(add.getMsg()).isEqualTo("菜单新增成功");
        assertThat(add.getData().getCreatedBy()).isEqualTo(99L);
        assertThat(add.getData().getUpdatedBy()).isEqualTo(99L);

        assertThat(edit.getCode()).isEqualTo(1);
        assertThat(edit.getMsg()).isEqualTo("菜单修改失败");
        assertThat(edit.getData()).isFalse();
        assertThat(menu.getUpdatedBy()).isEqualTo(99L);

        assertThat(remove.getCode()).isZero();
        assertThat(remove.getMsg()).isEqualTo("菜单删除成功");
        assertThat(remove.getData()).isTrue();
        verify(menuService).deleteByIds(ids);

        assertThat(favorite.getCode()).isZero();
        assertThat(favorite.getData()).isTrue();

        assertThat(unfavorite.getCode()).isEqualTo(1);
        assertThat(unfavorite.getData()).isFalse();
    }

    @Test
    void favMenuAndOftenMenuKeepMenuVoPayloads() {
        SysUserSetting setting = new SysUserSetting();
        setting.setFavMenu("21,23");

        SysMenu favoriteMenu = menu("收藏菜单");
        favoriteMenu.setId(21L);
        favoriteMenu.setUrl("/favorite");
        favoriteMenu.setVisible(Boolean.TRUE);
        favoriteMenu.setMenuType("C");

        SysMenu otherMenu = menu("其他菜单");
        otherMenu.setId(22L);
        otherMenu.setUrl("/other");
        otherMenu.setVisible(Boolean.TRUE);
        otherMenu.setMenuType("C");

        SysMenu oftenMenuEntity = menu("常用菜单");
        oftenMenuEntity.setId(23L);
        oftenMenuEntity.setUrl("/often");
        oftenMenuEntity.setVisible(Boolean.TRUE);
        oftenMenuEntity.setMenuType("C");

        when(userSettingService.selectByUserId(99L)).thenReturn(setting);
        when(menuService.selectByUser(99L)).thenReturn(List.of(favoriteMenu, otherMenu));
        when(menuService.selectByFrequency(99L, 5)).thenReturn(List.of(oftenMenuEntity));

        TypedResult<List<MenuVo>> favoriteMenus = controller.favMenu();
        TypedResult<List<MenuVo>> oftenMenus = controller.oftenMenu(5);

        assertThat(favoriteMenus.getCode()).isZero();
        assertThat(favoriteMenus.getData()).hasSize(1);
        assertThat(favoriteMenus.getData().get(0).getId()).isEqualTo(21L);
        assertThat(favoriteMenus.getData().get(0).getPath()).isEqualTo("/favorite");

        assertThat(oftenMenus.getCode()).isZero();
        assertThat(oftenMenus.getData()).hasSize(1);
        assertThat(oftenMenus.getData().get(0).getId()).isEqualTo(23L);
        assertThat(oftenMenus.getData().get(0).getPath()).isEqualTo("/often");
    }

    @Test
    void infoWithoutIdReturnsTypedNullPayload() {
        TypedResult<SysMenu> response = controller.info(null);

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData()).isNull();
    }

    @Test
    void editSaveRejectsDuplicateMenuName() {
        SysMenu menu = menu("用户管理");
        menu.setId(11L);
        menu.setParentId(1L);

        when(menuService.checkMenuNameUnique(11L, 1L, "用户管理")).thenReturn(false);

        assertThatThrownBy(() -> controller.editSave(menu))
                .isInstanceOf(BusinessException.class)
                .hasMessage("新增菜单'用户管理'失败，菜单名称已存在");
    }

    @Test
    void favMenuUsesNullUserIdForSuperAdmin() {
        TestableSysMenuController superAdminController =
                new TestableSysMenuController(menuService, userSettingService, 1L, true);
        SysUserSetting setting = new SysUserSetting();
        setting.setFavMenu("21");
        SysMenu favoriteMenu = menu("收藏菜单");
        favoriteMenu.setId(21L);
        favoriteMenu.setUrl("/favorite");
        favoriteMenu.setVisible(Boolean.TRUE);
        favoriteMenu.setMenuType("C");

        when(userSettingService.selectByUserId(1L)).thenReturn(setting);
        when(menuService.selectByUser(null)).thenReturn(List.of(favoriteMenu));

        TypedResult<List<MenuVo>> response = superAdminController.favMenu();

        assertThat(response.getCode()).isZero();
        assertThat(response.getData()).hasSize(1);
        assertThat(response.getData().get(0).getId()).isEqualTo(21L);
        verify(menuService).selectByUser(null);
    }

    private SysMenu menu(String name) {
        SysMenu menu = new SysMenu();
        menu.setMenuName(name);
        menu.setVisible(Boolean.TRUE);
        menu.setMenuType("C");
        menu.setOrderNum(1);
        return menu;
    }

    private TreeData tree(Long id, String label) {
        TreeData tree = new TreeData();
        tree.setId(id);
        tree.setLabel(label);
        tree.setOrderNum(1);
        return tree;
    }

    static class TestableSysMenuController extends SysMenuController {
        private final Long userId;
        private final boolean superAdmin;

        TestableSysMenuController(ISysMenuService sysMenuService, ISysUserSettingService sysUserSettingService) {
            this(sysMenuService, sysUserSettingService, 99L, false);
        }

        TestableSysMenuController(
                ISysMenuService sysMenuService,
                ISysUserSettingService sysUserSettingService,
                Long userId,
                boolean superAdmin
        ) {
            super(sysMenuService, sysUserSettingService);
            this.userId = userId;
            this.superAdmin = superAdmin;
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        public <T> T getUser() {
            SysUser user = new SysUser();
            user.setId(userId);
            user.setUserName(superAdmin ? "admin" : "tester");
            return (T) user;
        }
    }
}
