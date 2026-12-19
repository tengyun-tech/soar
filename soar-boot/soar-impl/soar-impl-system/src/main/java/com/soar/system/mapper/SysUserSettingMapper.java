package com.soar.system.mapper;

import com.soar.system.domain.SysUserSetting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户设置 数据层
 *
 * @author Tengyun Tech
 * @date 2024/02/06 20:57
 */
@Mapper
public interface SysUserSettingMapper {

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
     * @param userId     用户
     * @param favMenu 收藏的菜单
     * @param skin    系统皮肤
     * @return 用户设置集合
     */
    List<SysUserSetting> selectList(@Param("userId") Long userId, @Param("favMenu") String favMenu, @Param("skin") String skin);

    /**
     * 新增用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    int insert(SysUserSetting sysUserSetting);

    /**
     * 修改用户设置
     *
     * @param sysUserSetting 用户设置信息
     * @return 结果
     */
    int updateById(SysUserSetting sysUserSetting);

    /**
     * 删除用户设置
     *
     * @param id 用户设置ID
     * @return 结果
     */
    int deleteById(Long id);

    /**
     * 批量删除用户设置
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    SysUserSetting selectByUserId(Long userId);

    /**
     * 根据用户ID删除数据
     *
     * @param userId 用户ID
     * @author Tengyun Tech
     * @date 2024/2/20 17:14
     */
    void deleteByUserId(Long userId);
}