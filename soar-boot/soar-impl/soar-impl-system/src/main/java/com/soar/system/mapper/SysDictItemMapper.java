package com.soar.system.mapper;

import com.soar.system.domain.SysDictItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 字典明细 数据层
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@Mapper
public interface SysDictItemMapper {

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
	List<SysDictItem> selectList( @Param("dictId") Long dictId, @Param("itemCode") String itemCode, @Param("itemName") String itemName, @Param("parentId") String parentId, @Param("status") Integer status);
	
	/**
     * 新增字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	int insert(SysDictItem sysDictItem);
	
	/**
     * 修改字典明细
     * 
     * @param sysDictItem 字典明细信息
     * @return 结果
     */
	int updateById(SysDictItem sysDictItem);
	
	/**
     * 删除字典明细
     * 
     * @param id 字典明细ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除字典明细
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

    List<SysDictItem> selectByDictId(Long dictId);
}