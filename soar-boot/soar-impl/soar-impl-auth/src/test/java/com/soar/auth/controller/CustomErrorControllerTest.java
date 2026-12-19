package com.soar.auth.controller;

import com.soar.auth.model.LoginUser;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import jakarta.servlet.RequestDispatcher;
import org.junit.jupiter.api.Test;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomErrorControllerTest {

    private final ErrorAttributes errorAttributes = mock(ErrorAttributes.class);

    @Test
    void noContentAndForbiddenWithoutUserUseTypedErrors() {
        when(errorAttributes.getErrorAttributes(any(), any()))
                .thenReturn(Map.of("error", "Forbidden"));

        TestableCustomErrorController controller = new TestableCustomErrorController(errorAttributes, null);

        MockHttpServletRequest noContentRequest = new MockHttpServletRequest();
        noContentRequest.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 204);
        TypedResult<Object> noContent = controller.error(noContentRequest, new MockHttpServletResponse());

        MockHttpServletRequest forbiddenRequest = new MockHttpServletRequest();
        forbiddenRequest.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 403);
        MockHttpServletResponse forbiddenResponse = new MockHttpServletResponse();
        TypedResult<Object> forbidden = controller.error(forbiddenRequest, forbiddenResponse);

        assertThat(noContent.getCode()).isEqualTo(ErrorCode.ERROR_NO_CONTENT.getCode());
        assertThat(noContent.getMsg()).isEqualTo(ErrorCode.ERROR_NO_CONTENT.getName());

        assertThat(forbidden.getCode()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getCode());
        assertThat(forbidden.getMsg()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getName());
        assertThat(forbidden.getData()).isEqualTo(Map.of("error", "Forbidden"));
        assertThat(forbiddenResponse.getStatus()).isEqualTo(ErrorCode.ERROR_NO_AUTH.getCode());
    }

    @Test
    void forbiddenWithUserAndGenericErrorPreserveBody() {
        when(errorAttributes.getErrorAttributes(any(), any())).thenReturn(Map.of("error", "Not Found", "path", "/demo"));

        LoginUser loginUser = new LoginUser();
        TestableCustomErrorController controller = new TestableCustomErrorController(errorAttributes, loginUser);

        MockHttpServletRequest forbiddenRequest = new MockHttpServletRequest();
        forbiddenRequest.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 403);
        TypedResult<Object> forbidden = controller.error(forbiddenRequest, new MockHttpServletResponse());

        MockHttpServletRequest notFoundRequest = new MockHttpServletRequest();
        notFoundRequest.setAttribute(RequestDispatcher.ERROR_STATUS_CODE, 404);
        TypedResult<Object> notFound = controller.error(notFoundRequest, new MockHttpServletResponse());

        assertThat(forbidden.getCode()).isEqualTo(ErrorCode.ERROR_NO_RIGHT.getCode());
        assertThat(forbidden.getMsg()).isEqualTo(ErrorCode.ERROR_NO_RIGHT.getName());
        assertThat(forbidden.getData()).isEqualTo(Map.of("error", "Not Found", "path", "/demo"));

        assertThat(notFound.getCode()).isEqualTo(404);
        assertThat(notFound.getMsg()).isEqualTo("Not Found");
        assertThat(notFound.getData()).isEqualTo(Map.of("error", "Not Found", "path", "/demo"));

        ErrorAttributeOptions options = controller.getErrorAttributeOptions(new MockHttpServletRequest(), MediaType.ALL);
        assertThat(options.isIncluded(ErrorAttributeOptions.Include.EXCEPTION)).isTrue();
        assertThat(options.isIncluded(ErrorAttributeOptions.Include.STACK_TRACE)).isTrue();
        assertThat(options.isIncluded(ErrorAttributeOptions.Include.MESSAGE)).isTrue();
        assertThat(options.isIncluded(ErrorAttributeOptions.Include.BINDING_ERRORS)).isTrue();
        assertThat(options.isIncluded(ErrorAttributeOptions.Include.PATH)).isTrue();
    }

    static class TestableCustomErrorController extends CustomErrorController {
        private final LoginUser loginUser;

        TestableCustomErrorController(ErrorAttributes errorAttributes, LoginUser loginUser) {
            super(errorAttributes, List.of());
            this.loginUser = loginUser;
        }

        @Override
        protected LoginUser resolveLoginUser() {
            return loginUser;
        }
    }
}
