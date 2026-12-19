package com.soar.system.mapper;

import com.soar.system.domain.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 数据层
 *
 * @author admin
 * @date 2024/11/06 10:35
 */
@Mapper
public interface SysUserMapper {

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
     * @param phone 手机号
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
     * @date 2024/11/11 11:05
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
     * @param deptId     科室UID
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
    List<SysUser> selectList(@Param("userName") String userName, @Param("name") String name, @Param("orgId")Long orgId, @Param("deptId") Long deptId,
                             @Param("deptName") String deptName, @Param("sex") Integer sex, @Param("status") Integer status,
                             @Param("phoneNumber") String phoneNumber, @Param("delFlag") Integer delFlag, @Param("userType") String userType,
                             @Param("deptIds") List<Long> deptIds);
    /**
     * 根据部门查询用户列表
     *
    * @param deptIds 科室ID集合
     * @return java.util.List<com.soar.system.domain.SysUser>
     * @author Tengyun Tech
     * @date 2024/11/11 14:56
     */
    List<SysUser> selectByDept(Long[] deptIds);
    /**
     * 新增用户
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    int insert(SysUser sysUser);

    /**
     * 修改用户
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    int update(SysUser sysUser);

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 结果
     */
    int deleteById(@Param("id") Long id, @Param("force") boolean force);

    /**
     * 批量删除用户
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteByIds(@Param("ids") Long[] ids, @Param("force") boolean force);

}
