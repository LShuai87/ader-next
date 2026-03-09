package com.ader.erp.common.audit;

import com.ader.erp.common.security.AppPrincipal;

public interface SecurityAuditService {

  void recordLoginSuccess(AppPrincipal principal, AuditRequestContext requestContext, long costMs);

  void recordLoginFailure(
      Long orgId,
      String orgCode,
      String username,
      String reasonCode,
      AuditRequestContext requestContext,
      long costMs
  );

  void recordLogoutSuccess(AppPrincipal principal, AuditRequestContext requestContext, long costMs);

  void recordPermissionDenied(AppPrincipal principal, AuditRequestContext requestContext, String reasonCode);
}
