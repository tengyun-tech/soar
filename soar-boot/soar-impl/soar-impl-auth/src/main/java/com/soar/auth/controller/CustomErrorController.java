package com.soar.auth.controller;

import com.soar.auth.model.LoginUser;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.servlet.error.AbstractErrorController;
import org.springframework.boot.autoconfigure.web.servlet.error.ErrorViewResolver;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@Tag(name = "自定义错误")
public class CustomErrorController extends AbstractErrorController {


    public CustomErrorController(ErrorAttributes errorAttributes) {
        super(errorAttributes);
    }

    @Autowired
    public CustomErrorController(ErrorAttributes errorAttributes, List<ErrorViewResolver> errorViewResolvers) {
        super(errorAttributes, errorViewResolvers);
    }

    @Operation(summary = "错误处理")
    @RequestMapping("/error")
    public TypedResult<Object> error(HttpServletRequest request, HttpServletResponse response) {
        HttpStatus status = this.getStatus(request);
        if (status == HttpStatus.NO_CONTENT) {
            return TypedResult.error(ErrorCode.ERROR_NO_CONTENT, null, null);
        }
        Map<String, Object> body = this.getErrorAttributes(request, this.getErrorAttributeOptions(request, MediaType.ALL));
        if (status == HttpStatus.FORBIDDEN) {
            LoginUser user = resolveLoginUser();
            if (user == null) {
                //在没有用户信息的情况下，将403无权限的消息改为401未授权
                response.setStatus(ErrorCode.ERROR_NO_AUTH.getCode());
                return TypedResult.error(ErrorCode.ERROR_NO_AUTH, ErrorCode.ERROR_NO_AUTH.getName(), body);
            }
            return TypedResult.error(ErrorCode.ERROR_NO_RIGHT, "", body);
        }
        return new TypedResult<>(status.value(), (String) body.get("error"), body);
    }

    protected ErrorAttributeOptions getErrorAttributeOptions(HttpServletRequest request, MediaType mediaType) {
        ErrorAttributeOptions options = ErrorAttributeOptions.defaults();
        options = options.including(ErrorAttributeOptions.Include.EXCEPTION);
        options = options.including(ErrorAttributeOptions.Include.STACK_TRACE);
        options = options.including(ErrorAttributeOptions.Include.MESSAGE);
        options = options.including(ErrorAttributeOptions.Include.BINDING_ERRORS);
        options = options.including(ErrorAttributeOptions.Include.PATH);
        return options;
    }

    protected LoginUser resolveLoginUser() {
        try {
            return SecurityUtil.getLoginUser();
        } catch (Exception ignored) {
            return null;
        }
    }
}
