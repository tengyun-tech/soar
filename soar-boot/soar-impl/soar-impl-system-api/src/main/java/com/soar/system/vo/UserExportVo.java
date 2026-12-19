package com.soar.system.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.system.consts.SystemSensitiveMasking;
import com.soar.system.domain.SysUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户导出视图")
public class UserExportVo {
    @Excel(name = "登录名称")
    @Schema(description = "登录名称")
    private String userName;

    @Excel(name = "部门名称")
    @Schema(description = "部门名称")
    private String deptName;

    @Excel(name = "用户姓名")
    @Schema(description = "用户姓名")
    private String name;

    @Excel(name = "邮箱", width = 15)
    @Schema(description = "脱敏邮箱")
    private String email;

    @Excel(name = "手机号码", width = 15)
    @Schema(description = "脱敏手机号")
    private String phoneNumber;

    @Excel(name = "用户性别", replace = {"男_0", "女_1", "未知_2"})
    @Schema(description = "用户性别")
    private Integer sex;

    @Excel(name = "帐号状态", replace = {"正常_0", "停用_1", "待审核_2"})
    @Schema(description = "帐号状态")
    private Integer status;

    public static UserExportVo from(SysUser user) {
        UserExportVo exportVo = new UserExportVo();
        exportVo.setUserName(user.getUserName());
        exportVo.setDeptName(user.getDeptName());
        exportVo.setName(user.getName());
        exportVo.setEmail(SystemSensitiveMasking.maskEmailAddress(user.getEmail()));
        exportVo.setPhoneNumber(SystemSensitiveMasking.maskPhoneNumber(user.getPhoneNumber()));
        exportVo.setSex(user.getSex());
        exportVo.setStatus(user.getStatus());
        return exportVo;
    }
}
