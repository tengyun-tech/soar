package com.soar.system.service;

import com.soar.system.domain.SysOrg;
import java.util.List;

/**
 * 系统机构 Service接口
 * 
 * @author admin
 * @date 2026/03/28 09:52
 */
public interface ISysOrgService {
	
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
	List<SysOrg> selectList(String orgCode,String orgName,Long parentId,Integer level,Integer status);
	
	/**
     * 新增系统机构
     * 
     * @param sysOrg 系统机构信息
     * @return 结果
     */
	boolean insert(SysOrg sysOrg);
	
	/**
     * 修改系统机构
     * 
     * @param sysOrg 系统机构信息
     * @return 结果
     */
	boolean update(SysOrg sysOrg);
	
	/**
     * 保存系统机构
     * 
     * @param sysOrg 系统机构信息
     * @return 结果
     */
	boolean save(SysOrg sysOrg);
	
	/**
     * 删除系统机构信息
     * 
     * @param id 系统机构ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除系统机构信息
     * 
     * @param ids 需要删除的系统机构ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);
	
}
