package com.soar.system.service;

import com.soar.system.domain.SysDiskFolder;

import java.util.List;

/**
 * 系统文件目录 Service接口
 * 
 * @author apple
 * @date 2023/05/27 10:31
 */
public interface ISysDiskFolderService {
	
	/**
     * 查询系统文件目录信息
     * 
     * @param id 系统文件目录ID
     * @return 系统文件目录信息
     */
	SysDiskFolder selectById(Long id);
	
	/**
     * 查询系统文件目录列表
     *
	 * @param pid 上级目录
	 * @param name 目录名称
     * @return 系统文件目录集合
     */
	List<SysDiskFolder> selectList(Long pid,String name);
	
	/**
     * 新增系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	boolean insert(SysDiskFolder sysDiskFolder);
	
	/**
     * 修改系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	boolean update(SysDiskFolder sysDiskFolder);
	
	/**
     * 保存系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	boolean save(SysDiskFolder sysDiskFolder);
	
	/**
     * 删除系统文件目录信息
     * 
     * @param id 系统文件目录ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统文件目录信息
     * 
     * @param uids 需要删除的系统文件目录ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
