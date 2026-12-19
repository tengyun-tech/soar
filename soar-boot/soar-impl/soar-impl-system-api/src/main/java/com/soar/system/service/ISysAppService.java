package com.soar.system.service;

import com.soar.system.domain.SysApp;

import java.util.List;
import java.util.Map;

/**
 * 应用程序 Service接口
 * 
 * @author Tengyun Tech
 * @date 2022-06-29
 */
public interface ISysAppService {
	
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
	boolean insert(SysApp sysApp);
	
	/**
     * 修改应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	boolean update(SysApp sysApp);
	
	/**
     * 保存应用程序
     * 
     * @param sysApp 应用程序信息
     * @return 结果
     */
	boolean save(SysApp sysApp);
	
	/**
     * 删除应用程序信息
     * 
     * @param id 应用程序ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除应用程序信息
     * 
     * @param ids 需要删除的应用程序ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	 * 查询应用程序信息
	 *
	 * @param appid
	 * @return 应用程序信息
	 */
	SysApp selectByAppid(String appid);

	/**
	 * 生成公私钥
	 *
	 * @return java.lang.String[]
	 * @author Tengyun Tech
	 * @date 2024/2/3 19:22
	 */
	Map<String, String> genkey();
	
}
