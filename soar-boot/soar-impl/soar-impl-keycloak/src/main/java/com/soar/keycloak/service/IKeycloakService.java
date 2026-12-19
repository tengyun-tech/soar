package com.soar.keycloak.service;

import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;

import java.util.List;
import java.util.Map;

public interface IKeycloakService {
    /**
     * 创建用户
     *
     * @param username  账号
     * @param email     邮箱
     * @param firstName 名
     * @param lastName  姓
     * @param password  密码
     * @return java.lang.String 用户ID
     * @author Tengyun Tech
     */
    String createUser(String username, String email, String firstName, String lastName, String password);

    /**
     * 查询用户列表
     *
     * @param pageNo   页码从1开始
     * @param pageSize 页大小
     * @param username 账号
     * @return java.util.List<org.keycloak.representations.idm.UserRepresentation>
     * @author Tengyun Tech
     */
    List<UserRepresentation> listUsers(Integer pageNo, Integer pageSize, String username);

    /**
     * 更新用户（示例：启用/禁用）
     *
     * @param userId    用户ID
     * @param username  账号
     * @param email     邮箱
     * @param firstName 名
     * @param lastName  姓
     * @param enabled   启用/禁用
     * @author Tengyun Tech
     */
    void updateUser(String userId, String username, String email, String firstName, String lastName, boolean enabled);

    /**
     * 删除用户
     *
     * @param userId 用户ID
     * @author Tengyun Tech
     */
    void deleteUser(String userId);

    /**
     * 分配角色（示例：realm 角色）
     *
     * @param userId   用户ID
     * @param roleName 角色名称
     * @author Tengyun Tech
     */
    void assignRealmRole(String userId, String roleName);

    /**
     * 重置密码
     *
     * @param userId 用户ID
     * @author Tengyun Tech
     */
    void resetPassword(String userId);

    /**
     * 修改密码
     *
     * @param token 用户token
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @author Tengyun Tech
     */
    void modifyPassword(String token, String oldPassword, String newPassword);

    /**
     * 查询角色列表
     *
     * @param pageNo   页码，从1开始
     * @param pageSize 页大小
     * @param roleName 角色名称
     * @return java.util.List<org.keycloak.representations.idm.RoleRepresentation>
     * @author Tengyun Tech
     */
    List<RoleRepresentation> realmRoleList(Integer pageNo, Integer pageSize, String roleName);

    /**
     * 创建Realm角色
     *
     * @param roleName    角色名称
     * @param description 角色描述
     * @param attrs       属性
     * @return org.keycloak.representations.idm.RoleRepresentation
     * @author Tengyun Tech
     */
    RoleRepresentation createRealmRole(String roleName, String description, Map<String, List<String>> attrs);

    /**
     * 删除Realm角色
     *
     * @param roleName 角色名称
     * @author Tengyun Tech
     */
    void deleteRealmRole(String roleName);
}
