package com.soar.system.mapper;

import com.soar.system.domain.SysSmsRecords;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统短信记录 数据层
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@Mapper
public interface SysSmsRecordsMapper {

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
	List<SysSmsRecords> selectList( @Param("templateId") String templateId, @Param("recipientPhone") String recipientPhone, @Param("status") String status);
	
	/**
     * 新增系统短信记录
     * 
     * @param sysSmsRecords 系统短信记录信息
     * @return 结果
     */
	int insert(SysSmsRecords sysSmsRecords);
	
	/**
     * 修改系统短信记录
     * 
     * @param sysSmsRecords 系统短信记录信息
     * @return 结果
     */
	int updateById(SysSmsRecords sysSmsRecords);
	
	/**
     * 删除系统短信记录
     * 
     * @param id 系统短信记录ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统短信记录
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);
	
}