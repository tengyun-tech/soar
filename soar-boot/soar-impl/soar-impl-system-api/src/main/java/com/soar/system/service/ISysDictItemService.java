package com.soar.system.service;

import com.soar.system.domain.SysDictItem;
import java.util.List;

/**
 * 字典明细 Service接口
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
public interface ISysDictItemService {
	
	/**
     * 查询字典明细信息
     * 
     * @param id 字典明细ID
     * @return 字典明细信息
     */
	SysDictItem selectById(Long id);
	
	/**
     * 查询字典明细列表
     *
	 * @param dictId 字典ID
	 * @param itemCode 编码
	 * @param itemName 名称
	 * @param parentId 上级ID
	 * @param status 状态
     * @return 字典明细集合
     */
	List<SysDictItem> selectList(Long dictId,String itemCode,String itemName,String parentId,Integer status);
	
	/**
     * 新增字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	boolean insert(SysDictItem sysDictItem);
	
	/**
     * 修改字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	boolean update(SysDictItem sysDictItem);
	
	/**
     * 保存字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	boolean save(SysDictItem sysDictItem);
	
	/**
     * 删除字典明细信息
     * 
     * @param id 字典明细ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除字典明细信息
     * 
     * @param ids 需要删除的字典明细ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
