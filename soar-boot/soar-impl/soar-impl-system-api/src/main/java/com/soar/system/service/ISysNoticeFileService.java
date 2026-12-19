package com.soar.system.service;

import com.soar.system.domain.SysNoticeFile;

import java.util.List;

/**
 * 系统消息文件 Service接口
 * 
 * @author apple
 * @date 2023/05/27 16:35
 */
public interface ISysNoticeFileService {
	
	/**
     * 查询系统消息文件信息
     * 
     * @param id 系统消息文件ID
     * @return 系统消息文件信息
     */
	SysNoticeFile selectById(Long id);
	
	/**
     * 查询系统消息文件列表
     *
	 * @param notice 通知id
	 * @param file 文件id
     * @return 系统消息文件集合
     */
	List<SysNoticeFile> selectList(Long notice,Long file);
	
	/**
     * 新增系统消息文件
     * 
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
	boolean insert(SysNoticeFile sysNoticeFile);
	
	/**
     * 修改系统消息文件
     * 
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
	boolean update(SysNoticeFile sysNoticeFile);
	
	/**
     * 保存系统消息文件
     * 
     * @param sysNoticeFile 系统消息文件信息
     * @return 结果
     */
	boolean save(SysNoticeFile sysNoticeFile);
	
	/**
     * 删除系统消息文件信息
     * 
     * @param id 系统消息文件ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统消息文件信息
     * 
     * @param ids 需要删除的系统消息文件ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	 * 删除通知文件
	 *
	* @param notice
	 * @return boolean
	 * @author yangzn
	 * @date 2023/11/6 11:39
	 */
	boolean deleteByNotice(Long notice);
	
}
