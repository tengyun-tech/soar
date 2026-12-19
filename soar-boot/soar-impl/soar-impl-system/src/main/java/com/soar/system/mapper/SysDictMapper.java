package com.soar.system.mapper;

import com.soar.system.domain.SysDict;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 字典分类 数据层
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@Mapper
public interface SysDictMapper {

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
	List<SysDict> selectList( @Param("dictCode") String dictCode, @Param("dictName") String dictName, @Param("status") Integer status);
	
	/**
     * 新增字典分类
     * 
     * @param sysDict 字典分类信息
     * @return 结果
     */
	int insert(SysDict sysDict);
	
	/**
     * 修改字典分类
     * 
     * @param sysDict 字典分类信息
     * @return 结果
     */
	int updateById(SysDict sysDict);
	
	/**
     * 删除字典分类
     * 
     * @param id 字典分类ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除字典分类
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);

    SysDict selectByCode(String dictCode);
}