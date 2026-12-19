package com.soar.system.service;


import com.soar.system.domain.SysUser;

import java.util.List;

/**
 * 地区 Service接口
 *
 * @author admin
 * @date 2024/11/06 10:35
 */
public interface ISysUserService {

    /**
     * 查询用户信息
     *
     * @param userName 用户账号
     * @return 用户信息
     */
    SysUser selectByUserName(String userName);

    /**
     * 查询用户信息
     *
     * @param phone
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/8 09:14
     */
    SysUser selectByPhone(String phone);

    /**
     * 根据邮箱查询用户
     *
     * @param email
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/11 11:04
     */
    SysUser selectByEmail(String email);

    /**
     * 查询用户信息
     *
     * @param id
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/8 09:15
     */
    SysUser selectById(Long id);

    /**
     * 感觉单点用户查询
     *
     * @param ssoUser 单点用户ID
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     */
    SysUser selectBySsoUser(String ssoUser);

    /**
     * 查询用户列表
     *
     * @param userName    用户账号
     * @param name        名称
     * @param orgId       机构ID
     * @param deptId      科室ID
     * @param deptName    科室名称
     * @param sex         性别
     * @param status      状态
     * @param phoneNumber 手机号
     * @param delFlag     删除标志
     * @param userType    用户类型
     * @return java.util.List<com.soar.system.domain.SysUser>
     * @author Tengyun Tech
     * @date 2024/11/8 09:16
     */
    List<SysUser> selectList(String userName, String name, Long orgId, Long deptId,
                             String deptName, Integer sex, Integer status,
                             String phoneNumber, Integer delFlag, String userType);

    /**
     * 查询用户列表
     *
     * @param userName    用户账号
     * @param name        名称
     * @param orgId       机构ID
     * @param deptId      科室ID
     * @param deptName    科室名称
     * @param sex         性别
     * @param status      状态
     * @param phoneNumber 手机号
     * @param delFlag     删除标志
     * @param userType    用户类型
     * @param deptIds     可查询科室ID集合
     * @return java.util.List<com.soar.system.domain.SysUser>
     */
    List<SysUser> selectList(String userName, String name, Long orgId, Long deptId,
                             String deptName, Integer sex, Integer status,
                             String phoneNumber, Integer delFlag, String userType, List<Long> deptIds);

    /**
     * 根据部门查询用户列表
     *
     * @param deptIds 科室ID集合
     * @return java.util.List<com.soar.system.domain.SysUser>
     * @author Tengyun Tech
     * @date 2024/11/11 14:54
     */
    List<SysUser> selectByDept(Long[] deptIds);

    /**
     * 新增用户
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    boolean insert(SysUser sysUser);

    /**
     * 批量插入用户
     *
     * @param userList 用户集合
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 11:25
     */
    boolean insert(List<SysUser> userList);

    /**
     * 修改用户
     *
     * @param sysUser       用户信息
     * @param updateCascate 是否关联更新角色，岗位等信息
     * @return 结果
     */
    boolean update(SysUser sysUser, boolean updateCascate);

    /**
     * 保存用户，根据id判断是插入还是更新
     *
     * @param sysUser
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/8 09:32
     */
    boolean save(SysUser sysUser);

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 结果
     */
    boolean deleteById(Long id, boolean force);

    /**
     * 批量删除用户
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(Long[] ids, boolean force);

    /**
     * 检查用户是否被占用
     *
     * @param id
     * @param userName
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 10:59
     */
    boolean checkUserNameUnique(Long id, String userName);

    /**
     * 检查手机号是否被占用
     *
     * @param id
     * @param phone
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 11:01
     */
    boolean checkPhoneUnique(Long id, String phone);

    /**
     * 检查邮箱是否被占用
     *
     * @param id
     * @param email
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 11:03
     */
    boolean checkEmailUnique(Long id, String email);

    /**
     * 验证密码
     *
     * @param user
     * @param password
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/12 09:57
     */
    boolean verifyPassword(SysUser user, String password);

    /**
     * 重置密码
     *
     * @param userId
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/12 09:47
     */
    boolean resetUserPwd(Long userId);

    /**
     * 销毁账号
     *
     * @param id
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/12 09:47
     */
    boolean destroy(Long id);

    /**
     * 修改密码
     *
     * @param user
     * @param oldPassWord
     * @param newPassWord
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/1/7 12:21
     */
    boolean modifyPassword(SysUser user, String oldPassWord, String newPassWord);

    /**
     * 用户注册
     *
     * @param user
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/1/10 09:42
     */
    boolean logon(SysUser user) throws Exception;

    /**
     * 通过手机进行用户注册
     *
     * @param user
     * @param code
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/1/10 09:42
     */
    boolean logonPhone(SysUser user, String code) throws Exception;

    /**
     * 创建用户
     *
     * @param externalId 外部唯一ID
     * @param username 登录账号
     * @param name     中文名称
     * @param email    邮箱
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2025/12/13 19:57
     */
    SysUser newUser(String externalId, String username, String name, String email);
}
