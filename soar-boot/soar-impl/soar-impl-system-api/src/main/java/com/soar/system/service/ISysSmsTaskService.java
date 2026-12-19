package com.soar.system.service;

import com.soar.system.domain.SysSmsTask;

import java.util.List;

/**
 * 系统短信任务 Service接口
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
public interface ISysSmsTaskService {
	
	/**
     * 查询系统短信任务信息
     * 
     * @param id 系统短信任务ID
     * @return 系统短信任务信息
     */
	SysSmsTask selectById(Long id);
	
	/**
     * 查询系统短信任务列表
     *
	 * @param taskName 任务名称
	 * @param status 任务状态
     * @return 系统短信任务集合
     */
	List<SysSmsTask> selectList(String taskName,String status);
	
	/**
     * 新增系统短信任务
     * 
     * @param sysSmsTask 系统短信任务信息
     * @return 结果
     */
	boolean insert(SysSmsTask sysSmsTask);
	
	/**
     * 修改系统短信任务
     * 
     * @param sysSmsTask 系统短信任务信息
     * @return 结果
     */
	boolean update(SysSmsTask sysSmsTask);
	
	/**
     * 删除系统短信任务信息
     * 
     * @param id 系统短信任务ID
     * @return 结果
     */
	boolean deleteById(Long id);

	/**
	 * 执行短信任务
	 * @param id 任务ID
	 * @return 结果
	 */
	boolean execById(Long id);

	/**
     * 批量删除系统短信任务信息
     * 
     * @param ids 需要删除的系统短信任务ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
}
