package com.ader.erp.identity.domain.model;

import java.util.List;

public record MenuNode(
    String menuKey,
    String title,
    String icon,
    String routeName,
    String pageKey,
    String pagePermCode,
    List<MenuNode> children
) {
}
