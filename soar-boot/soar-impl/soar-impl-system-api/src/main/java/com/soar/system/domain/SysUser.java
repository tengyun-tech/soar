package com.soar.system.domain;

import com.soar.auth.model.UserPrincipal;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Schema(description = "系统用户")
@EqualsAndHashCode(callSuper = false)
public class SysUser extends UserPrincipal {
    /** 正常 */
    public static int STATUS_0 = 0;
    /** 停用 */
    public static int STATUS_1 = 1;
    /** 待审核 */
    public static int STATUS_2 = 2;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @Schema(description = "出生日期", format = "yyyy-MM-dd")
    private Date birthday;
    @Schema(description = "用户类型")
    private String userType;

    @Schema(description = "科室")
    private SysDept dept;

    @Schema(description = "角色UID列表")
    private Long[] roleIds;
    @Schema(description = "岗位UID列表")
    private Long[] postIds;

    @Schema(description = "关联sso用户")
    private String ssoUser;

    /**
     * 脱敏
     *
     * @author Tengyun Tech
     * @date 2024/2/21 11:07
     */
    public void clearSecret() {
        setPassword(null);
        setSalt(null);
    }
}
