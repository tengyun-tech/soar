package com.soar.system.service;

import com.soar.system.domain.SysSmsRecords;

import java.util.List;

/**
 * 系统短信记录 Service接口
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
public interface ISysSmsRecordsService {
	
	/**
     * 查询系统短信记录信息
     * 
     * @param id 系统短信记录ID
     * @return 系统短信记录信息
     */
	SysSmsRecords selectById(Long id);
	
	/**
     * 查询系统短信记录列表
     *
	 * @param templateId 模板记录ID
	 * @param recipientPhone 接收手机号
	 * @param status 状态
     * @return 系统短信记录集合
     */
	List<SysSmsRecords> selectList(String templateId, String recipientPhone, String status);
	
	/**
     * 新增系统短信记录
     * 
     * @param sysSmsRecords 系统短信记录信息
     * @return 结果
     */
	boolean insert(SysSmsRecords sysSmsRecords);
	
	/**
     * 修改系统短信记录
     * 
     * @param sysSmsRecords 系统短信记录信息
     * @return 结果
     */
	boolean update(SysSmsRecords sysSmsRecords);

	/**
     * 删除系统短信记录信息
     * 
     * @param id 系统短信记录ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统短信记录信息
     * 
     * @param ids 需要删除的系统短信记录ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
