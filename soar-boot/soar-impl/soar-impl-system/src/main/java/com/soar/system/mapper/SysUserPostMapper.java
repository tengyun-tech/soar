package com.soar.system.mapper;

import com.soar.system.domain.SysUserPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户与岗位 表 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysUserPostMapper {
    /**
     * 通过用户ID删除用户和岗位关联
     *
     * @param userId 用户ID
     * @return 结果
     */
    int deleteByUserUserId(Long userId);

    /**
     * 通过岗位ID查询岗位使用数量
     *
     * @param postId 岗位ID
     * @return 结果
     */
    int countByPostId(Long postId);

    /**
     * 根据用户UID查询
     *
     * @param userId
     * @return java.util.List<com.soar.system.domain.SysUserPost>
     * @author Tengyun Tech
     * @date 2025/1/10 23:15
     */
    List<SysUserPost> selectByUserId(Long userId);

    /**
     * 批量删除用户和岗位关联
     *
     * @param userIds 需要删除的数据ID
     * @return 结果
     */
    int deleteByUserIds(@Param("userIds") Long[] userIds);

    /**
     * 批量新增用户岗位信息
     *
     * @param userPostList 用户角色列表
     * @return 结果
     */
    int batchInsert(@Param("list") List<SysUserPost> userPostList);

}
