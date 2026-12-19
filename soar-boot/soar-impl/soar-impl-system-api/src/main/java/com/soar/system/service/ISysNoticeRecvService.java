package com.soar.system.service;

import com.soar.system.domain.SysNoticeRecv;

import java.util.List;

/**
 * 系统通知接收人 Service接口
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
public interface ISysNoticeRecvService {
	
	/**
     * 查询系统通知接收人信息
     * 
     * @param id 系统通知接收人ID
     * @return 系统通知接收人信息
     */
	SysNoticeRecv selectById(Long id);
	
	/**
     * 查询系统通知接收人列表
     *
	 * @param notice 通知ID
	 * @param userId 用户编号
     * @return 系统通知接收人集合
     */
	List<SysNoticeRecv> selectList(Long notice,Long userId);
	
	/**
     * 新增系统通知接收人
     * 
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
	boolean insert(SysNoticeRecv sysNoticeRecv);
	
	/**
     * 修改系统通知接收人
     * 
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
	boolean update(SysNoticeRecv sysNoticeRecv);
	
	/**
     * 保存系统通知接收人
     * 
     * @param sysNoticeRecv 系统通知接收人信息
     * @return 结果
     */
	boolean save(SysNoticeRecv sysNoticeRecv);
	
	/**
     * 删除系统通知接收人信息
     * 
     * @param id 系统通知接收人ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统通知接收人信息
     * 
     * @param ids 需要删除的系统通知接收人ID
     * @return 结果
     */
	boolean batchDelete(Long[] ids);

	/**
     * 根据通知公告ID删除接收人
     *
     * @param notice 通知公告ID
     * @return 删除条数
     * @author apple
     * @date 2023/5/28 23:28
     */
    int deleteByNotice(Long notice);
}
