package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.identity.domain.model.MenuNode;
import com.ader.erp.identity.domain.model.MenuSnapshot;
import com.ader.erp.identity.domain.model.PermissionGrants;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

@Component
class JdbcIdentityQuerySupport {

  private static final ZoneOffset CHINA_ZONE = ZoneOffset.ofHours(8);
  private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

  private static final String FIND_ACCOUNT_BY_ORG_AND_USERNAME_SQL = """
      select
        u.id as user_id,
        u.username,
        u.password_hash,
        u.display_name,
        u.status,
        o.id as org_id,
        o.code as org_code,
        o.name as org_name
      from iam_user u
      join org_company o on o.id = u.org_id
      where upper(o.code) = upper(:orgCode)
        and u.username = :username
      """;

  private static final String FIND_ACCOUNT_BY_USER_ID_SQL = """
      select
        u.id as user_id,
        u.username,
        u.password_hash,
        u.display_name,
        u.status,
        o.id as org_id,
        o.code as org_code,
        o.name as org_name
      from iam_user u
      join org_company o on o.id = u.org_id
      where u.id = :userId
      """;

  private static final String FIND_ROLE_CODES_SQL = """
      select distinct r.role_code
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      where ur.user_id = :userId
        and r.status = 'ENABLED'
      order by r.role_code
      """;

  private static final String FIND_PERMISSION_CODES_SQL = """
      select distinct p.perm_code
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_permission rp on rp.role_id = ur.role_id
      join iam_permission p on p.id = rp.permission_id
      where ur.user_id = :userId
        and r.status = 'ENABLED'
        and p.perm_type = :permType
      order by p.perm_code
      """;

  private static final String FIND_MENU_RESOURCES_SQL = """
      select distinct
        pr.id,
        pr.resource_key,
        pr.resource_name,
        pr.icon,
        pr.route_name,
        pr.perm_code,
        pr.parent_resource_key,
        pr.sort_order
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_resource_grant rrg on rrg.role_id = ur.role_id
      join iam_permission_resource pr on pr.resource_key = rrg.resource_key
      where ur.user_id = :userId
        and r.status = 'ENABLED'
        and rrg.grant_type = 'MENU'
        and pr.resource_type = 'menu'
        and pr.visible = true
        and pr.enabled = true
      order by pr.sort_order, pr.id
      """;

  private static final String FIND_FIELD_RULES_SQL = """
      select distinct
        rfp.field_resource_key,
        rfp.policy_value
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_field_policy rfp on rfp.role_id = ur.role_id
      where ur.user_id = :userId
        and r.status = 'ENABLED'
      order by rfp.field_resource_key
      """;

  private static final String FIND_DATA_SCOPE_RULES_SQL = """
      select distinct
        rds.scope_resource_key,
        rds.scope_value
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_data_scope_rule rds on rds.role_id = ur.role_id
      where ur.user_id = :userId
        and r.status = 'ENABLED'
      order by rds.scope_resource_key
      """;

  private final NamedParameterJdbcTemplate jdbcTemplate;

  JdbcIdentityQuerySupport(NamedParameterJdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  Optional<AccountRecord> findAccountByOrgCodeAndUsername(String orgCode, String username) {
    MapSqlParameterSource parameters = new MapSqlParameterSource()
        .addValue("orgCode", orgCode)
        .addValue("username", username);

    return jdbcTemplate.query(FIND_ACCOUNT_BY_ORG_AND_USERNAME_SQL, parameters, ACCOUNT_ROW_MAPPER).stream().findFirst();
  }

  Optional<AccountRecord> findAccountByUserId(Long userId) {
    MapSqlParameterSource parameters = new MapSqlParameterSource("userId", userId);
    return jdbcTemplate.query(FIND_ACCOUNT_BY_USER_ID_SQL, parameters, ACCOUNT_ROW_MAPPER).stream().findFirst();
  }

  List<String> loadRoleCodes(Long userId) {
    MapSqlParameterSource parameters = new MapSqlParameterSource("userId", userId);
    return List.copyOf(jdbcTemplate.query(FIND_ROLE_CODES_SQL, parameters, (rs, rowNum) -> rs.getString("role_code")));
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

  private LinkedHashSet<String> loadPermissionCodesByType(Long userId, String permType) {
    MapSqlParameterSource parameters = new MapSqlParameterSource()
        .addValue("userId", userId)
        .addValue("permType", permType);

    return jdbcTemplate.query(FIND_PERMISSION_CODES_SQL, parameters, (rs, rowNum) -> rs.getString("perm_code"))
        .stream()
        .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
  }

  private List<MenuNode> loadMenuTree(Long userId) {
    MapSqlParameterSource parameters = new MapSqlParameterSource("userId", userId);
    List<MenuResourceRecord> rows = jdbcTemplate.query(FIND_MENU_RESOURCES_SQL, parameters, MENU_RESOURCE_ROW_MAPPER);

    LinkedHashMap<String, MenuTreeNode> nodesByKey = new LinkedHashMap<>();
    for (MenuResourceRecord row : rows) {
      nodesByKey.putIfAbsent(row.resourceKey(), new MenuTreeNode(row));
    }

    List<MenuTreeNode> roots = new ArrayList<>();
    for (MenuResourceRecord row : rows) {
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
    MapSqlParameterSource parameters = new MapSqlParameterSource("userId", userId);
    List<KeyValueRecord> rows = jdbcTemplate.query(
        FIND_FIELD_RULES_SQL,
        parameters,
        (rs, rowNum) -> new KeyValueRecord(rs.getString("field_resource_key"), rs.getString("policy_value"))
    );

    LinkedHashMap<String, String> fieldRules = new LinkedHashMap<>();
    for (KeyValueRecord row : rows) {
      String businessKey = trimPrefix(row.key(), "field.");
      fieldRules.merge(businessKey, row.value(), JdbcIdentityQuerySupport::pickStricterFieldPolicy);
    }
    return Collections.unmodifiableMap(fieldRules);
  }

  private Map<String, String> loadDataScopes(Long userId) {
    MapSqlParameterSource parameters = new MapSqlParameterSource("userId", userId);
    List<KeyValueRecord> rows = jdbcTemplate.query(
        FIND_DATA_SCOPE_RULES_SQL,
        parameters,
        (rs, rowNum) -> new KeyValueRecord(rs.getString("scope_resource_key"), rs.getString("scope_value"))
    );

    LinkedHashMap<String, String> dataScopes = new LinkedHashMap<>();
    for (KeyValueRecord row : rows) {
      String businessKey = trimPrefix(row.key(), "data-scope.");
      dataScopes.merge(businessKey, row.value(), JdbcIdentityQuerySupport::pickStricterDataScope);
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

  private static final RowMapper<AccountRecord> ACCOUNT_ROW_MAPPER = new RowMapper<>() {
    @Override
    public AccountRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new AccountRecord(
          rs.getLong("user_id"),
          rs.getLong("org_id"),
          rs.getString("org_code"),
          rs.getString("org_name"),
          rs.getString("username"),
          rs.getString("display_name"),
          rs.getString("password_hash"),
          rs.getString("status")
      );
    }
  };

  private static final RowMapper<MenuResourceRecord> MENU_RESOURCE_ROW_MAPPER = new RowMapper<>() {
    @Override
    public MenuResourceRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new MenuResourceRecord(
          rs.getString("resource_key"),
          rs.getString("resource_name"),
          rs.getString("icon"),
          rs.getString("route_name"),
          rs.getString("perm_code"),
          rs.getString("parent_resource_key")
      );
    }
  };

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

  private record MenuResourceRecord(
      String resourceKey,
      String resourceName,
      String icon,
      String routeName,
      String permCode,
      String parentResourceKey
  ) {
  }

  private record KeyValueRecord(String key, String value) {
  }

  private static final class MenuTreeNode {
    private final MenuResourceRecord resource;
    private final List<MenuTreeNode> children = new ArrayList<>();

    private MenuTreeNode(MenuResourceRecord resource) {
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
