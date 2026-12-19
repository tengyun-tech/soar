package com.soar.auth.model;

import com.alibaba.fastjson.annotation.JSONField;
import com.soar.common.model.BaseModel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 用户基本信息 (UserPrincipal) 的实现类
 *
 * @author apple
 * @date 2022/03/23 08:57
 */
@Data
@Accessors(chain = true)
@Schema(description = "用户基本信息 (UserPrincipal) 的实现类")
@EqualsAndHashCode(callSuper = false)
public class UserPrincipal extends BaseModel<Long> {
    @Schema(description = "科室ID")
    private Long deptId;
    @Schema(description = "机构ID")
    private Long orgId;
    @Schema(description = "机构名称")
    private String orgName;
    @Schema(description = "科室名称")
    private String deptName;
    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String userName;
    /**
     * 密码
     */
    @JsonIgnore
    @JSONField(serialize = false)
    @Schema(description = "密码")
    private String password;
    /**
     * 最后修改密码的时间
     */
    @Schema(description = "最后修改密码的时间")
    private Date passwordTime;
    /**
     * 盐加密
     */
    @JsonIgnore
    @JSONField(serialize = false)
    @Schema(description = "盐加密")
    private String salt;
    /**
     * 用户姓名
     */
    @Schema(description = "用户姓名")
    private String name;
    /**
     * 头像
     */
    @Schema(description = "头像")
    private String avatar;
    /**
     * 性别
     */
    @Schema(description = "性别")
    private Integer sex;
    /**
     * 邮箱
     */
    @Schema(description = "邮箱")
    private String email;
    /**
     * 手机号码
     */
    @Schema(description = "手机号码")
    private String phoneNumber;
    /**
     * 帐号状态（0正常 1停用）
     */
    @Schema(description = "帐号状态（0正常 1停用）")
    private Integer status;
    /**
     * 删除标志（0代表存在 1代表删除）
     */
    @Schema(description = "删除标志（0代表存在 1代表删除）")
    private Integer delFlag;
    /**
     * 最后登录IP
     */
    @Schema(description = "最后登录IP")
    private String loginIp;
    /**
     * 最后登录时间
     */
    @Schema(description = "最后登录时间")
    private Date loginDate;
    /**
     * 最后手机登录时间
     */
    @Schema(description = "最后手机登录时间")
    private Date loginDatePhone;
    /**
     * 登录失败次数
     */
    @Schema(description = "登录失败次数")
    private Integer loginFailedCnt;
    /**
     * 密码强度是否满足，计算值
     */
    @Schema(description = "密码强度是否满足")
    private boolean passwordLevel;

    /**
     * 密码过期时间，计算值
     */
    @Schema(description = "密码过期时间")
    private Date passwordExpireTime;
    /**
     * 记住登录，临时值
     */
    @JsonIgnore
    @JSONField(serialize = false)
    @Schema(description = "记住登录")
    private boolean rememberMe;

    public boolean isSuperAdmin() {
        return UserPrincipal.isSuperAdmin(this.getId());
    }

    public static boolean isSuperAdmin(Long id) {
        return id == 1L;
    }
}
