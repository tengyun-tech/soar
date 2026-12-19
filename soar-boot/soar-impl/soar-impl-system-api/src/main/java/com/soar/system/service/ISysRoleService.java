package com.soar.system.service;

import com.soar.system.domain.SysRole;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 角色业务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysRoleService {


    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    Set<String> selectRoleKeys(Long userId);

    /**
     * 根据条件分页查询角色数据
     * @param roleName
     * @param roleKey
     * @param status
     * @return
     */
    List<SysRole> selectList(String roleName, String roleKey, Integer status);

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    boolean insert(SysRole role);

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    boolean update(SysRole role);

    /**
     * 批量删除角色信息
     *
     * @param ids 角色UID列表
     * @return 结果
     */
    boolean deleteByIds(Long[] ids);

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    SysRole selectById(Long roleId);
    /**
     * 通过角色ID查询角色使用数量
     *
     * @param roleId 角色ID
     * @return 结果
     */
    int countUsedByRoleId(Long roleId);

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户UID
     * @return 角色列表
     */
    Map<String, Object> selectMapByUserId(Long userId);
    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> selectByUserId(Long userId);


    /**
     * 校验角色名称是否唯一
     * @param id
     * @param roleName
     * @return
     */
    boolean checkRoleNameUnique(Long id, String roleName);

    /**
     * 校验角色权限是否唯一
     * @param id
     * @param roleKey
     * @return
     */
    boolean checkRoleKeyUnique(Long id, String roleKey);
}
