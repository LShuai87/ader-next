package com.ader.erp.identity.domain.model;

import java.util.List;

public record MenuSnapshot(
    String permissionVersion,
    String defaultRoute,
    List<MenuNode> menus,
    PermissionGrants grants
) {
}
