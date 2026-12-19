package com.soar.system.service;

import com.soar.system.domain.SysDict;
import java.util.List;

/**
 * 字典分类 Service接口
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
public interface ISysDictService {
	
	/**
     * 查询字典分类信息
     * 
     * @param id 字典分类ID
     * @return 字典分类信息
     */
	SysDict selectById(Long id);
	
	/**
     * 查询字典分类列表
     *
	 * @param dictCode 字典编码
	 * @param dictName 字典名称
	 * @param status 状态
     * @return 字典分类集合
     */
	List<SysDict> selectList(String dictCode,String dictName,Integer status);
	
	/**
     * 新增字典分类
     * 
     * @param sysDict 字典分类信息
     * @return 结果
     */
	boolean insert(SysDict sysDict);
	
	/**
     * 修改字典分类
     * 
     * @param sysDict 字典分类信息
     * @return 结果
     */
	boolean update(SysDict sysDict);
	
	/**
     * 保存字典分类
     * 
     * @param sysDict 字典分类信息
     * @return 结果
     */
	boolean save(SysDict sysDict);
	
	/**
     * 删除字典分类信息
     * 
     * @param id 字典分类ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除字典分类信息
     * 
     * @param ids 需要删除的字典分类ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	 * 根据字典编码查询
	 *
	* @param dictCode 字典编码
	 * @return com.soar.system.domain.SysDict
	 * @author Tengyun Tech
	 * @date 2026/3/28 19:26
	 */
    SysDict selectByCode(String dictCode);
}
