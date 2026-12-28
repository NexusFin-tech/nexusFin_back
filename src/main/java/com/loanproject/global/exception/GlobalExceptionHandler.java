package com.loanproject.global.exception;

import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        return ResponseEntity.status(errorCode.getStatus()).body(ErrorResponse.of(errorCode));
    }

    /** 인증/인가 예외는 Security 필터(SecurityErrorHandler)가 처리하도록 다시 던진다. */
    @ExceptionHandler({AuthenticationException.class, AccessDeniedException.class})
    public void rethrowSecurityException(RuntimeException e) {
        throw e;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unhandled exception", e);
        return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.getStatus())
                .body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR));
    }

    /** 거부된 입력값(비밀번호 등)은 응답에도 로그에도 남기지 않고 검증 메시지만 내려준다. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .collect(Collectors.joining(", "));
        ErrorResponse body = message.isEmpty()
                ? ErrorResponse.of(ErrorCode.INVALID_INPUT)
                : ErrorResponse.of(ErrorCode.INVALID_INPUT.name(), message);
        return ResponseEntity.status(status).headers(headers).body(body);
    }

    /** 그 외 Spring MVC 표준 예외(잘못된 JSON, 404, 405 등)도 공통 형식으로 맞춘다. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception e, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Unhandled MVC exception", e);
            return ResponseEntity.status(status).headers(headers).body(ErrorResponse.of(ErrorCode.INTERNAL_ERROR));
        }
        HttpStatus resolved = HttpStatus.resolve(status.value());
        ErrorResponse response = resolved == null || resolved == HttpStatus.BAD_REQUEST
                ? ErrorResponse.of(ErrorCode.INVALID_INPUT)
                : ErrorResponse.of(resolved.name(), resolved.getReasonPhrase());
        return ResponseEntity.status(status).headers(headers).body(response);
    }
}
