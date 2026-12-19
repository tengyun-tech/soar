package com.soar.system.service;

import com.soar.system.domain.SysMenuAccess;

import java.util.List;

/**
 * 菜单访问 Service接口
 * 
 * @author Tengyun Tech
 * @date 2024/02/06 20:55
 */
public interface ISysMenuAccessService {
	
	/**
     * 查询菜单访问信息
     * 
     * @param id 菜单访问ID
     * @return 菜单访问信息
     */
	SysMenuAccess selectById(Long id);
	
	/**
     * 查询菜单访问列表
     *
	 * @param userId 用户
	 * @param menuId 菜单UID
     * @return 菜单访问集合
     */
	List<SysMenuAccess> selectList(Long userId,Long menuId);
	
	/**
     * 新增菜单访问
     * 
     * @param sysMenuAccess 菜单访问信息
     * @return 结果
     */
	boolean insert(SysMenuAccess sysMenuAccess);
	
	/**
     * 修改菜单访问
     * 
     * @param sysMenuAccess 菜单访问信息
     * @return 结果
     */
	boolean update(SysMenuAccess sysMenuAccess);
	
	/**
     * 保存菜单访问
     * 
     * @param sysMenuAccess 菜单访问信息
     * @return 结果
     */
	boolean save(SysMenuAccess sysMenuAccess);
	
	/**
     * 删除菜单访问信息
     * 
     * @param id 菜单访问ID
     * @return 结果
     */
	boolean deleteById(Long id);
	
	/**
     * 批量删除菜单访问信息
     * 
     * @param ids 需要删除的菜单访问ID
     * @return 结果
     */
	boolean deleteByIds(Long[] ids);

	/**
	 * 查询使用最频繁的菜单
	 *
	 * @param userId
	 * @return java.util.List<com.soar.system.domain.SysMenuAccess>
	 * @author Tengyun Tech
	 * @date 2024/2/7 01:06
	 */
	List<SysMenuAccess> frequently(Long userId);
}
