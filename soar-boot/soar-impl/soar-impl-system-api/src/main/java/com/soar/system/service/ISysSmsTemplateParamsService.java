package com.soar.system.service;

import com.soar.system.domain.SysSmsTemplateParams;

import java.util.List;

/**
 * 系统短信模板参数 Service接口
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
public interface ISysSmsTemplateParamsService {
	
	/**
     * 查询系统短信模板参数信息
     * 
     * @param id 系统短信模板参数ID
     * @return 系统短信模板参数信息
     */
	SysSmsTemplateParams selectById(Long id);
	
	/**
     * 查询系统短信模板参数列表
     *
	 * @param templateId 模板记录ID
	 * @param paramName 参数名称
	 * @param paramType 参数类型
     * @return 系统短信模板参数集合
     */
	List<SysSmsTemplateParams> selectList(String templateId,String paramName,String paramType);
	
	/**
     * 新增系统短信模板参数
     * 
     * @param sysSmsTemplateParams 系统短信模板参数信息
     * @return 结果
     */
	boolean insert(SysSmsTemplateParams sysSmsTemplateParams);
	
	/**
     * 修改系统短信模板参数
     * 
     * @param sysSmsTemplateParams 系统短信模板参数信息
     * @return 结果
     */
	boolean update(SysSmsTemplateParams sysSmsTemplateParams);
	
	/**
     * 删除系统短信模板参数信息
     * 
     * @param id 系统短信模板参数ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统短信模板参数信息
     * 
     * @param ids 需要删除的系统短信模板参数ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
