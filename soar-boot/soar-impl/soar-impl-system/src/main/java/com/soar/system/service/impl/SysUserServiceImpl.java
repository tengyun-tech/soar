package com.soar.system.service.impl;

import com.github.pagehelper.util.StringUtil;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.constants.Constants;
import com.soar.core.exception.business.BusinessException;
import com.soar.sms.ISmsService;
import com.soar.system.domain.SysRole;
import com.soar.system.domain.SysUserPost;
import com.soar.system.domain.SysUserRole;
import com.soar.system.enums.ParamKey;
import com.soar.system.mapper.SysRoleMapper;
import com.soar.system.service.ISysParamService;
import com.soar.util.IdUtils;
import com.soar.util.StringUtils;
import com.soar.util.spring.SpringUtils;
import com.soar.crypto.PasswordEncoder;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.system.domain.SysUser;
import com.soar.system.mapper.SysUserMapper;
import com.soar.system.mapper.SysUserPostMapper;
import com.soar.system.mapper.SysUserRoleMapper;
import com.soar.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 用户 服务层实现
 *
 * @author admin
 * @date 2024/11/06 10:35
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class SysUserServiceImpl implements ISysUserService {

    private final SysUserMapper sysUserMapper;
    private final ISysParamService sysParamService;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysUserPostMapper userPostMapper;
    private final PhoneKaptchaImpl phoneKaptchaImpl;
    private final SysRoleMapper sysRoleMapper;
    private final SysUserPostMapper sysUserPostMapper;
    private final ISysParamService configService;

    /**
     * 查询用户信息
     *
     * @param userName
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/8 09:26
     */
    @Override
    public SysUser selectByUserName(String userName) {
        return sysUserMapper.selectByUserName(userName);
    }

    /**
     * 查询用户信息
     *
     * @param phone
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/8 09:27
     */
    @Override
    public SysUser selectByPhone(String phone) {
        return sysUserMapper.selectByPhone(phone);
    }

    /**
     * 根据邮箱查询用户
     *
     * @param email
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/11 11:04
     */
    @Override
    public SysUser selectByEmail(String email) {
        return sysUserMapper.selectByEmail(email);
    }

    /**
     * 查询用户信息
     *
     * @param id
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     * @date 2024/11/8 09:27
     */
    @Override
    public SysUser selectById(Long id) {
        return sysUserMapper.selectById(id);
    }

    /**
     * 感觉单点用户查询
     *
     * @param ssoUser 单点用户ID
     * @return com.soar.system.domain.SysUser
     * @author Tengyun Tech
     */
    @Override
    public SysUser selectBySsoUser(String ssoUser) {
        return sysUserMapper.selectBySsoUser(ssoUser);
    }

    /**
     * 查询地区列表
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
     * @return java.util.List<com.soar.sys.domain.SysUser>
     * @author Tengyun Tech
     * @date 2024/11/7 15:47
     */
    @Override
    public List<SysUser> selectList(String userName, String name, Long orgId, Long deptId,
                                    String deptName, Integer sex, Integer status,
                                    String phoneNumber, Integer delFlag, String userType) {
        return selectList(userName, name, orgId, deptId, deptName, sex, status, phoneNumber, delFlag, userType, null);
    }

    @Override
    public List<SysUser> selectList(String userName, String name, Long orgId, Long deptId,
                                    String deptName, Integer sex, Integer status,
                                    String phoneNumber, Integer delFlag, String userType, List<Long> deptIds) {
        return sysUserMapper.selectList(userName, name, orgId, deptId, deptName, sex, status, phoneNumber, delFlag, userType, deptIds);
    }

    /**
     * 根据部门查询用户列表
     *
     * @param deptIds
     * @return java.util.List<com.soar.system.domain.SysUser>
     * @author Tengyun Tech
     * @date 2024/11/11 14:55
     */
    @Override
    public List<SysUser> selectByDept(Long[] deptIds) {
        return sysUserMapper.selectByDept(deptIds);
    }

    /**
     * 新增用户
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    @Transactional
    @Override
    public boolean insert(SysUser sysUser) {
        if (sysUser.getCreatedAt() == null) sysUser.setCreatedAt(new Date());
        try {
            if (sysUser.getCreatedBy() == null) sysUser.setCreatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        if (sysUser.getId() == null) {
            sysUser.setId(IdUtils.nextId());
        }
        sysUser.setSalt(PasswordEncoder.randomSalt());
        sysUser.setPassword(PasswordEncoder.encode(getDefaultPassword(), sysUser.getSalt()));
        sysUser.setPasswordTime(new Date());
        sysUser.setUpdatedAt(sysUser.getCreatedAt());
        sysUser.setUpdatedBy(sysUser.getCreatedBy());
        if (sysUserMapper.insert(sysUser) <= 0) {
            return false;
        }
        SysRole role = sysRoleMapper.selectByRoleKey("common");
        if (role != null) {
            List<SysUserRole> roleList = new ArrayList<>();
            roleList.add(SysUserRole.builder().userId(sysUser.getId()).roleId(role.getId()).build());
            sysUserRoleMapper.deleteByUserId(sysUser.getId());
            sysUserRoleMapper.batchInsert(roleList);
        }
        return true;
    }

    /**
     * 批量插入用户
     *
     * @param userList
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 11:26
     */
    @Transactional(propagation = Propagation.REQUIRED)
    @Override
    public boolean insert(List<SysUser> userList) {
        for (SysUser sysUser : userList) {
            insert(sysUser);
        }
        return true;
    }

    /**
     * 修改用户
     *
     * @param sysUser       用户信息
     * @param updateCascate 是否关联更新角色，岗位等信息
     * @return 结果
     */
    @Override
    @Transactional
    public boolean update(SysUser sysUser, boolean updateCascate) {
        sysUser.setUpdatedAt(new Date());
        try {
            sysUser.setUpdatedBy(SecurityUtil.getUserId());
        } catch (Exception e) {
            log.error("未登录");
        }
        if (StringUtil.isEmpty(sysUser.getPassword())) {
            sysUser.setPassword(null);
        }
        if (StringUtils.isEmpty(sysUser.getSalt())) {
            sysUser.setSalt(null);
        }
        if (sysUserMapper.update(sysUser) > 0) {
            //处理角色
            sysUserRoleMapper.deleteByUserId(sysUser.getId());
            if (sysUser.getRoleIds() != null && sysUser.getRoleIds().length > 0) {
                List<SysUserRole> roles = new ArrayList<>();
                for (Long id : sysUser.getRoleIds()) {
                    roles.add(SysUserRole.builder().userId(sysUser.getId()).roleId(id).build());
                }
                sysUserRoleMapper.batchInsert(roles);
            }
            //处理岗位
            sysUserPostMapper.deleteByUserUserId(sysUser.getId());
            if (sysUser.getPostIds() != null && sysUser.getPostIds().length > 0) {
                List<SysUserPost> posts = new ArrayList<>();
                for (Long id : sysUser.getPostIds()) {
                    posts.add(SysUserPost.builder().userId(sysUser.getId()).postId(id).build());
                }
                sysUserPostMapper.batchInsert(posts);
            }

        }
        return true;
    }

    /**
     * 保存用户
     *
     * @param sysUser 用户信息
     * @return 结果
     */
    @Override
    public boolean save(SysUser sysUser) {
        Long id = sysUser.getId();
        if (StringUtils.isNotNull(id)) {
            return update(sysUser, true);
        }
        return insert(sysUser);
    }

    /**
     * 删除用户信息
     *
     * @param id    用户ID
     * @param force true-彻底删除，false-逻辑删除
     * @return 结果
     */
    @Override
    public boolean deleteById(Long id, boolean force) {
        if (force) {
            return destroy(id);
        }
        return sysUserMapper.deleteById(id, false) > 0;
    }

    /**
     * 批量删除用户对象
     *
     * @param ids   需要删除的数据ID
     * @param force true-彻底删除，false-逻辑删除
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteByIds(Long[] ids, boolean force) {
        for (Long id : ids) {
            if (force) {
                destroy(id);
            } else {
                sysUserMapper.deleteByIds(ids, false);
            }
        }
        return ids.length;
    }

    /**
     * 检查用户是否被占用
     *
     * @param id
     * @param userName
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 10:59
     */
    @Override
    public boolean checkUserNameUnique(Long id, String userName) {
        SysUser sysUser = selectByUserName(userName);
        return sysUser == null || (id != null && id.equals(sysUser.getId()));
    }

    /**
     * 检查手机号是否被占用
     *
     * @param id
     * @param phone
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 11:01
     */
    public boolean checkPhoneUnique(Long id, String phone) {
        if (StringUtils.isEmpty(phone)) {
            return true;
        }
        SysUser sysUser = selectByPhone(phone);
        return sysUser == null || (id != null && id.equals(sysUser.getId()));
    }

    /**
     * 检查邮箱是否被占用
     *
     * @param id
     * @param email
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/11 11:03
     */
    public boolean checkEmailUnique(Long id, String email) {
        if (StringUtils.isEmpty(email)) {
            return true;
        }
        SysUser sysUser = selectByEmail(email);
        return sysUser == null || (id != null && id.equals(sysUser.getId()));
    }

    @Override
    public boolean verifyPassword(SysUser user, String password) {
        return PasswordEncoder.matches(password, user.getSalt(), user.getPassword());
    }

    private String getDefaultPassword() {
        String password = configService.selectByCode(Constants.DEFAULT_PASSWORD_CONFIG_KEY);
        password = StringUtils.isNotEmpty(password) ? password : Constants.DEFAULT_PASSWORD;
        return password;
    }

    /**
     * 重置密码
     *
     * @param userId
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/12 09:47
     */
    @Override
    public boolean resetUserPwd(Long userId) {
        SysUser user = new SysUser();
        user.setId(userId);
        user.setSalt(PasswordEncoder.randomSalt());
        user.setPassword(PasswordEncoder.encode(getDefaultPassword(), user.getSalt()));
        user.setPasswordTime(new Date());
        return update(user, false);
    }

    /**
     * 销毁账号
     *
     * @param id
     * @return boolean
     * @author Tengyun Tech
     * @date 2024/11/12 09:47
     */
    @Override
    @Transactional
    public boolean destroy(Long id) {
        SysUser user = selectById(id);
        if (user == null) {
            return false;
        }
        //删除账号
        sysUserMapper.deleteById(id, true);
        //删除角色关联记录
        sysUserRoleMapper.deleteByUserId(user.getId());
        //删除职务关联记录
        userPostMapper.deleteByUserUserId(user.getId());
        //删除用户配置记录
        //sysUserSettingMapper.deleteById(id);
        //删除用户微信记录
        //sysUserWxMapper.deleteById(id);
        return true;
    }

    /**
     * 修改密码
     *
     * @param user
     * @param oldPassWord
     * @param newPassWord
     * @return boolean
     * @author Tengyun Tech
     * @date 2025/1/7 12:22
     */
    @Override
    public boolean modifyPassword(SysUser user, String oldPassWord, String newPassWord) {
        if (PasswordEncoder.matches(oldPassWord, user.getSalt(), user.getPassword())) {//验证旧密码是否正确
            SysUser newUser = new SysUser();
            newUser.setId(user.getId());
            newUser.setSalt(PasswordEncoder.randomSalt());
            newUser.setPassword(PasswordEncoder.encode(newPassWord, newUser.getSalt()));
            newUser.setPasswordTime(new Date());
            return sysUserMapper.update(newUser) > 0;
        }
        throw new BusinessException("旧密码不正确！");
    }

    @Override
    public boolean logon(SysUser user) throws Exception {
        user.setCreatedAt(new Date());
        if (!checkPhoneUnique(user.getId(), user.getPhoneNumber())) {
            throw new Exception("注册用户'" + user.getUserName() + "'失败，手机号码已存在");
        }

        if (!checkUserNameUnique(user.getId(), user.getUserName())) {
            throw new Exception("注册用户'" + user.getUserName() + "'失败，登录账号已存在");
        }

        if (StringUtils.isEmpty(user.getPassword())) {
            String defPwd = sysParamService.getParam(ParamKey.SYS_USER_INITPASSWORD);
            if (StringUtils.isEmpty(defPwd)) {
                defPwd = Constants.DEFAULT_PASSWORD;
            }
            user.setPassword(defPwd);
        }
        insert(user);
        return true;
    }

    @Override
    public boolean logonPhone(SysUser user, String code) throws Exception {
        ISmsService smsService = SpringUtils.getBean(ISmsService.class);
        if (smsService == null) {
            throw new Exception("手机号注册功能未开启");
        }
        if (!this.phoneKaptchaImpl.validate(user.getPhoneNumber(), code)) {
            throw new Exception("验证码不正确");
        }
        user.setCreatedAt(new Date());
        if (!checkPhoneUnique(user.getId(), user.getPhoneNumber())) {
            throw new Exception("注册用户'" + user.getUserName() + "'失败，手机号码已存在");
        }

        SysUser old_user = this.selectByUserName(user.getUserName());
        if (old_user != null) {
            throw new Exception("注册用户'" + user.getUserName() + "'失败，登录账号已存在");
        }

        if (StringUtils.isEmpty(user.getPassword())) {
            String defPwd = sysParamService.getParam(ParamKey.SYS_USER_INITPASSWORD);
            if (StringUtils.isEmpty(defPwd)) {
                defPwd = "123456";
            }
            user.setPassword(defPwd);
        }
        //设置为手机号已激活
        user.setLoginDatePhone(new Date());
        insert(user);
        return true;
    }

    @Transactional
    @Override
    public SysUser newUser(String externalId, String username, String name, String email) {
        try {
            SysUser user = new SysUser();
            if (StringUtils.isNotEmpty(externalId)) {
                user.setSsoUser(externalId);
            }
            user.setUserName(username);
            user.setName(name);
            user.setEmail(email);
            user.setCreatedBy(1L);
            user.setCreatedAt(new Date());
            user.setUpdatedBy(1L);
            user.setUpdatedAt(new Date());
            return insert(user) ? user : null;
        } catch (Exception e) {
            if (e.getMessage().contains("Duplicate entry")) {
                return null;
            }
            throw e;
        }
    }
}
