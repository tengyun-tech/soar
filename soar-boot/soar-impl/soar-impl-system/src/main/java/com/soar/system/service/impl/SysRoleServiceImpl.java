package com.soar.system.service.impl;

import com.soar.core.exception.business.BusinessException;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.system.domain.SysRole;
import com.soar.system.domain.SysRoleMenu;
import com.soar.system.mapper.SysRoleMapper;
import com.soar.system.mapper.SysRoleMenuMapper;
import com.soar.system.mapper.SysUserRoleMapper;
import com.soar.system.service.ISysRoleService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 角色 业务层处理
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {
    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysUserRoleMapper userRoleMapper;

    public SysRoleServiceImpl(SysRoleMapper roleMapper, SysRoleMenuMapper roleMenuMapper, SysUserRoleMapper userRoleMapper) {
        this.roleMapper = roleMapper;
        this.roleMenuMapper = roleMenuMapper;
        this.userRoleMapper = userRoleMapper;
    }

    /**
     * 根据用户UID查询权限
     *
     * @param userId 用户ID
     * @return 权限列表
     */
    @Override
    public Set<String> selectRoleKeys(Long userId) {
        List<SysRole> perms = roleMapper.selectByUserId(userId);
        Set<String> permsSet = new HashSet<>();
        for (SysRole perm : perms) {
            permsSet.addAll(Arrays.asList(perm.getRoleKey().trim().split(",")));
        }
        return permsSet;
    }

    /**
     * 根据条件分页查询角色数据
     *
     * @param roleName
     * @param roleKey
     * @param status
     * @return
     */
    @Override
    public List<SysRole> selectList(String roleName, String roleKey, Integer status) {
        return roleMapper.selectList(roleName, roleKey, status);
    }

    /**
     * 新增保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    @CacheEvict(value = "SysRoleMenuServiceImpl", allEntries = true)
    public boolean insert(SysRole role) {
        // 新增角色信息
        role.setId(null);
        if (role.getId() == null) {
            role.setId(IdUtils.nextId());
        }
        roleMapper.insert(role);
        return insertRoleMenu(role) > 0;
    }

    /**
     * 修改保存角色信息
     *
     * @param role 角色信息
     * @return 结果
     */
    @Override
    @CacheEvict(value = "SysRoleMenuServiceImpl", allEntries = true)
    public boolean update(SysRole role) {
        // 修改角色信息
        if (roleMapper.update(role) > 0) {
            // 删除角色与菜单关联
            roleMenuMapper.deleteByRoleId(role.getId());
            return insertRoleMenu(role) > 0;
        }
        return false;
    }

    @Override
    @CacheEvict(value = "SysRoleMenuServiceImpl", allEntries = true)
    public boolean deleteByIds(Long[] ids) {
        for (Long roleId : ids) {
            SysRole role = selectById(roleId);
            if (countUsedByRoleId(role.getId()) > 0) {
                throw new BusinessException(String.format("%1$s已分配,不能删除", role.getRoleName()));
            }
        }
        return roleMapper.deleteByIds(ids) > 0;
    }


    /**
     * 新增角色菜单信息
     *
     * @param role 角色对象
     */
    private int insertRoleMenu(SysRole role) {
        int rows = 1;
        // 新增角色菜单管理
        List<SysRoleMenu> list = new ArrayList<>();
        if (role != null && role.getMenuIds() != null) {
            for (Long menuId : role.getMenuIds()) {
                SysRoleMenu rm = new SysRoleMenu();
                rm.setRoleId(role.getId());
                rm.setMenuId(menuId);
                list.add(rm);
            }
        }
        if (!list.isEmpty()) {
            rows = roleMenuMapper.batchInsert(list);
        }
        return rows;
    }

    /**
     * 通过角色ID查询角色
     *
     * @param roleId 角色ID
     * @return 角色对象信息
     */
    @Override
    public SysRole selectById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    public int countUsedByRoleId(Long roleId) {
        return userRoleMapper.countUsedByRoleId(roleId);
    }

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户UID
     * @return 角色列表
     */
    @Override
    public Map<String, Object> selectMapByUserId(Long userId) {
        Map<String, Object> map = new HashMap<>(2);
        map.put("roles", roleMapper.selectList(null, null, 0));
        if (StringUtils.isNotNull(userId)) {
            List<SysRole> sysRoles = selectByUserId(userId);
            List<Long> roleIds = new ArrayList<>();
            List<String> roleNames = new ArrayList<>();
            for (SysRole role : sysRoles) {
                roleIds.add(role.getId());
                roleNames.add(role.getRoleName());
            }
            map.put("roleIds", roleIds);
            map.put("roleNames", roleNames);
        }
        return map;
    }

    /**
     * 根据用户ID查询角色
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<SysRole> selectByUserId(Long userId) {
        return roleMapper.selectByUserId(userId);
    }

    /**
     * 校验角色名称是否唯一
     *
     * @param id
     * @param roleName
     * @return
     */
    @Override
    public boolean checkRoleNameUnique(Long id, String roleName) {
        long roleId = StringUtils.isNull(id) ? -1L : id;
        List<SysRole> roleList = roleMapper.checkRoleNameUnique(roleName);
        if (roleList != null) {
            for (SysRole sysRole : roleList) {
                if (StringUtils.isNotNull(sysRole) && sysRole.getId() != roleId) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 校验角色权限是否唯一
     *
     * @param id
     * @param roleKey
     */
    @Override
    public boolean checkRoleKeyUnique(Long id, String roleKey) {
        long roleId = StringUtils.isNull(id) ? -1L : id;
        List<SysRole> roleList = roleMapper.checkRoleKeyUnique(roleKey);
        if (roleList != null) {
            for (SysRole sysRole : roleList) {
                if (StringUtils.isNotNull(sysRole) && sysRole.getId() != roleId) {
                    return false;
                }
            }
        }
        return true;
    }
}
