package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.identity.domain.model.MenuNode;
import com.ader.erp.identity.domain.model.MenuSnapshot;
import com.ader.erp.identity.domain.model.PermissionGrants;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
class MybatisIdentityQuerySupport {

  private static final ZoneOffset CHINA_ZONE = ZoneOffset.ofHours(8);
  private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

  private final IdentityQueryMapper identityQueryMapper;

  MybatisIdentityQuerySupport(IdentityQueryMapper identityQueryMapper) {
    this.identityQueryMapper = identityQueryMapper;
  }

  Optional<AccountRecord> findAccountByOrgCodeAndUsername(String orgCode, String username) {
    return Optional.ofNullable(identityQueryMapper.findAccountByOrgCodeAndUsername(orgCode, username))
        .map(this::toAccountRecord);
  }

  Optional<AccountRecord> findAccountByUserId(Long userId) {
    return Optional.ofNullable(identityQueryMapper.findAccountByUserId(userId)).map(this::toAccountRecord);
  }

  List<String> loadRoleCodes(Long userId) {
    return List.copyOf(identityQueryMapper.loadRoleCodes(userId));
  }

  Set<String> loadGrantedPermissionCodes(Long userId) {
    LinkedHashSet<String> permissionCodes = new LinkedHashSet<>();
    permissionCodes.addAll(loadPermissionCodesByType(userId, "PAGE"));
    permissionCodes.addAll(loadPermissionCodesByType(userId, "ACTION"));
    return Collections.unmodifiableSet(permissionCodes);
  }

  MenuSnapshot loadMenuSnapshot(Long userId) {
    LinkedHashSet<String> pagePermCodes = loadPermissionCodesByType(userId, "PAGE");
    LinkedHashSet<String> actionPermCodes = loadPermissionCodesByType(userId, "ACTION");
    List<MenuNode> menus = loadMenuTree(userId);

    return new MenuSnapshot(
        ISO_FORMATTER.format(OffsetDateTime.now(CHINA_ZONE)),
        resolveDefaultRoute(menus),
        menus,
        new PermissionGrants(
            Collections.unmodifiableSet(pagePermCodes),
            Collections.unmodifiableSet(actionPermCodes),
            loadFieldRules(userId),
            loadDataScopes(userId)
        )
    );
  }

  private AccountRecord toAccountRecord(IdentityQueryMapper.AccountRow accountRow) {
    return new AccountRecord(
        accountRow.userId(),
        accountRow.orgId(),
        accountRow.orgCode(),
        accountRow.orgName(),
        accountRow.username(),
        accountRow.displayName(),
        accountRow.encodedPassword(),
        accountRow.status()
    );
  }

  private LinkedHashSet<String> loadPermissionCodesByType(Long userId, String permType) {
    return identityQueryMapper.loadPermissionCodesByType(userId, permType)
        .stream()
        .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
  }

  private List<MenuNode> loadMenuTree(Long userId) {
    List<IdentityQueryMapper.MenuResourceRow> rows = identityQueryMapper.loadMenuResources(userId);

    LinkedHashMap<String, MenuTreeNode> nodesByKey = new LinkedHashMap<>();
    for (IdentityQueryMapper.MenuResourceRow row : rows) {
      nodesByKey.putIfAbsent(row.resourceKey(), new MenuTreeNode(row));
    }

    List<MenuTreeNode> roots = new ArrayList<>();
    for (IdentityQueryMapper.MenuResourceRow row : rows) {
      MenuTreeNode currentNode = nodesByKey.get(row.resourceKey());
      if (row.parentResourceKey() == null || !nodesByKey.containsKey(row.parentResourceKey())) {
        roots.add(currentNode);
        continue;
      }
      nodesByKey.get(row.parentResourceKey()).children.add(currentNode);
    }

    return roots.stream().map(MenuTreeNode::toMenuNode).toList();
  }

  private Map<String, String> loadFieldRules(Long userId) {
    List<IdentityQueryMapper.KeyValueRow> rows = identityQueryMapper.loadFieldRules(userId);

    LinkedHashMap<String, String> fieldRules = new LinkedHashMap<>();
    for (IdentityQueryMapper.KeyValueRow row : rows) {
      String businessKey = trimPrefix(row.key(), "field.");
      fieldRules.merge(businessKey, row.value(), MybatisIdentityQuerySupport::pickStricterFieldPolicy);
    }
    return Collections.unmodifiableMap(fieldRules);
  }

  private Map<String, String> loadDataScopes(Long userId) {
    List<IdentityQueryMapper.KeyValueRow> rows = identityQueryMapper.loadDataScopeRules(userId);

    LinkedHashMap<String, String> dataScopes = new LinkedHashMap<>();
    for (IdentityQueryMapper.KeyValueRow row : rows) {
      String businessKey = trimPrefix(row.key(), "data-scope.");
      dataScopes.merge(businessKey, row.value(), MybatisIdentityQuerySupport::pickStricterDataScope);
    }
    return Collections.unmodifiableMap(dataScopes);
  }

  private String resolveDefaultRoute(List<MenuNode> menus) {
    return findRoute(menus, "dashboard.home")
        .or(() -> findFirstRoute(menus))
        .orElse("dashboard.home");
  }

  private Optional<String> findRoute(List<MenuNode> menus, String targetRouteName) {
    for (MenuNode menu : menus) {
      if (targetRouteName.equals(menu.routeName())) {
        return Optional.of(menu.routeName());
      }
      Optional<String> childRoute = findRoute(menu.children(), targetRouteName);
      if (childRoute.isPresent()) {
        return childRoute;
      }
    }
    return Optional.empty();
  }

  private Optional<String> findFirstRoute(List<MenuNode> menus) {
    for (MenuNode menu : menus) {
      if (menu.routeName() != null && !menu.routeName().isBlank()) {
        return Optional.of(menu.routeName());
      }
      Optional<String> childRoute = findFirstRoute(menu.children());
      if (childRoute.isPresent()) {
        return childRoute;
      }
    }
    return Optional.empty();
  }

  private static String trimPrefix(String value, String prefix) {
    if (value == null || !value.startsWith(prefix)) {
      return value;
    }
    return value.substring(prefix.length());
  }

  private static String pickStricterFieldPolicy(String currentValue, String newValue) {
    return fieldPolicyPriority(newValue) > fieldPolicyPriority(currentValue) ? newValue : currentValue;
  }

  private static int fieldPolicyPriority(String policyValue) {
    return switch (policyValue) {
      case "HIDDEN" -> 30;
      case "READONLY" -> 20;
      case "EDITABLE" -> 10;
      default -> 0;
    };
  }

  private static String pickStricterDataScope(String currentValue, String newValue) {
    return dataScopePriority(newValue) > dataScopePriority(currentValue) ? newValue : currentValue;
  }

  private static int dataScopePriority(String scopeValue) {
    return switch (scopeValue) {
      case "SELF" -> 50;
      case "WAREHOUSE" -> 40;
      case "DEPT" -> 30;
      case "ORG" -> 20;
      case "ALL" -> 10;
      default -> 0;
    };
  }

  record AccountRecord(
      Long userId,
      Long orgId,
      String orgCode,
      String orgName,
      String username,
      String displayName,
      String encodedPassword,
      String status
  ) {
  }

  private static final class MenuTreeNode {
    private final IdentityQueryMapper.MenuResourceRow resource;
    private final List<MenuTreeNode> children = new ArrayList<>();

    private MenuTreeNode(IdentityQueryMapper.MenuResourceRow resource) {
      this.resource = resource;
    }

    private MenuNode toMenuNode() {
      return new MenuNode(
          resource.resourceKey(),
          resource.resourceName(),
          resource.icon(),
          resource.routeName(),
          resource.routeName(),
          resource.permCode(),
          children.stream().map(MenuTreeNode::toMenuNode).toList()
      );
    }
  }
}
