package com.soar.system.service.impl;

import com.soar.system.domain.SysSchedule;
import com.soar.system.mapper.SysScheduleMapper;
import com.soar.system.service.ISysScheduleService;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 待办事项 服务层实现
 * 
 * @author admin
 * @date 2024/06/05 16:21
 */
@Service
@Slf4j
public class SysScheduleServiceImpl implements ISysScheduleService {

	private final SysScheduleMapper scheduleMapper;

	public SysScheduleServiceImpl(SysScheduleMapper scheduleMapper) {
		this.scheduleMapper = scheduleMapper;
	}

	/**
     * 查询待办事项信息
     *
	 * @param id 待办事项ID
	 * @return 待办事项信息
     */
	@Override
	public SysSchedule selectById(Long id){
	    return scheduleMapper.selectById(id);
	}

	/**
	 * 获取待办事项日历
	 *
	 * @param userId 用户ID
	 * @param yearMonth 检索年月
	 * @return 待办事项日历
	 */
	@Override
	public Map<LocalDate, List<Map<String, Object>>> getCalender(Long userId,String yearMonth) {
		List<SysSchedule> taskInfoList = scheduleMapper.listTaskInfoByMonth(userId, yearMonth);
		Map<LocalDate, List<Map<String, Object>>> resultMap = new TreeMap<>();
		for (SysSchedule taskInfo : taskInfoList) {

			LocalDate startDate = taskInfo.getStartDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
			LocalDate endDate = taskInfo.getEndDate() == null
				? YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM")).atEndOfMonth()
					: taskInfo.getEndDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

			if (!"2".equals(taskInfo.getState())) {
				LocalDate startOfMonth = YearMonth.parse(yearMonth, DateTimeFormatter.ofPattern("yyyy-MM")).atDay(1);
				if (startDate.isBefore(startOfMonth)) {
					startDate = startOfMonth;
				}
			}

			if ("2".equals(taskInfo.getState())) {
				LocalDate finishDate = taskInfo.getFinishTime().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
				if (finishDate.isBefore(endDate)) {
					endDate = finishDate;
				}
			}

			// 确保包括开始和结束日期在内的每一天都被计入
			for (LocalDate date = startDate;
				 !date.isAfter(endDate);
				 	date = date.plusDays(1)) {
				Map<String, Object> dataMap = new HashMap<>();
				dataMap.put("id", String.valueOf(taskInfo.getId()));
				dataMap.put("title", taskInfo.getTitle());
				dataMap.put("state", taskInfo.getState());
				dataMap.put("priority", taskInfo.getPriority());
				resultMap.computeIfAbsent(date, k -> new ArrayList<>()).add(dataMap);
			}
		}
		return resultMap;
	}

	/**
	 * 查询待办事项列表
	 *
	 * @param title 标题
	 * @param state 完成状态
	 * @param priority 优先级
	 * @param createdBy 创建者
	 * @return 待办事项集合
     */
	@Override
	public List<SysSchedule> selectList(String title, String state, String priority, Long createdBy){
		return scheduleMapper.selectList(title,state,priority,createdBy);
	}
	
    /**
     * 新增待办事项
     * 
     * @param taskInfo 待办事项信息
     * @return 结果
     */
	@Override
	public boolean insert(SysSchedule taskInfo){
		if (taskInfo.getId() == null) {
			taskInfo.setId(IdUtils.nextId());
		}
		taskInfo.setState("0");
	    return scheduleMapper.insert(taskInfo) > 0;
	}
	
	/**
     * 修改待办事项
     * 
     * @param taskInfo 待办事项信息
     * @return 结果
     */
	@Override
	public boolean update(SysSchedule taskInfo){
	    return scheduleMapper.updateById(taskInfo) > 0;
	}

	/**
	 * 批量完成待办事项对象
	 *
	 * @param ids 需要完成的数据ID
	 * @return 结果
	 */
	@Override
	public boolean finishByIds(Long[] ids) {
		return scheduleMapper.finishByIds(ids) > 0;
	}

	/**
     * 批量删除待办事项对象
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	@Override
	public boolean deleteByIds(Long[] ids){
		return scheduleMapper.deleteByIds(ids) > 0;
	}
	
}
