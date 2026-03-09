package com.ader.erp.common.security;

import com.ader.erp.common.audit.AuditRequestContext;
import com.ader.erp.common.audit.SecurityAuditService;
import com.ader.erp.common.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

  private final ObjectMapper objectMapper;
  private final ObjectProvider<SecurityAuditService> securityAuditServiceProvider;

  public RestAccessDeniedHandler(
      ObjectMapper objectMapper,
      ObjectProvider<SecurityAuditService> securityAuditServiceProvider
  ) {
    this.objectMapper = objectMapper;
    this.securityAuditServiceProvider = securityAuditServiceProvider;
  }

  @Override
  public void handle(
      HttpServletRequest request,
      HttpServletResponse response,
      AccessDeniedException accessDeniedException
  ) throws IOException, ServletException {
    securityAuditServiceProvider.ifAvailable(service ->
        service.recordPermissionDenied(resolvePrincipal(), AuditRequestContext.from(request), "AUTH_FORBIDDEN")
    );
    response.setStatus(HttpStatus.FORBIDDEN.value());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    objectMapper.writeValue(response.getOutputStream(), ApiResponse.failure("AUTH_FORBIDDEN", "当前账号无权访问该资源"));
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
