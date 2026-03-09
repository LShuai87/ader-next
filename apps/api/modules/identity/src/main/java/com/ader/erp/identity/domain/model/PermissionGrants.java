package com.ader.erp.identity.domain.model;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public record PermissionGrants(
    Set<String> pagePermCodes,
    Set<String> actionPermCodes,
    Map<String, String> fieldRules,
    Map<String, String> dataScopes
) {

  public Set<String> flattenPermissionCodes() {
    return java.util.stream.Stream.concat(pagePermCodes.stream(), actionPermCodes.stream())
        .collect(Collectors.toUnmodifiableSet());
  }
}
