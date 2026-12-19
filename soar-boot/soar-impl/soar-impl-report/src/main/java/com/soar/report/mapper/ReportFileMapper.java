package com.soar.report.mapper;

import com.soar.report.domain.ReportFile;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 报表 数据层
 * 
 * @author teyu
 * @date 2022-07-22
 */
@Mapper
public interface ReportFileMapper {

	/**
     * 查询报表信息
     * 
     * @param id 报表ID
     * @return 报表信息
     */
	ReportFile selectById(Long id);

	/**
	 * 查询报表信息
	 *
	 * @param name 报表名称
	 * @return 报表信息
	 */
	ReportFile selectByName(String name);
	
	/**
     * 查询报表列表
     * 
     * @param reportFile 报表信息
     * @return 报表集合
     */
	List<ReportFile> selectList(ReportFile reportFile);
	
	/**
     * 新增报表
     * 
     * @param reportFile 报表信息
     * @return 结果
     */
	int insert(ReportFile reportFile);
	
	/**
     * 修改报表
     * 
     * @param reportFile 报表信息
     * @return 结果
     */
	int updateById(ReportFile reportFile);
	
	/**
     * 删除报表
     * 
     * @param id 报表ID
     * @return 结果
     */
	int deleteById(Long id);

	/**
	 * 删除报表
	 *
	 * @param name 报表名称
	 * @return
	 */
	int deleteByName(String name);

	/**
     * 批量删除报表
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int batchDelete(Long[] ids);

	/**
	 * 根据代码查询
	 *
	* @param code
	 * @return com.soar.report.domain.ReportFile
	 * @author Tengyun Tech
	 * @date 2024/1/18 23:33
	 */
    ReportFile selectByCode(String code);
}