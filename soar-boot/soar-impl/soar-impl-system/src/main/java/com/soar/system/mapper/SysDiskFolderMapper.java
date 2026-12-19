package com.soar.system.mapper;

import com.soar.system.domain.SysDiskFolder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统文件目录 数据层
 * 
 * @author apple
 * @date 2023/05/27 10:31
 */
@Mapper
public interface SysDiskFolderMapper {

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
	List<SysDiskFolder> selectList( @Param("pid") Long pid, @Param("name") String name);
	
	/**
     * 新增系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	int insert(SysDiskFolder sysDiskFolder);
	
	/**
     * 修改系统文件目录
     * 
     * @param sysDiskFolder 系统文件目录信息
     * @return 结果
     */
	int updateById(SysDiskFolder sysDiskFolder);
	
	/**
     * 删除系统文件目录
     * 
     * @param id 系统文件目录ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统文件目录
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);
	
}
