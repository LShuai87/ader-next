package com.ader.erp.identity.api.response;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record MenuSnapshotResponse(
    String permissionVersion,
    String defaultRoute,
    List<MenuNodePayload> menus,
    GrantsPayload grants
) {

  public record MenuNodePayload(
      String menuKey,
      String title,
      String icon,
      String routeName,
      String pageKey,
      String pagePermCode,
      List<MenuNodePayload> children
  ) {
  }

  public record GrantsPayload(
      Set<String> pagePermCodes,
      Set<String> actionPermCodes,
      Map<String, String> fieldRules,
      Map<String, String> dataScopes
  ) {
  }
}
