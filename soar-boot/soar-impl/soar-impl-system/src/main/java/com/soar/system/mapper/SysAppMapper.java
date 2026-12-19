package com.soar.system.mapper;

import com.soar.system.domain.SysApp;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 应用程序 数据层
 * 
 * @author Tengyun Tech
 * @date 2022-06-29
 */
@Mapper
public interface SysAppMapper {

	/**
     * 查询应用程序信息
     * 
     * @param id 应用程序ID
     * @return 应用程序信息
     */
	SysApp selectById(Long id);
	
	/**
     * 查询应用程序列表
     * 
     * @param sysApp 应用程序信息
     * @return 应用程序集合
     */
	List<SysApp> selectList(SysApp sysApp);
	
	/**
     * 新增应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	int insert(SysApp sysApp);
	
	/**
     * 修改应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	int updateById(SysApp sysApp);
	
	/**
     * 删除应用程序
     * 
     * @param id 应用程序ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除应用程序
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

	/**
	 * 查询应用程序信息
	 *
	 * @param appid
	 * @return 应用程序信息
	 */
	SysApp selectByAppid(String appid);
	
}