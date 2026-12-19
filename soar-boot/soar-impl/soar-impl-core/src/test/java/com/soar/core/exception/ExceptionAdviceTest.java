package com.soar.core.exception;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.core.exception.api.ApiException;
import com.soar.core.exception.api.ApiFeignException;
import com.soar.core.exception.business.BusinessException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationResult;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.DataBinder;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.sql.SQLException;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class ExceptionAdviceTest {

    private final ExceptionAdvice advice = new ExceptionAdvice();

    @Test
    void authAndBusinessErrorsUseTypedResponses() throws Exception {
        MockHttpServletResponse authResponse = new MockHttpServletResponse();

        TypedResult<Object> denied = advice.handleAuth(
                authResponse,
                new AuthorizationDeniedException("denied", mock(AuthorizationResult.class))
        );
        TypedResult<Object> noAuth = advice.handleToken(new NoAuthException("missing token"));
        TypedResult<Object> authFailed = advice.handleAuthenticationException(
                new BadCredentialsException("bad"),
                new MockHttpServletResponse()
        );
        TypedResult<Object> business = advice.businessException(new BusinessException("biz failed"));
        TypedResult<Object> api = advice.businessException(new ApiException(ErrorCode.INVALID_PARAM, "api failed"));
        TypedResult<Object> apiFeign = advice.businessException(new ApiFeignException(ErrorCode.ERROR_NO_RIGHT, "feign failed"));

        assertThat(denied.getCode()).isEqualTo(ErrorCode.ERROR_NO_RIGHT.getCode());
        assertThat(authResponse.getStatus()).isEqualTo(ErrorCode.ERROR_NO_RIGHT.getCode());

        assertThat(noAuth.getCode()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getCode());
        assertThat(authFailed.getCode()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getCode());

        assertThat(business.getCode()).isEqualTo(ErrorCode.ERROR_BIZ_UNKNOWN.getCode());
        assertThat(business.getMsg()).isEqualTo("biz failed");

        assertThat(api.getCode()).isEqualTo(ErrorCode.INVALID_PARAM.getCode());
        assertThat(api.getMsg()).isEqualTo(ErrorCode.INVALID_PARAM.getName());

        assertThat(apiFeign.getCode()).isEqualTo(ErrorCode.ERROR_NO_RIGHT.getCode());
        assertThat(apiFeign.getMsg()).isEqualTo(ErrorCode.ERROR_NO_RIGHT.getName());
    }

    @Test
    void validationDatabaseAndFallbackErrorsUseTypedResponses() {
        DataBinder binder = new DataBinder(new DemoRequest(), "demoRequest");
        binder.bind(new org.springframework.beans.MutablePropertyValues());
        binder.getBindingResult().rejectValue("name", "required", "名称不能为空");
        BindException bindException = new BindException(binder.getBindingResult());

        TypedResult<Object> bind = advice.bindException(bindException);
        TypedResult<Object> sql = advice.sqlException(new SQLException("db failed"));
        TypedResult<Object> duplicate = advice.duplicateKeyException(new DuplicateKeyException("dup failed"));
        TypedResult<Object> demoMode = advice.demoModeException(new DemoModeException("演示禁止"));
        TypedResult<Object> global = advice.globalException(null, new RuntimeException("boom"));
        TypedResult<Object> badCredentials = advice.BadCredentialsException(new BadCredentialsException("bad"));

        assertThat(bind.getCode()).isEqualTo(ErrorCode.ERROR_PARAMETER.getCode());
        assertThat(bind.getMsg()).isEqualTo("参数错误");
        assertThat(bind.getData()).isInstanceOf(Set.class);
        assertThat((Set<?>) bind.getData()).hasSize(1);

        assertThat(sql.getCode()).isEqualTo(ErrorCode.ERROR_DB_UNKNOWN.getCode());
        assertThat(sql.getMsg()).isEqualTo("db failed");

        assertThat(duplicate.getCode()).isEqualTo(ErrorCode.ERROR_DB_DUP_PKEY.getCode());
        assertThat(duplicate.getMsg()).isEqualTo("dup failed");

        assertThat(demoMode.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(demoMode.getMsg()).isEqualTo("演示禁止");

        assertThat(global.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(global.getMsg()).isEqualTo("boom");

        assertThat(badCredentials.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(badCredentials.getMsg()).isEqualTo("账号或密码错误");
    }

    @Test
    void noResourceFoundReturnsTyped404StylePayload() {
        TypedResult<Object> missing = advice.noResourceFoundException(
                new NoResourceFoundException(HttpMethod.GET, "federation/remotes")
        );

        assertThat(missing.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(missing.getMsg()).isEqualTo("No static resource federation/remotes.");
    }

    static class DemoRequest {
        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }
}
