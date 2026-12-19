package com.soar.starter.observability;

import com.soar.kernel.common.api.SoarApiException;
import com.soar.kernel.common.api.SoarApiResponse;
import com.soar.kernel.common.api.SoarErrorCode;
import com.soar.kernel.common.api.SoarFrameworkEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(annotations = SoarFrameworkEndpoint.class)
public class SoarFrameworkExceptionAdvice {

    @ExceptionHandler(SoarApiException.class)
    public ResponseEntity<SoarApiResponse<Void>> handleSoarApiException(SoarApiException exception) {
        log.warn("framework api exception {} {}", exception.getErrorCode().getCode(), exception.getMessage(), exception);
        return ResponseEntity.status(toHttpStatus(exception.getErrorCode()))
                .body(SoarApiResponse.error(exception.getErrorCode(), exception.getMessage(), null));
    }

    @ExceptionHandler({BindException.class, IllegalArgumentException.class})
    public ResponseEntity<SoarApiResponse<Void>> handleBadRequest(Exception exception) {
        log.warn("framework bad request {}", exception.getMessage(), exception);
        return ResponseEntity.badRequest()
                .body(SoarApiResponse.error(SoarErrorCode.INVALID_REQUEST, exception.getMessage(), null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<SoarApiResponse<Void>> handleUnknownException(Exception exception) {
        log.error("framework internal error {}", exception.getMessage(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(SoarApiResponse.error(SoarErrorCode.INTERNAL_ERROR, "internal_error", null));
    }

    private HttpStatus toHttpStatus(SoarErrorCode errorCode) {
        return switch (errorCode) {
            case INVALID_REQUEST -> HttpStatus.BAD_REQUEST;
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case FORBIDDEN -> HttpStatus.FORBIDDEN;
            case INTERNAL_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            case SUCCESS -> HttpStatus.OK;
        };
    }
}
