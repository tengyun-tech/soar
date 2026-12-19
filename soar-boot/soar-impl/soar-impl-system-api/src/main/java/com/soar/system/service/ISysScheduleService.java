package com.soar.system.service;

import com.soar.system.domain.SysSchedule;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 待办事项 Service接口
 * 
 * @author admin
 * @date 2024/06/05 16:21
 */
public interface ISysScheduleService {
	
	/**
     * 查询待办事项信息
     * 
     * @param id 待办事项ID
     * @return 待办事项信息
     */
	SysSchedule selectById(Long id);

	/**
	 * 获取待办事项日历
	 *
	 * @param userId 用户ID
	 * @param yearMonth 检索年月
	 * @return 待办事项日历
	 */
	Map<LocalDate, List<Map<String, Object>>> getCalender(Long userId, String yearMonth);
	
	/**
     * 查询待办事项列表
     *
	 * @param title 标题
	 * @param state 完成状态
	 * @param priority 优先级
	 * @param createdBy 创建者
     * @return 待办事项集合
     */
	List<SysSchedule> selectList(String title, String state, String priority, Long createdBy);
	
	/**
     * 新增待办事项
     * 
     * @param taskInfo 待办事项信息
     * @return 结果
     */
	boolean insert(SysSchedule taskInfo);
	
	/**
     * 修改待办事项
     * 
     * @param taskInfo 待办事项信息
     * @return 结果
     */
	boolean update(SysSchedule taskInfo);

	/**
	 * 批量完成待办事项信息
	 *
	 * @param ids 需要完成的待办事项ID
	 * @return 结果
	 */
	boolean finishByIds(Long[] ids);
	
	/**
     * 批量删除待办事项信息
     * 
     * @param ids 需要删除的待办事项ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

}
