package com.soar.core.exception;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.api.ApiException;
import com.soar.core.exception.api.ApiFeignException;
import com.soar.core.exception.business.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@RestControllerAdvice
public class ExceptionAdvice {
    /**
     * 权限不足异常
     *
     * @param e UnsupportedOperationException
     * @return 结果
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AuthorizationDeniedException.class)
    public TypedResult<Object> handleAuth(HttpServletResponse response, AuthorizationDeniedException e) {
        log.error("{},{} {}", ErrorCode.ERROR_NO_RIGHT.getCode(), ErrorCode.ERROR_NO_RIGHT.getName(), e.getMessage(), e);
        response.setStatus(ErrorCode.ERROR_NO_RIGHT.getCode());
        return TypedResult.error(ErrorCode.ERROR_NO_RIGHT, null, null);
    }

    /**
     * 非法的 Authorization
     *
     * @param e AuthenticationException
     * @return 结果
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(NoAuthException.class)
    public TypedResult<Object> handleToken(NoAuthException e) {
        log.error("{},{} {}", ErrorCode.ERROR_NO_AUTH.getCode(), ErrorCode.ERROR_NO_AUTH.getName(), e.getMessage(), e);
        return TypedResult.error(ErrorCode.ERROR_NO_AUTH, null, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public TypedResult<Object> handleAuthenticationException(AuthenticationException ex, HttpServletResponse response) {
        log.error("{},{} {}", ErrorCode.ERROR_NO_AUTH.getCode(), ErrorCode.ERROR_NO_AUTH.getName(), ex.getMessage(), ex);
        response.setStatus(ErrorCode.ERROR_NO_AUTH.getCode());
        return TypedResult.error(ErrorCode.ERROR_NO_AUTH, null, null);
    }

    /**
     * 业务异常
     *
     * @param e 业务异常
     * @return 返回消息
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(BusinessException.class)
    public TypedResult<Object> businessException(BusinessException e) {
        String msg = getErrorMsg(e);
        log.error("{},{} {}", ErrorCode.ERROR_BIZ_UNKNOWN.getCode(), ErrorCode.ERROR_BIZ_UNKNOWN.getName(), msg, e);
        return TypedResult.error(ErrorCode.ERROR_BIZ_UNKNOWN, msg, null);
    }

    /**
     * 数据库异常
     *
     * @param e 数据库异常
     * @return 返回消息
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(SQLException.class)
    public TypedResult<Object> sqlException(SQLException e) {
        String msg = getErrorMsg(e);
        log.error("{},{}", "500", "数据库异常" + msg, e);
        return TypedResult.error(ErrorCode.ERROR_DB_UNKNOWN, msg, null);
    }

    /**
     * 数据库异常
     *
     * @param e 数据库异常
     * @return 返回消息
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(SQLIntegrityConstraintViolationException.class)
    public TypedResult<Object> sqlIntegrityConstraintViolationException(SQLIntegrityConstraintViolationException e) {
        String msg = getErrorMsg(e);
        log.error("{},{}", "500", "数据库异常" + msg, e);
        return TypedResult.error(ErrorCode.ERROR_DB_UNKNOWN, msg, null);
    }

    /**
     * 数据库异常
     *
     * @param e 数据库异常
     * @return 返回消息
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(DuplicateKeyException.class)
    public TypedResult<Object> duplicateKeyException(DuplicateKeyException e) {
        String msg = getErrorMsg(e);
        log.error("{},{}", "500", "数据库异常，主键重复，" + msg, e);
        return TypedResult.error(ErrorCode.ERROR_DB_DUP_PKEY, msg, null);
    }


    /**
     * 演示模式异常
     *
     * @param e 演示模式异常
     * @return 结果
     */
    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(DemoModeException.class)
    public TypedResult<Object> demoModeException(DemoModeException e) {
        if (e.getMsg() != null && !e.getMsg().isEmpty()) {
            return TypedResult.error(e.getMsg(), null);
        }
        return TypedResult.error("演示模式，不允许操作", null);
    }

    /**
     * 数据绑定校验异常
     *
     * @param e 异常
     * @return 返回消息
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public TypedResult<Object> bindException(BindException e) {
        log.error("{},{}", "400", "数据绑定校验异常， " + getErrorMsg(e), e);
        return getResultView("参数错误", e);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public TypedResult<Object> noResourceFoundException(NoResourceFoundException e) {
        String msg = getErrorMsg(e);
        log.warn("{},{}", "404", "资源不存在, " + msg, e);
        return TypedResult.error(msg, null);
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(ApiException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public TypedResult<Object> businessException(ApiException e) {
        String msg = getErrorMsg(e);
        log.error("api exception {} {}", e.getCode(), msg, e);
        return TypedResult.error(e.getCode(), msg, null);
    }

    /**
     * Feign业务异常
     */
    @ExceptionHandler(ApiFeignException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public TypedResult<Object> businessException(ApiFeignException e) {
        String msg = getErrorMsg(e);
        log.error("api feign exception {} {}", e.getCode().getCode(), msg, e);
        return TypedResult.error(e.getCode(), msg, null);
    }

    /**
     * 捕捉其他所有异常
     *
     * @param request request
     * @param e       异常
     * @return 返回消息
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public TypedResult<Object> globalException(HttpServletRequest request, Exception e) {
        String msg = getErrorMsg(e);
        log.error("{},{}", "500", "未知异常, " + msg, e);
        return TypedResult.error(ErrorCode.ERROR, msg, null);
    }

    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler({BadCredentialsException.class})
    public TypedResult<Object> BadCredentialsException(Exception e) {
        log.error("授权失败：{}", e.getMessage(), e);
        return TypedResult.error("账号或密码错误", null);
    }

    private HttpStatus getStatus(HttpServletRequest request) {
        Integer statusCode = (Integer) request.getAttribute("javax.servlet.error.status_code");
        if (statusCode == null) {
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
        return HttpStatus.valueOf(statusCode);
    }


    /**
     * 参数异常
     *
     * @param msg
     * @param e
     * @return
     */
    private TypedResult<Object> getResultView(String msg, BindException e) {
        BindingResult bindingResult = e.getBindingResult();
        List<ObjectError> allErrors = bindingResult.getAllErrors();
        Set<BindingResultObject> errorMessage = new HashSet<>();
        allErrors.forEach(item -> {
            String field = item instanceof FieldError fieldError
                    ? fieldError.getField()
                    : item.getObjectName();
            if (item.getArguments() != null
                    && item.getArguments().length > 0
                    && item.getArguments()[0] instanceof DefaultMessageSourceResolvable resolvable
                    && resolvable.getDefaultMessage() != null) {
                field = resolvable.getDefaultMessage();
            }
            errorMessage.add(BindingResultObject.builder()
                    .build()
                    .setMessage(item.getDefaultMessage())
                    .setField(field));
        });
        return TypedResult.error(ErrorCode.ERROR_PARAMETER, msg, errorMessage);
    }

    private String getErrorMsg(Throwable e) {
        while (e.getMessage() == null && e.getCause() != null) {
            e = e.getCause();
        }
        return e.getMessage();
    }
}
