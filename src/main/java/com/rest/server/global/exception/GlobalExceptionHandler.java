package com.rest.server.global.exception;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.rest.server.domain.user.exception.UserErrorCode;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RestApiException.class)
    public ResponseEntity<ErrorResponse> handleRestApiException(RestApiException exception) {
        if (exception instanceof com.rest.server.domain.aicompetency.exception.AiChatRateLimitException limited) {
            var code = limited.getErrorCode();
            return ResponseEntity.status(code.getHttpStatus())
                    .header(HttpHeaders.RETRY_AFTER, Long.toString(limited.getRetryAfterSeconds()))
                    .body(new ErrorResponse(code.name(), code.getMessage()));
        }
        return createResponse(exception.getErrorCode());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(
            DataIntegrityViolationException exception) {
        if (isDuplicateActiveNickname(exception)) {
            return createResponse(UserErrorCode.DUPLICATE_NICKNAME);
        }
        log.error("데이터 무결성 오류:", exception);
        return createResponse(CommonErrorCode.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception) {
        log.error("예상하지 못한 에러:", exception);
        return createResponse(CommonErrorCode.INTERNAL_SERVER_ERROR);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        String message = exception.getBindingResult().getAllErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse(CommonErrorCode.INVALID_PARAMETER.getMessage());

        return ResponseEntity.badRequest()
                .body(new ErrorResponse(CommonErrorCode.INVALID_PARAMETER.name(), message));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        return createObjectResponse(CommonErrorCode.INVALID_PARAMETER);
    }

    @Override
    protected ResponseEntity<Object> handleTypeMismatch(
            TypeMismatchException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ErrorCode errorCode = CommonErrorCode.TYPE_MISMATCH;
        String message = errorCode.getMessage();
        if (exception instanceof MethodArgumentTypeMismatchException mismatch) {
            message = "%s: %s".formatted(mismatch.getName(), message);
        }

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(new ErrorResponse(errorCode.name(), message));
    }

    @Override
    protected ResponseEntity<Object> handleMissingServletRequestParameter(
            MissingServletRequestParameterException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        ErrorCode errorCode = CommonErrorCode.MISSING_REQUEST_PARAMETER;
        String message = "%s: %s".formatted(exception.getParameterName(), errorCode.getMessage());

        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(new ErrorResponse(errorCode.name(), message));
    }

    @Override
    protected ResponseEntity<Object> handleServletRequestBindingException(
            ServletRequestBindingException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        if (exception instanceof MissingRequestHeaderException missingHeader) {
            ErrorCode errorCode = CommonErrorCode.MISSING_REQUEST_HEADER;
            String message = "%s: %s".formatted(missingHeader.getHeaderName(), errorCode.getMessage());

            return ResponseEntity.status(errorCode.getHttpStatus())
                    .body(new ErrorResponse(errorCode.name(), message));
        }

        return createObjectResponse(CommonErrorCode.INVALID_PARAMETER);
    }

    @Override
    protected ResponseEntity<Object> handleMissingPathVariable(
            MissingPathVariableException exception,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        log.error("컨트롤러 경로 변수 매핑 오류: {}", exception.getVariableName(), exception);
        return createObjectResponse(CommonErrorCode.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ErrorResponse> createResponse(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(new ErrorResponse(errorCode.name(), errorCode.getMessage()));
    }

    private ResponseEntity<Object> createObjectResponse(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getHttpStatus())
                .body(new ErrorResponse(errorCode.name(), errorCode.getMessage()));
    }

    private boolean isDuplicateActiveNickname(Throwable throwable) {
        Throwable cause = throwable;
        while (cause != null) {
            if (cause instanceof ConstraintViolationException constraintViolation
                    && "ux_users_active_nickname_lower".equals(constraintViolation.getConstraintName())) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }
}
