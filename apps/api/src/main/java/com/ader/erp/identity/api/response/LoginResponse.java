package com.ader.erp.identity.api.response;

public record LoginResponse(
    String accessToken,
    String tokenType,
    String sessionId,
    String expiresAt,
    CurrentOrgPayload currentOrg
) {

  public record CurrentOrgPayload(
      Long id,
      String code,
      String name
  ) {
  }
}
