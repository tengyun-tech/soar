package com.soar.system.service;

import com.soar.system.domain.SysSmsTemplate;

import java.util.List;

/**
 * 系统短信模板 Service接口
 * 
 * @author houzx
 * @date 2024/09/10 11:35
 */
public interface ISysSmsTemplateService {
	
	/**
     * 查询系统短信模板信息
     * 
     * @param id 系统短信模板ID
     * @return 系统短信模板信息
     */
	SysSmsTemplate selectById(Long id);

	/**
	 * 查询系统短信模板信息
	 *
	 * @param templateId 系统短信模板ID
	 * @return 系统短信模板信息
	 */
	SysSmsTemplate selectByTemplateId(String templateId);
	
	/**
     * 查询系统短信模板列表
     *
	 * @param templateName 短信模板名称
	 * @param templateSn 短信模板编号
	 * @param status 模板状态
     * @return 系统短信模板集合
     */
	List<SysSmsTemplate> selectList(String templateName,String templateSn,String status);
	
	/**
     * 新增系统短信模板
     * 
     * @param sysSmsTemplate 系统短信模板信息
     * @return 结果
     */
	boolean insert(SysSmsTemplate sysSmsTemplate);
	
	/**
     * 修改系统短信模板
     * 
     * @param sysSmsTemplate 系统短信模板信息
     * @return 结果
     */
	boolean update(SysSmsTemplate sysSmsTemplate);

	/**
     * 删除系统短信模板信息
     * 
     * @param id 系统短信模板ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统短信模板信息
     * 
     * @param ids 需要删除的系统短信模板ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
