package com.soar.system.service;

import com.soar.common.model.TreeData;
import com.soar.system.domain.SysMenu;
import com.soar.system.vo.MenuVo;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单 业务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysMenuService {
    /**
     * 查询系统菜单列表
     *
     * @return 菜单列表
     */
    List<MenuVo> selectList();

    /**
     * 根据用户ID查询菜单
     *
     * @param userId  用户ID
     * @param isAdmin 是否管理员
     * @return java.util.List<com.soar.system.domain.vo.MenuVo>
     * @author Tengyun Tech
     * @date 2024/1/30 15:18
     */
    List<MenuVo> selectByUser(Long userId, boolean isAdmin);

    /**
     * 获取用户的权限列表
     *
     * @param userId
     * @return java.util.List<com.soar.system.domain.SysMenu>
     * @author Tengyun Tech
     * @date 2025/1/24 18:47
     */
    List<SysMenu> permissionsByUser(Long userId);

    /**
     * 根据用户ID查询用户的菜单
     *
     * @param userId
     * @return java.util.List<com.soar.system.domain.SysMenu>
     * @author Tengyun Tech
     * @date 2024/2/12 00:18
     */
    List<SysMenu> selectByUser(Long userId);

    List<MenuVo> selectMenuNormalAll();

    /**
     * 查询用户的菜单
     *
     * @param id 用户ID
     * @return java.util.List<com.soar.system.domain.vo.MenuVo>
     * @author Tengyun Tech
     * @date 2024/1/30 16:45
     */
    List<MenuVo> selectMenusByUserId(Long id);

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    Set<String> selectPermsByUserId(Long userId);

    /**
     * 根据用户ID查询权限
     *
     * @param userId
     * @param isAdmin
     * @return java.util.Set<java.lang.String>
     * @author Tengyun Tech
     * @date 2024/1/30 15:20
     */
    Set<String> selectPermsByUser(Long userId, boolean isAdmin);

    /**
     * 查询所有菜单信息树，含按钮
     *
     * @return 菜单列表
     */
    List<TreeData> menuTreeData();

    /**
     * 查询所有菜单信息
     *
     * @param menuName 菜单名称
     * @return 菜单列表
     */
    List<SysMenu> menuTreeTableData(String menuName);

    /**
     * 根据角色ID查询菜单
     *
     * @param roleId 角色ID
     * @return 菜单列表
     */
    Map<String, Object> roleMenuTreeData(Long roleId);

    /**
     * 查询所有菜单信息树，不含按钮
     *
     * @return 菜单列表
     */
    List<TreeData> menuTreeSelectData();

    /**
     * 修改保存菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    boolean insert(SysMenu menu);

    /**
     * 修改保存菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    boolean update(SysMenu menu);

    /**
     * 根据菜单ID查询信息
     *
     * @param ids 菜单ID
     * @return 菜单信息
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 校验菜单名称是否唯一
     *
     * @param id
     * @param parentId
     * @param menuName
     * @return
     */
    boolean checkMenuNameUnique(Long id, Long parentId, String menuName);

    /**
     * 查询常用菜单
     *
     * @param userId   用户ID
     * @param quantity 数量
     * @return java.util.List<com.soar.system.domain.SysMenu>
     * @author Tengyun Tech
     * @date 2024/2/12 00:29
     */
    List<SysMenu> selectByFrequency(Long userId, Integer quantity);

    /**
     * 根据url查询菜单
     *
     * @param url
     * @return com.soar.system.domain.SysMenu
     * @author Tengyun Tech
     * @date 2025/1/16 16:37
     */
    List<SysMenu> selectByUrl(String url);

    void deleteById(Long id);

    SysMenu selectById(Long id);

}
