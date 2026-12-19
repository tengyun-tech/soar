package com.soar.system.mapper;

import com.soar.system.domain.SysNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 通知公告 数据层
 *
 * @author apple
 * @date 2023/05/27 16:35
 */
@Mapper
public interface SysNoticeMapper {

    /**
     * 查询通知公告信息
     *
     * @param id 通知公告ID
     * @return 通知公告信息
     */
    SysNotice selectById(Long id);

    /**
     * 查询通知公告列表
     *
     * @param types        类型
     * @param title       标题
     * @param description 简介
     * @return 通知公告集合
     */
    List<SysNotice> selectList(@Param("types") String types, @Param("title") String title, @Param("description") String description);

    /**
     * 新增通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    int insert(SysNotice sysNotice);

    /**
     * 修改通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    int updateById(SysNotice sysNotice);

    /**
     * 删除通知公告
     *
     * @param id 通知公告ID
     * @return 结果
     */
    int deleteById(Long id);

    /**
     * 批量删除通知公告
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 批量删除通知公告信息
     *
     * @param userId      用户ID
     * @param types        类型
     * @param title       标题
     * @param description 简介
     * @return java.util.List<com.soar.system.domain.SysNotice>
     * @author apple
     * @date 2023/5/27 17:07
     */
    List<SysNotice> selectListByUser(@Param("userId") Long userId, @Param("types")String types, @Param("title")String title, @Param("description")String description);

    /**
     * 未读消息
     *
     * @param userId 用户ID
     * @param types 类型
     * @return java.util.List<Map<String, Integer>>
     * @author apple
     * @date 2023/7/5 22:36
     */
    List<Map<String, Integer>> unreadForUser(@Param("userId") Long userId, @Param("types") String types);
}
