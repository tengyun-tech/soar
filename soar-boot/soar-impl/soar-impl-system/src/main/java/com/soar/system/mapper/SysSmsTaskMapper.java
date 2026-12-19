package com.soar.system.mapper;

import com.soar.system.domain.SysSmsTask;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统短信任务 数据层
 * 
 * @author admin
 * @date 2024/09/10 11:35
 */
@Mapper
public interface SysSmsTaskMapper {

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
	List<SysSmsTask> selectList( @Param("taskName") String taskName, @Param("status") String status);
	
	/**
     * 新增系统短信任务
     * 
     * @param sysSmsTask 系统短信任务信息
     * @return 结果
     */
	int insert(SysSmsTask sysSmsTask);
	
	/**
     * 修改系统短信任务
     * 
     * @param sysSmsTask 系统短信任务信息
     * @return 结果
     */
	int updateById(SysSmsTask sysSmsTask);
	
	/**
     * 删除系统短信任务
     * 
     * @param id 系统短信任务ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统短信任务
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);
	
}