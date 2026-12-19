package com.soar.system.mapper;

import com.soar.system.domain.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单表 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysMenuMapper {
    /**
     * 查询系统所有菜单（含按钮）
     *
     * @return 菜单列表
     */
    List<SysMenu> selectMenuAll();

    /**
     * 查询系统正常显示菜单（不含按钮）
     *
     * @return 菜单列表
     */
    List<SysMenu> selectMenuNormalAll();

    /**
     * 根据用户ID查询菜单
     *
     * @param userId 用户ID
     * @return 菜单列表
     */
    List<SysMenu> selectMenusByUserId(Long userId);

    /**
     * 根据用户ID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    List<String> selectPermsByUserId(Long userId);

    /**
     * 根据角色ID查询菜单
     *
     * @param roleId 角色ID
     * @return 菜单列表
     */
    List<Long> selectMenuTree(Long roleId);

    /**
     * 查询系统菜单列表
     *
     * @param menuName 菜单名称
     * @param visible  是否可见
     * @return 菜单列表
     */
    List<SysMenu> selectList(String menuName, String visible);

    /**
     * 删除菜单管理信息
     *
     * @param menuId 菜单ID
     * @return 结果
     */
    int deleteById(@Param("id") Long menuId);

    /**
     * 根据菜单ID查询信息
     *
     * @param menuId 菜单ID
     * @return 菜单信息
     */
    SysMenu selectById(@Param("id") Long menuId);

    /**
     * 查询菜单数量
     *
     * @param parentId 菜单父ID
     * @return 结果
     */
    int selectCountMenuByParentId(@Param("id") Long parentId);

    /**
     * 新增菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    int insert(SysMenu menu);

    /**
     * 修改菜单信息
     *
     * @param menu 菜单信息
     * @return 结果
     */
    int update(SysMenu menu);

    /**
     * 校验菜单名称是否唯一
     *
     * @param menuName 菜单名称
     * @param parentId 父菜单ID
     * @return 结果
     */
    List<SysMenu> checkMenuNameUnique(@Param("menuName") String menuName, @Param("parentId") Long parentId);

    /**
     * 删除菜单管理信息
     *
     * @param ids 菜单ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 查询常用菜单
     *
     * @param userId   用户ID
     * @param quantity 数量
     * @return java.util.List<com.soar.system.domain.SysMenu>
     * @author Tengyun Tech
     * @date 2024/2/12 00:30
     */
    List<SysMenu> selectByFrequency(@Param("userId") Long userId, @Param("quantity") Integer quantity);

    /**
     * 根据url查询菜单
     *
     * @param url 地址
     * @return java.util.List<com.soar.system.domain.SysMenu>
     * @author Tengyun Tech
     * @date 2025/1/16 16:40
     */
    List<SysMenu> selectByUrl(@Param("url") String url);

    /**
     * 查询用户的权限列表
     *
     * @param userId 用户ID
     * @return java.util.List<com.soar.system.domain.SysMenu>
     * @author Tengyun Tech
     * @date 2025/1/24 18:48
     */
    List<SysMenu> permissionsByUser(Long userId);

}
