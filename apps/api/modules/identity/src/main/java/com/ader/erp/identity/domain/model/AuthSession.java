package com.ader.erp.identity.domain.model;

import com.ader.erp.common.security.AppPrincipal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class AuthSession {

  private final String sessionId;
  private final Long userId;
  private final Long orgId;
  private final String orgCode;
  private final String username;
  private final String displayName;
  private final List<String> roleCodes;
  private final Set<String> permissionCodes;
  private final Instant issuedAt;
  private final Instant absoluteExpireAt;
  private boolean active;

  public AuthSession(
      String sessionId,
      Long userId,
      Long orgId,
      String orgCode,
      String username,
      String displayName,
      List<String> roleCodes,
      Set<String> permissionCodes,
      Instant issuedAt,
      Instant absoluteExpireAt
  ) {
    this.sessionId = sessionId;
    this.userId = userId;
    this.orgId = orgId;
    this.orgCode = orgCode;
    this.username = username;
    this.displayName = displayName;
    this.roleCodes = roleCodes;
    this.permissionCodes = permissionCodes;
    this.issuedAt = issuedAt;
    this.absoluteExpireAt = absoluteExpireAt;
    this.active = true;
  }

  public String getSessionId() {
    return sessionId;
  }

  public Long getUserId() {
    return userId;
  }

  public Long getOrgId() {
    return orgId;
  }

  public Instant getIssuedAt() {
    return issuedAt;
  }

  public Instant getAbsoluteExpireAt() {
    return absoluteExpireAt;
  }

  public boolean isActive() {
    return active;
  }

  public boolean isExpired(Instant now) {
    return absoluteExpireAt.isBefore(now);
  }

  public void invalidate() {
    this.active = false;
  }

  public AppPrincipal toPrincipal() {
    return new AppPrincipal(userId, orgId, orgCode, username, displayName, roleCodes, permissionCodes, sessionId);
  }
}
