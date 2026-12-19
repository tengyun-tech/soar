package com.soar.system.service;

import com.soar.system.domain.SysNotice;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * 通知公告 Service接口
 *
 * @author apple
 * @date 2023/05/27 16:35
 */
public interface ISysNoticeService {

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
    List<SysNotice> selectList(String types, String title, String description);

    /**
     * 新增通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    boolean insert(SysNotice sysNotice);

    /**
     * 修改通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    boolean update(SysNotice sysNotice);

    /**
     * 保存通知公告
     *
     * @param sysNotice 通知公告信息
     * @return 结果
     */
    boolean save(SysNotice sysNotice) throws IOException;

    /**
     * 删除通知公告信息
     *
     * @param id 通知公告ID
     * @return 结果
     */
    boolean deleteById(Long id);

    /**
     * 批量删除通知公告信息
     *
     * @param uids 需要删除的通知公告ID
     * @return 结果
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 查询用户的通知公告信息
     *
     * @param userId      用户ID
     * @param types        类型
     * @param title       标题
     * @param description 简介
     * @return java.lang.Object
     * @author apple
     * @date 2023/5/27 17:04
     */
    List<SysNotice> selectListByUser(Long userId, String types, String title, String description);

    /**
     * 阅读通知公告
     *
     * @param userId    用户唯一编号
     * @param notice 通知公告ID
     * @return com.soar.system.domain.SysNotice
     * @author apple
     * @date 2023/5/27 17:24
     */
    SysNotice readNotice(Long userId, String noticeId);

    /**
     * 未读消息
     *
     * @param userId 用户ID
     * @param types 类型
     * @return java.util.List<Map<String, Integer>>
     * @author apple
     * @date 2023/7/5 22:36
     */
    List<Map<String, Integer>> unreadForUser(Long userId, String types);
}
