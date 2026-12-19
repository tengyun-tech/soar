package com.soar.system.controller;

import com.soar.auth.controller.SecurityController;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.constants.Constants;
import com.soar.core.exception.business.BusinessException;
import com.github.pagehelper.PageInfo;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.util.StringUtils;
import com.soar.common.validate.groups.AddGroup;
import com.soar.common.validate.groups.EditGroup;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.core.utils.excel.ExcelUtils;
import com.soar.util.spring.BeanUtils;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.system.domain.SysDept;
import com.soar.system.domain.SysUser;
import com.soar.system.service.*;
import com.soar.system.vo.UserExportVo;
import com.soar.system.vo.UserVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户操作控制器
 *
 * @author apple
 * @date 2022/03/23
 */
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
@Tag(name = "用户管理")
public class SysUserController extends SecurityController {
    private final ISysUserService sysUserService;
    private final ISysRoleService roleService;
    private final ISysPostService postService;
    private final ISysParamService configService;
    private final ISysDeptService sysDeptService;

    @Resource
    private Kaptcha kaptcha;

    /**
     * 添加用户信息
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @Log(title = "用户管理", businessType = BusinessType.INSERT)
    @PreAuthorize("hasAuthority('system:user:add')")
    @PostMapping("/add")
    @Operation(summary = "添加用户信息")
    public TypedResult<Boolean> addSave(@Validated(AddGroup.class) SysUser user) {
        if (StringUtils.isEmpty(user.getUserName())) {
            throw new BusinessException("新增用户失败，账号不能为空");
        }
        if (!sysUserService.checkUserNameUnique(user.getId(), user.getUserName())) {
            throw new BusinessException("新增用户'" + user.getUserName() + "'失败，登录账号已存在");
        } else if (!sysUserService.checkPhoneUnique(user.getId(), user.getPhoneNumber())) {
            throw new BusinessException("新增用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (!sysUserService.checkEmailUnique(user.getId(), user.getEmail())) {
            throw new BusinessException("新增用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setId(null);
        user.setCreatedBy(this.getUserId());
        String password = configService.selectByCode(Constants.DEFAULT_PASSWORD_CONFIG_KEY);
        user.setPassword(StringUtils.isNotEmpty(password) ? password : Constants.DEFAULT_PASSWORD);
        return sysUserService.insert(user)
                ? TypedResult.success("用户新增成功", true)
                : TypedResult.error("用户新增失败", false);
    }

    /**
     * 删除用户信息
     *
     * @param ids 用户ID数组
     * @return 操作结果
     */
    @Log(title = "用户管理", businessType = BusinessType.DELETE)
    @PreAuthorize("hasAuthority('system:user:remove')")
    @DeleteMapping("/remove")
    @Operation(summary = "删除用户信息", parameters = {
            @Parameter(name = "ids", description = "用户ID列表"),
            @Parameter(name = "force", description = "是否强制删除")
    })
    public TypedResult<Boolean> remove(@RequestParam("ids") Long[] ids,
                         @RequestParam(value = "force", required = false) boolean force) {
        if (ids != null) {
            for (Long id : ids) {
                SysUser user = sysUserService.selectById(id);
                SecurityUtil.logoutUsersByUserName(user.getUserName());
            }
        }
        return sysUserService.deleteByIds(ids, force) > 0
                ? TypedResult.success("用户删除成功", true)
                : TypedResult.error("用户删除失败", false);
    }

    /**
     * 保存编辑用户信息
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @Log(title = "用户管理", businessType = BusinessType.UPDATE)
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PostMapping("/edit")
    @Operation(summary = "编辑用户信息")
    public TypedResult<Boolean> editSave(@Validated(EditGroup.class) SysUser user) {
        if (StringUtils.isNotNull(user.getId()) && SysUser.isSuperAdmin(user.getId())) {
            throw new BusinessException("不允许修改超级管理员用户");
        }
        if (!sysUserService.checkPhoneUnique(user.getId(), user.getPhoneNumber())) {
            throw new BusinessException("修改用户'" + user.getUserName() + "'失败，手机号码已存在");
        } else if (!sysUserService.checkEmailUnique(user.getId(), user.getEmail())) {
            throw new BusinessException("修改用户'" + user.getUserName() + "'失败，邮箱账号已存在");
        }
        user.setUpdatedBy(this.getUserId());
        user.setUpdatedAt(new Date());
        return sysUserService.update(user, true)
                ? TypedResult.success("用户修改成功！", true)
                : TypedResult.error("用户修改失败", false);
    }

    /**
     * 查询用户列表
     *
     * @param userName    用户名
     * @param name        名称
     * @param deptId      科室ID
     * @param deptName
     * @param sex
     * @param status
     * @param phoneNumber
     * @param userType
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/11/11 14:52
     */
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/list")
    @Operation(summary = "查询用户列表", parameters = {
            @Parameter(name = "userName", description = "用户名"),
            @Parameter(name = "name", description = "名称"),
            @Parameter(name = "deptId", description = "科室ID"),
            @Parameter(name = "deptName", description = "科室名称"),
            @Parameter(name = "sex", description = "性别"),
            @Parameter(name = "status", description = "状态"),
            @Parameter(name = "phoneNumber", description = "手机号"),
            @Parameter(name = "userType", description = "用户类型"),
            @Parameter(name = "delFlag", description = "删除标志")
    })
    public TypedResult<TypedListData<SysUser>> list(@RequestParam(value = "userName", required = false) String userName,
                       @RequestParam(value = "name", required = false) String name,
                       @RequestParam(value = "orgId", required = false) Long orgId,
                       @RequestParam(value = "deptId", required = false) Long deptId,
                       @RequestParam(value = "deptName", required = false) String deptName,
                       @RequestParam(value = "sex", required = false) Integer sex,
                       @RequestParam(value = "status", required = false) Integer status,
                       @RequestParam(value = "phoneNumber", required = false) String phoneNumber,
                       @RequestParam(value = "userType", required = false) String userType,
                       @RequestParam(value = "delFlag", required = false) Integer delFlag) {
        List<Long> deptIds = null;
        if (!isAdmin()) {
            SysUser sysUser = getUser();
            if (orgId == null) {
                orgId = sysUser.getOrgId();
            }
            deptIds = getCurrentUserDeptIds(sysUser);
        }
        startPage();
        List<SysUser> users = sysUserService.selectList(userName, name, orgId, deptId, deptName, sex, status, phoneNumber, delFlag, userType, deptIds);
        return TypedResult.list(users, new PageInfo<>(users).getTotal());
    }

    private List<Long> getCurrentUserDeptIds(SysUser user) {
        Set<Long> deptIds = new LinkedHashSet<>();
        if (user.getDeptId() != null) {
            deptIds.add(user.getDeptId());
            List<SysDept> children = sysDeptService.children(user.getDeptId(), 0);
            if (children != null) {
                for (SysDept dept : children) {
                    deptIds.add(dept.getId());
                }
            }
        }
        return new ArrayList<>(deptIds);
    }

    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/listByDepts")
    @Operation(summary = "根据部门id列表查询用户列表")
    public TypedResult<List<SysUser>> byDepts(String depts) {
        if (StringUtils.isEmpty(depts)) {
            return TypedResult.error("参数depts不能为空", null);
        }
        String[] arr = depts.split(",");
        List<Long> ids = new ArrayList<>();
        for (String str : arr) {
            ids.add(Long.valueOf(str));
        }
        List<SysUser> userList = sysUserService.selectByDept(ids.toArray(new Long[]{}));
        return TypedResult.success(userList);
    }

    /**
     * 获取用户所拥有的角色
     *
     * @param userId 用户id
     * @return 操作结果
     */
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/getUserRole")
    @Validated
    @Operation(summary = "获取用户所拥有的角色", parameters = {
            @Parameter(name = "userId", description = "用户ID", required = true)
    })
    public TypedResult<Map<String, Object>> getUserRole(@RequestParam("userId") Long userId) {
        Map<String, Object> map = roleService.selectMapByUserId(userId);
        return TypedResult.success(map);
    }

    /**
     * 获取用户所拥有的岗位
     *
     * @param userId 用户id
     * @return 操作结果
     */
    @PreAuthorize("hasAuthority('system:user:list')")
    @GetMapping("/getUserPost")
    @Validated
    @Operation(summary = "获取用户所拥有的岗位", parameters = {
            @Parameter(name = "userId", description = "用户UID")
    })
    public TypedResult<Map<String, Object>> getUserPost(@RequestParam("userId") Long userId) {
        Map<String, Object> map = postService.selectByUserId(userId);
        return TypedResult.success(map);
    }

    /**
     * 根据用户id查询岗位信息
     *
     * @param userId 用户id
     * @return 岗位信息
     */
    @GetMapping("/getPostListByUserId/{userId}")
    @Validated
    @Operation(summary = "根据用户id查询岗位信息", parameters = {
            @Parameter(name = "userId", description = "用户id")
    })
    public TypedResult<List<?>> getPostListByUserId(@PathVariable("userId") Long userId) {
        return TypedResult.success(postService.selectListByUserId(userId));
    }

    /**
     * 校验用户名
     *
     * @param id
     * @param userName
     * @return 校验结果
     */
    @PostMapping("/checkUserNameUnique")
    @Operation(summary = "校验用户名", parameters = {
            @Parameter(name = "id", description = "id", required = false),
            @Parameter(name = "userName", description = "用户名", required = true)
    })
    public TypedResult<Boolean> checkUserNameUnique(@RequestParam(value = "id", required = false) Long id, @RequestParam("userName") String userName) {
        return TypedResult.success(sysUserService.checkUserNameUnique(id, userName));
    }

    /**
     * 校验手机号码
     *
     * @param id
     * @param phoneNumber
     * @return 校验结果
     */
    @PostMapping("/checkPhoneUnique")
    @Operation(summary = "校验手机号码", parameters = {
            @Parameter(name = "id", description = "id", required = false),
            @Parameter(name = "phoneNumber", description = "电话号", required = true)
    })
    public TypedResult<Boolean> checkPhoneUnique(@RequestParam(value = "id", required = false) Long id, @RequestParam("phoneNumber") String phoneNumber) {
        return TypedResult.success(sysUserService.checkPhoneUnique(id, phoneNumber));
    }

    /**
     * 校验email邮箱
     *
     * @param id
     * @param email
     * @return 结果
     */
    @PostMapping("/checkEmailUnique")
    @Operation(summary = "校验email邮箱", parameters = {
            @Parameter(name = "id", description = "id", required = false),
            @Parameter(name = "email", description = "邮箱", required = true)
    })
    public TypedResult<Boolean> checkEmailUnique(@RequestParam(value = "id", required = false) Long id, @RequestParam("email") String email) {
        return TypedResult.success(sysUserService.checkEmailUnique(id, email));
    }


    /**
     * 导出excel
     *
     * @param userName
     * @param name
     * @param deptId
     * @param deptName
     * @param sex
     * @param status
     * @param phoneNumber
     * @param userType
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/11/12 09:32
     */
    @Log(title = "用户管理", businessType = BusinessType.EXPORT)
    @PreAuthorize("hasAuthority('system:user:export')")
    @GetMapping("/export")
    @Operation(summary = "导出excel", parameters = {
            @Parameter(name = "userName", description = "账号"),
            @Parameter(name = "name", description = "名称"),
            @Parameter(name = "deptId", description = "科室ID"),
            @Parameter(name = "deptName", description = "科室名称"),
            @Parameter(name = "sex", description = "性别"),
            @Parameter(name = "status", description = "状态"),
            @Parameter(name = "phoneNumber", description = "手机号"),
            @Parameter(name = "userType", description = "用户类型"),
    })
    public TypedResult<Map<String, Object>> export(String userName, String name, Long deptId, String deptName, Integer sex, Integer status, String phoneNumber, String userType) {
        startPage();
        Long orgId = null;
        if (!isAdmin()) {
            SysUser sysUser = getUser();
            orgId = sysUser.getOrgId();
        }
        List<SysUser> userList = sysUserService.selectList(userName, name, orgId, deptId, deptName, sex, status, phoneNumber, 0, userType);
        List<UserExportVo> exportList = userList.stream()
                .map(UserExportVo::from)
                .collect(Collectors.toList());
        String fileName = ExcelUtils.exportExcelToFile(exportList, "用户信息", UserExportVo.class);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }

    /**
     * 导入excel
     *
     * @param file 导入的excel
     * @return 导入结果
     * @throws IOException IO异常
     */
    @Log(title = "用户管理", businessType = BusinessType.IMPORT)
    @PreAuthorize("hasAuthority('system:user:import')")
    @PostMapping("/import")
    @Operation(summary = "导入excel")
    public TypedResult<Boolean> importUser(@RequestParam("file") MultipartFile file) throws IOException {
        List<UserVo> personVoList = ExcelUtils.importExcel(file, 1, 1, true, UserVo.class);
        List<SysUser> list = new ArrayList<>(personVoList.size());

        List<SysDept> depts = sysDeptService.selectList(getOrgId(), null, null, null, null, null);
        Map<String, Long> deptMap = new HashMap<>();
        if (depts != null && !depts.isEmpty()) {
            for (SysDept dept : depts) {
                deptMap.put(dept.getDeptName(), dept.getId());
            }
        }

        for (UserVo sysUserVo : personVoList) {
            SysUser sysUser = new SysUser();
            BeanUtils.copyProperties(sysUserVo, sysUser);
            //查询部门uid
            if (!StringUtils.isEmpty(sysUser.getDeptName()) && deptMap.containsKey(sysUser.getDeptName())) {
                sysUser.setDeptId(deptMap.get(sysUser.getDeptName()));
            }
            list.add(sysUser);
        }
        return TypedResult.success(sysUserService.insert(list));
    }

    /**
     * 下载数据导入模板
     *
     * @return 导入模板
     */
    @PreAuthorize("hasAuthority('system:user:import')")
    @GetMapping("/importTemplate")
    @Operation(summary = "下载数据导入模板")
    public TypedResult<Map<String, Object>> importTemplate() {
        String fileName = ExcelUtils.exportExcelToFile(new ArrayList<UserVo>(), "用户导入模板", UserVo.class);
        Map<String, Object> map = new HashMap<>(1);
        map.put("fileName", fileName);
        return TypedResult.success(map);
    }

    /**
     * 根据ID查询用户信息
     *
     * @param id 用户ID
     * @return 响应结果
     * @author apple
     * @date 2022/7/18 17:12
     */
    @PreAuthorize("hasAuthority('system:user:list')")
    @PostMapping("/byid")
    @Operation(summary = "根据ID查询用户信息")
    public TypedResult<SysUser> userById(@Parameter(name = "id", description = "用户ID") Long id) {
        SysUser user = sysUserService.selectById(id);
        return TypedResult.success(user);
    }

    /**
     * 销毁账号
     *
     * @param id 账户UID
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2024/5/20 17:21
     */
    @PreAuthorize("hasAuthority('system:user:destroy')")
    @PostMapping("/destroy")
    @Operation(summary = "销毁账号", parameters = {
            @Parameter(name = "id", description = "账号ID"),
            @Parameter(name = "key", description = "验证码KEY"),
            @Parameter(name = "code", description = "验证码值")
    })
    public TypedResult<Void> destroy(Long id, String key, String code) {
        if (!kaptcha.validate(key, code)) {
            return TypedResult.error("验证码不正确", null);
        }
        if (sysUserService.destroy(id)) {
            return TypedResult.success(null);
        }
        return TypedResult.error("销毁账号失败", null);
    }

    /**
     * 重置密码
     *
     * @return 响应结果
     * @author Tengyun Tech
     * @date 2025/1/23 16:12
     */
    @PreAuthorize("hasAuthority('system:user:edit')")
    @PostMapping("/resetPwd/{id}")
    @Operation(summary = "重置密码")
    public TypedResult<Boolean> resetPwd(@PathVariable("id") Long id) {
        return sysUserService.resetUserPwd(id)
                ? TypedResult.success("重置密码成功", true)
                : TypedResult.error("重置密码失败", false);
    }
}
