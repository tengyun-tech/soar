package com.soar.auth.aspectj;

import com.soar.auth.model.LoginUser;
import com.soar.auth.utils.SecurityUtil;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

/**
 * 权限记录处理
 *
 * @author novel
 * @date 2019/5/14
 */
@Aspect
@Component
public class PermissionAspect {
    private static final Logger log = LoggerFactory.getLogger(PermissionAspect.class);

    public PermissionAspect() {

    }

    // 配置织入点
    @Pointcut("@annotation(org.springframework.security.access.prepost.PreAuthorize)")
    public void permissionPointCut() {
    }

    /**
     * 环绕通知 @Around  ， 当然也可以使用 @Before (前置通知)  @After (后置通知)
     *
     * @return
     * @throws Throwable
     */
    @Before("permissionPointCut()")
    public void around() throws Throwable {
        // 获取当前的用户
        LoginUser loginUser = SecurityUtil.getLoginUser();
        if (loginUser != null) {
            //移动端不做密码强度限制
            if ("uniapp".equals(loginUser.getAppType()) || "microapp".equals(loginUser.getAppType())) {
                return;
            }
            if (loginUser.getUser() != null) {
                if (!loginUser.getUser().isPasswordLevel()) {
                    //密码强度不够时，不允许访问配置了权限的接口
                    throw new Exception("密码强度不够，不允许访问配置了权限的接口");
                }
                if (loginUser.getUser().getPasswordExpireTime() != null && loginUser.getUser().getPasswordExpireTime().getTime() <= System.currentTimeMillis()) {
                    //密码过期
                    throw new Exception("密码已经过期，请先修改密码，重新登录系统");
                }
            }
        } else {
            log.debug("PermissionAspect: loginUser is null");
        }
    }


    /**
     * 是否存在注解，如果存在就获取
     */
    private PreAuthorize getAnnotation(JoinPoint joinPoint) {
        Signature signature = joinPoint.getSignature();
        MethodSignature methodSignature = (MethodSignature) signature;
        Method method = methodSignature.getMethod();

        if (method != null) {
            return method.getAnnotation(PreAuthorize.class);
        }
        return null;
    }
}
