package com.soar.system.mapper;

import com.soar.system.domain.SysSmsTemplateParams;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统短信模板参数 数据层
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@Mapper
public interface SysSmsTemplateParamsMapper {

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
	List<SysSmsTemplateParams> selectList( @Param("templateId") String templateId, @Param("paramName") String paramName, @Param("paramType") String paramType);
	
	/**
     * 新增系统短信模板参数
     * 
     * @param sysSmsTemplateParams 系统短信模板参数信息
     * @return 结果
     */
	int insert(SysSmsTemplateParams sysSmsTemplateParams);
	
	/**
     * 修改系统短信模板参数
     * 
     * @param sysSmsTemplateParams 系统短信模板参数信息
     * @return 结果
     */
	int updateById(SysSmsTemplateParams sysSmsTemplateParams);
	
	/**
     * 删除系统短信模板参数
     * 
     * @param id 系统短信模板参数ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统短信模板参数
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

	/**
	 * 删除系统短信模板参数
	 *
	 * @param templateId 模板ID
	 * @return 结果
	 */
	int deleteByTemplateId(@Param("templateId") String templateId);
}