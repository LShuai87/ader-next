package com.ader.erp.common.exception;

import com.ader.erp.common.audit.AuditRequestContext;
import com.ader.erp.common.audit.SecurityAuditService;
import com.ader.erp.common.response.ApiResponse;
import com.ader.erp.common.security.AppPrincipal;
import com.ader.erp.common.util.TraceIdHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
  private final ObjectProvider<SecurityAuditService> securityAuditServiceProvider;

  public GlobalExceptionHandler(ObjectProvider<SecurityAuditService> securityAuditServiceProvider) {
    this.securityAuditServiceProvider = securityAuditServiceProvider;
  }

  @ExceptionHandler(ApiException.class)
  public ResponseEntity<ApiResponse<Void>> handleApiException(ApiException exception) {
    return ResponseEntity.status(exception.getHttpStatus())
        .body(ApiResponse.failure(exception.getErrorCode(), exception.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> handleValidationException(MethodArgumentNotValidException exception) {
    String message = exception.getBindingResult().getFieldErrors().stream()
        .map(FieldError::getDefaultMessage)
        .collect(Collectors.joining("; "));

    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.failure("COMMON_BAD_REQUEST", message));
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException exception) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
        .body(ApiResponse.failure("COMMON_BAD_REQUEST", exception.getMessage()));
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
      AccessDeniedException exception,
      HttpServletRequest request
  ) {
    securityAuditServiceProvider.ifAvailable(service ->
        service.recordPermissionDenied(resolvePrincipal(), AuditRequestContext.from(request), "AUTH_FORBIDDEN")
    );
    return ResponseEntity.status(HttpStatus.FORBIDDEN)
        .body(ApiResponse.failure("AUTH_FORBIDDEN", "当前账号无权访问该资源"));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleUnexpectedException(Exception exception) {
    log.error("Unexpected exception caught, traceId={}", TraceIdHolder.getTraceId(), exception);
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ApiResponse.failure("COMMON_SYSTEM_ERROR", "系统繁忙，请稍后再试"));
  }

  private AppPrincipal resolvePrincipal() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null) {
      return null;
    }

    Object principal = authentication.getPrincipal();
    if (principal instanceof AppPrincipal appPrincipal) {
      return appPrincipal;
    }

    return null;
  }
}
