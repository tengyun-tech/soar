package com.soar.system.mapper;

import com.soar.system.domain.SysArea;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 地区 数据层
 * 
 * @author admin
 * @date 2025/01/12 20:27
 */
@Mapper
public interface SysAreaMapper {

	/**
     * 查询地区信息
     * 
     * @param id 地区ID
     * @return 地区信息
     */
	SysArea selectById(Integer id);
	
	/**
     * 查询地区列表
     *
	 * @param code 地区编码
	 * @param name 地区名称
	 * @param level 地区等级 分省市区
	 * @param ancestors 祖籍ID列表
	 * @param ancestorsName 祖籍名列表
	 * @param parentId 父id
     * @return 地区集合
     */
	List<SysArea> selectList( @Param("code") Integer code, @Param("name") String name, @Param("level") Integer level, @Param("ancestors") String ancestors, @Param("ancestorsName") String ancestorsName, @Param("parentId") Integer parentId);

	/**
	 * 根据完整区划名称链路查询区划代码
	 *
	 * @param ancestorsName 祖级名称链路
	 * @return 区划代码
	 */
	String selectCodeByAncestorsName(@Param("ancestorsName") String ancestorsName);
	
	/**
     * 新增地区
     * 
     * @param sysArea 地区信息
     * @return 结果
     */
	int insert(SysArea sysArea);
	
	/**
     * 修改地区
     * 
     * @param sysArea 地区信息
     * @return 结果
     */
	int updateById(SysArea sysArea);
	
	/**
     * 删除地区
     * 
     * @param id 地区ID
     * @return 结果
     */
	int deleteById(Integer id);
	
	/**
     * 批量删除地区
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Integer[] ids);
	
}