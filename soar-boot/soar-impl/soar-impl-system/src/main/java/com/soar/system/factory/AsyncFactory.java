package com.soar.system.factory;

import com.soar.auth.model.LoginUser;
import com.soar.common.constants.Constants;
import com.soar.system.domain.SysLoginLog;
import com.soar.system.domain.SysUser;
import com.soar.system.service.ISysLoginLogService;
import com.soar.system.service.ISysUserService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Component;

/**
 * 异步任务工厂
 *
 * @author apple
 * @date 2022/03/23
 */
@Component
@EnableAsync
public class AsyncFactory {
    private final ISysUserService userService;
    private final ISysLoginLogService sysLoginService;

    public AsyncFactory(ISysUserService userService, ISysLoginLogService sysLoginService) {
        this.userService = userService;
        this.sysLoginService = sysLoginService;
    }

    @Async
    public void recordLogininfor(LoginUser loginUser, boolean success) {
        SysLoginLog logininfor = new SysLoginLog();
        logininfor.setBrowser(loginUser.getBrowser());
        logininfor.setIpaddr(loginUser.getIpaddr());
        logininfor.setLoginLocation(loginUser.getLoginLocation());
        logininfor.setLoginTime(loginUser.getLoginTime());
        if(success) {
            logininfor.setMsg("登录成功");
            logininfor.setStatus(Constants.SUCCESS);
        }else{
            logininfor.setMsg("登录失败");
            logininfor.setStatus(Constants.FAIL);
        }
        logininfor.setUserName(loginUser.getUser().getUserName());
        logininfor.setOs(loginUser.getOs());
        sysLoginService.insert(logininfor);
    }

    @Async
    public void updateLoginUser(LoginUser loginUser) {
        userService.update((SysUser) loginUser.getUser(), false);
    }
}
