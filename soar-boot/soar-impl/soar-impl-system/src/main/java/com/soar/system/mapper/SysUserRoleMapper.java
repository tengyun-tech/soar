package com.soar.system.mapper;

import com.soar.system.domain.SysUserRole;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 用户表 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysUserRoleMapper {
    /**
     * 通过用户ID删除用户和角色关联
     *
     * @param userId 用户唯一ID
     * @return 结果
     */
    int deleteByUserId(Long userId);

    /**
     * 批量删除用户和角色关联
     *
     * @param userUids 需要删除的用户UID
     * @return 结果
     */
    int deleteByUserUids(Long[] userUids);

    /**
     * 通过角色ID查询角色使用数量
     *
     * @param roleId 角色唯一ID
     * @return 结果
     */
    int countUsedByRoleId(Long roleId);

    /**
     * 根据用户UID查询
     *
     * @param userId
     * @return java.util.List<com.soar.system.domain.SysUserRole>
     * @author Tengyun Tech
     * @date 2025/1/10 23:17
     */
    List<SysUserRole> selectByUserUid(Long userId);

    /**
     * 删除用户的角色
     *
     * @param userId
     * @param roleId
     * @return int
     * @author Tengyun Tech
     * @date 2024/2/19 16:01
     */
    int delete(Long userId, Long roleId);

    /**
     * 批量新增用户角色信息
     *
     * @param userRoleList 用户角色列表
     * @return 结果
     */
    int batchInsert(List<SysUserRole> userRoleList);
}
