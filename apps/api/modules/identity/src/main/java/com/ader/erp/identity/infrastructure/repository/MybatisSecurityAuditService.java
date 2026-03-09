package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.common.audit.AuditRequestContext;
import com.ader.erp.common.audit.SecurityAuditService;
import com.ader.erp.common.security.AppPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MybatisSecurityAuditService implements SecurityAuditService {

  private static final Logger log = LoggerFactory.getLogger(MybatisSecurityAuditService.class);

  private static final String MODULE_CODE = "IDENTITY";
  private static final String AUTH_SESSION_BIZ_TYPE = "AUTH_SESSION";
  private static final String AUTHORIZATION_BIZ_TYPE = "AUTHORIZATION";

  private final SecurityAuditMapper securityAuditMapper;

  public MybatisSecurityAuditService(SecurityAuditMapper securityAuditMapper) {
    this.securityAuditMapper = securityAuditMapper;
  }

  @Override
  public void recordLoginSuccess(AppPrincipal principal, AuditRequestContext requestContext, long costMs) {
    log.info(
        "security_event action=LOGIN_SUCCESS result=SUCCESS traceId={} orgId={} userId={} username={} sessionId={} path={} method={} costMs={}",
        requestContext.traceId(),
        principal.orgId(),
        principal.userId(),
        principal.username(),
        principal.sessionId(),
        requestContext.path(),
        requestContext.method(),
        costMs
    );

    persistOperationLog(
        principal.orgId(),
        principal.userId(),
        principal.username(),
        principal.sessionId(),
        "LOGIN_SUCCESS",
        AUTH_SESSION_BIZ_TYPE,
        principal.userId(),
        "SUCCESS",
        null,
        requestContext,
        costMs
    );
    persistChangeLog(
        principal.orgId(),
        AUTH_SESSION_BIZ_TYPE,
        principal.userId(),
        "SESSION_INITIALIZED",
        principal.userId(),
        requestContext.traceId()
    );
  }

  @Override
  public void recordLoginFailure(
      Long orgId,
      String orgCode,
      String username,
      String reasonCode,
      AuditRequestContext requestContext,
      long costMs
  ) {
    log.warn(
        "security_event action=LOGIN_FAILURE result=FAILURE traceId={} orgId={} orgCode={} username={} path={} method={} reasonCode={} costMs={}",
        requestContext.traceId(),
        orgId,
        orgCode,
        username,
        requestContext.path(),
        requestContext.method(),
        reasonCode,
        costMs
    );

    persistOperationLog(
        orgId,
        null,
        username,
        null,
        "LOGIN_FAILURE",
        AUTH_SESSION_BIZ_TYPE,
        null,
        "FAILURE",
        reasonCode,
        requestContext,
        costMs
    );
  }

  @Override
  public void recordLogoutSuccess(AppPrincipal principal, AuditRequestContext requestContext, long costMs) {
    log.info(
        "security_event action=LOGOUT_SUCCESS result=SUCCESS traceId={} orgId={} userId={} username={} sessionId={} path={} method={} costMs={}",
        requestContext.traceId(),
        principal.orgId(),
        principal.userId(),
        principal.username(),
        principal.sessionId(),
        requestContext.path(),
        requestContext.method(),
        costMs
    );

    persistOperationLog(
        principal.orgId(),
        principal.userId(),
        principal.username(),
        principal.sessionId(),
        "LOGOUT_SUCCESS",
        AUTH_SESSION_BIZ_TYPE,
        principal.userId(),
        "SUCCESS",
        null,
        requestContext,
        costMs
    );
  }

  @Override
  public void recordPermissionDenied(AppPrincipal principal, AuditRequestContext requestContext, String reasonCode) {
    log.warn(
        "security_event action=PERMISSION_DENIED result=DENIED traceId={} orgId={} userId={} username={} sessionId={} path={} method={} reasonCode={}",
        requestContext.traceId(),
        principal == null ? null : principal.orgId(),
        principal == null ? null : principal.userId(),
        principal == null ? null : principal.username(),
        principal == null ? null : principal.sessionId(),
        requestContext.path(),
        requestContext.method(),
        reasonCode
    );

    persistOperationLog(
        principal == null ? null : principal.orgId(),
        principal == null ? null : principal.userId(),
        principal == null ? null : principal.username(),
        principal == null ? null : principal.sessionId(),
        "PERMISSION_DENIED",
        AUTHORIZATION_BIZ_TYPE,
        principal == null ? null : principal.userId(),
        "DENIED",
        reasonCode,
        requestContext,
        0L
    );
  }

  private void persistOperationLog(
      Long orgId,
      Long userId,
      String username,
      String sessionId,
      String actionCode,
      String bizType,
      Long bizId,
      String result,
      String reasonCode,
      AuditRequestContext requestContext,
      long costMs
  ) {
    try {
      securityAuditMapper.insertOperationLog(
          orgId,
          userId,
          username,
          sessionId,
          MODULE_CODE,
          actionCode,
          bizType,
          bizId,
          result,
          reasonCode,
          requestContext.clientIpHash(),
          requestContext.userAgentHash(),
          requestContext.traceId(),
          costMs
      );
    } catch (Exception exception) {
      log.error(
          "security_event_persist_failed action={} traceId={} username={} sessionId={}",
          actionCode,
          requestContext.traceId(),
          username,
          sessionId,
          exception
      );
    }
  }

  private void persistChangeLog(
      Long orgId,
      String bizType,
      Long bizId,
      String changeType,
      Long operatorId,
      String traceId
  ) {
    try {
      securityAuditMapper.insertChangeLog(orgId, bizType, bizId, changeType, operatorId, traceId);
    } catch (Exception exception) {
      log.error(
          "security_change_persist_failed changeType={} traceId={} bizType={} bizId={}",
          changeType,
          traceId,
          bizType,
          bizId,
          exception
      );
    }
  }
}
