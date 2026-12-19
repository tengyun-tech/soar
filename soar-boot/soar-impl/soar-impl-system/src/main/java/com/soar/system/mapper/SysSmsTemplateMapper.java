package com.soar.system.mapper;

import com.soar.system.domain.SysSmsTemplate;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统短信模板 数据层
 * 
 * @author houzx
 * @date 2024/09/10 11:35
 */
@Mapper
public interface SysSmsTemplateMapper {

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
	SysSmsTemplate selectByTemplateId( @Param("templateId") String templateId);
	
	/**
     * 查询系统短信模板列表
     *
	 * @param templateName 短信模板名称
	 * @param templateSn 短信模板编号
	 * @param status 模板状态
     * @return 系统短信模板集合
     */
	List<SysSmsTemplate> selectList( @Param("templateName") String templateName, @Param("templateSn") String templateSn, @Param("status") String status);
	
	/**
     * 新增系统短信模板
     * 
     * @param sysSmsTemplate 系统短信模板信息
     * @return 结果
     */
	int insert(SysSmsTemplate sysSmsTemplate);
	
	/**
     * 修改系统短信模板
     * 
     * @param sysSmsTemplate 系统短信模板信息
     * @return 结果
     */
	int updateById(SysSmsTemplate sysSmsTemplate);
	
	/**
     * 删除系统短信模板
     * 
     * @param id 系统短信模板ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统短信模板
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

}