package com.soar.system.mapper;


import com.soar.system.domain.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色表 数据层
 *
 * @author apple
 * @date 2022/03/23
 */
@Mapper
public interface SysRoleMapper {
    /**
     * 根据条件分页查询角色数据
     *
     * @param roleName 角色名称
     * @param roleKey  角色KEY
     * @param status   角色状态
     * @return 角色类别
     */
    List<SysRole> selectList(@Param("roleName") String roleName, @Param("roleKey") String roleKey, @Param("status") Integer status);

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<SysRole> selectByUserId(Long userId);

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    SysRole selectById(Long roleId);

    /**
     * 通过角色ID删除角色
     *
     * @param roleId 角色ID
     * @return 结果
     */
    int deleteById(Long roleId);

    /**
     * 批量角色用户信息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids);

    /**
     * 修改角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    int update(SysRole role);

    /**
     * 新增角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    int insert(SysRole role);

    /**
     * 校验角色名称是否唯一
     *
     * @param roleName 角色名称
     * @return 角色信息
     */
    List<SysRole> checkRoleNameUnique(String roleName);

    /**
     * 校验角色权限是否唯一
     *
     * @param roleKey 角色权限
     * @return 角色信息
     */
    List<SysRole> checkRoleKeyUnique(String roleKey);

    SysRole selectByRoleKey(String roleKey);
}
