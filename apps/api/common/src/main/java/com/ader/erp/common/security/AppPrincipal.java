package com.ader.erp.common.security;

import java.util.List;
import java.util.Set;

public record AppPrincipal(
    Long userId,
    Long orgId,
    String orgCode,
    String username,
    String displayName,
    List<String> roleCodes,
    Set<String> permissionCodes,
    String sessionId
) {
}
