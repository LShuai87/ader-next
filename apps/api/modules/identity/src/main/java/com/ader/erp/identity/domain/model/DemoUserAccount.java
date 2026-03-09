package com.ader.erp.identity.domain.model;

import java.util.List;

public record DemoUserAccount(
    Long userId,
    String orgCode,
    CurrentOrg currentOrg,
    String username,
    String displayName,
    String encodedPassword,
    String status,
    List<String> roleCodes,
    MenuSnapshot menuSnapshot
) {
}
