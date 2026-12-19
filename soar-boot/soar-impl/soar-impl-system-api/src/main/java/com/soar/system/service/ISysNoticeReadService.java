package com.soar.system.service;

import com.soar.system.domain.SysNoticeRead;

import java.util.List;

/**
 * 通知公告已读 Service接口
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
public interface ISysNoticeReadService {
	
	/**
     * 查询通知公告已读信息
     * 
     * @param id 通知公告已读ID
     * @return 通知公告已读信息
     */
	SysNoticeRead selectById(Long id);
	
	/**
     * 查询通知公告已读列表
     *
	 * @param userId 关联用户编号
	 * @param notice 关联通知公告ID
     * @return 通知公告已读集合
     */
	List<SysNoticeRead> selectList(Long userId,Long notice);
	
	/**
     * 新增通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	boolean insert(SysNoticeRead sysNoticeRead);
	
	/**
     * 修改通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	boolean update(SysNoticeRead sysNoticeRead);
	
	/**
     * 保存通知公告已读
     * 
     * @param sysNoticeRead 通知公告已读信息
     * @return 结果
     */
	boolean save(SysNoticeRead sysNoticeRead);
	
	/**
     * 删除通知公告已读信息
     * 
     * @param id 通知公告已读ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除通知公告已读信息
     * 
     * @param ids 需要删除的通知公告已读ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
