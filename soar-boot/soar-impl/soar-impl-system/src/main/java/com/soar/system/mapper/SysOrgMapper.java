package com.soar.system.mapper;

import com.soar.system.domain.SysOrg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统机构 数据层
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
@Mapper
public interface SysOrgMapper {

	/**
     * 查询系统机构信息
     * 
     * @param id 系统机构ID
     * @return 系统机构信息
     */
	SysOrg selectById(Long id);
	
	/**
     * 查询系统机构列表
     *
	 * @param orgCode 机构编码
	 * @param orgName 机构名称
	 * @param parentId 上级机构
	 * @param level 层级，从1开始
	 * @param status 启用/禁用
     * @return 系统机构集合
     */
	List<SysOrg> selectList( @Param("orgCode") String orgCode, @Param("orgName") String orgName, @Param("parentId") Long parentId, @Param("level") Integer level, @Param("status") Integer status);
	
	/**
     * 新增系统机构
     * 
     * @param sysOrg 系统机构信息
     * @return 结果
     */
	int insert(SysOrg sysOrg);
	
	/**
     * 修改系统机构
     * 
     * @param sysOrg 系统机构信息
     * @return 结果
     */
	int updateById(SysOrg sysOrg);
	
	/**
     * 删除系统机构
     * 
     * @param id 系统机构ID
     * @return 结果
     */
	int deleteById(Long id);
	
	/**
     * 批量删除系统机构
     * 
     * @param ids 需要删除的数据ID
     * @return 结果
     */
	int deleteByIds(Long[] ids);
	
}