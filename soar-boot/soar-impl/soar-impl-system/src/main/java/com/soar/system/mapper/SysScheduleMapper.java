package com.soar.system.mapper;

import com.soar.system.domain.SysSchedule;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 待办事项 数据层
 * 
 * @author admin
 * @date 2024/06/05 16:21
 */
@Mapper
public interface SysScheduleMapper {

	/**
     * 查询待办事项信息
     * 
     * @param id 待办事项ID
     * @return 待办事项信息
     */
	SysSchedule selectById(Long id);
	
	/**
     * 查询待办事项列表
     *
	 * @param title 标题
	 * @param state 完成状态
	 * @param priority 优先级
	 * @param createdBy 创建者
     * @return 待办事项集合
     */
	List<SysSchedule> selectList(@Param("title") String title, @Param("state") String state, @Param("priority") String priority, @Param("createdBy") Long createdBy);
	
	/**
     * 新增待办事项
     * 
     * @param taskInfo 待办事项信息
     * @return 结果
     */
	int insert(SysSchedule taskInfo);
	
	/**
     * 修改待办事项
     * 
     * @param taskInfo 待办事项信息
     * @return 结果
     */
	int updateById(SysSchedule taskInfo);
	
	/**
     * 删除待办事项
     * 
     * @param id 待办事项ID
     * @return 结果
     */
	int deleteById(Long id);

	/**
	 * 批量完成待办事项
	 *
	 * @param ids 需要完成的数据ID
	 * @return 结果
	 */
	int finishByIds(Long[] ids);

	/**
     * 批量删除待办事项
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

	/**
	 * 查询用户待办列表
	 * @param userId 用户ID
	 * @param yearMonth 检索年月
	 * @return
	 */
	List<SysSchedule> listTaskInfoByMonth(@Param("userId") Long userId, @Param("yearMonth") String yearMonth);
}
