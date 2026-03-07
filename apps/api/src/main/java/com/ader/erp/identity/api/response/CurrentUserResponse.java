package com.ader.erp.identity.api.response;

import java.util.List;

public record CurrentUserResponse(
    UserPayload user,
    CurrentOrgPayload currentOrg,
    List<String> roleCodes,
    SessionPayload session,
    String permissionVersion
) {

  public record UserPayload(
      Long id,
      String username,
      String displayName,
      String status
  ) {
  }

  public record CurrentOrgPayload(
      Long id,
      String code,
      String name
  ) {
  }

  public record SessionPayload(
      String sessionId,
      String issuedAt,
      String absoluteExpireAt
  ) {
  }
}
