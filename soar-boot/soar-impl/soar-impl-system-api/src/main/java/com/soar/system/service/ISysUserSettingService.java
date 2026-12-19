package com.soar.system.service;

import com.soar.system.domain.SysUserSetting;

import java.io.IOException;
import java.util.List;

/**
 * 用户设置 Service接口
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:57
 */
public interface ISysUserSettingService {

    /**
     * 查询用户设置信息
     *
     * @param id 用户设置ID
     * @return 用户设置信息
     */
    SysUserSetting selectById(Long id);

    /**
     * 查询用户设置列表
     *
     * @param userId  用户
     * @param favMenu 收藏的菜单
     * @param skin    系统皮肤
     * @return 用户设置集合
     */
    List<SysUserSetting> selectList(Long userId, String favMenu, String skin);

    /**
     * 查询用户配置
     *
     * @param userId
     * @return java.util.List<com.soar.system.domain.SysUserSetting>
     * @author Tengyun Tech
     * @date 2024/2/6 22:46
     */
    SysUserSetting selectByUserId(Long userId);

    /**
     * 新增用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    boolean insert(SysUserSetting sysUserSetting);

    /**
     * 修改用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    boolean update(SysUserSetting sysUserSetting);

    /**
     * 保存用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    boolean save(SysUserSetting sysUserSetting);

    /**
     * 删除用户设置信息
     *
     * @param id 用户设置ID
     * @return 结果
     */
    boolean deleteById(Long id);

    /**
     * 批量删除用户设置信息
     *
     * @param ids 需要删除的用户设置ID
     * @return 结果
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 收藏菜单
     *
     * @param userId
     * @param menuId
     * @param menuName
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/2/6 23:49
     */
    boolean favorite(Long userId, Long menuId, String menuName);

    /**
     * 移除收藏
     *
     * @param userId
     * @param menuId
     * @param menuName
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/2/6 23:56
     */
    boolean unfavorite(Long userId, Long menuId, String menuName);

    /**
     * 保存用户自定义样式
     *
     * @param userId
     * @param theme
     * @return void
     * @author Tengyun Tech
     * @date 2024/2/7 14:43
     */
    boolean saveTheme(Long userId, String theme) throws IOException;
}
