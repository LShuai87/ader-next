package com.ader.erp.identity.infrastructure.repository;

import java.util.List;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
interface IdentityQueryMapper {

  @Select("""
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
      where upper(o.code) = upper(#{orgCode})
        and u.username = #{username}
      """)
  @ConstructorArgs({
      @Arg(column = "user_id", javaType = Long.class),
      @Arg(column = "org_id", javaType = Long.class),
      @Arg(column = "org_code", javaType = String.class),
      @Arg(column = "org_name", javaType = String.class),
      @Arg(column = "username", javaType = String.class),
      @Arg(column = "display_name", javaType = String.class),
      @Arg(column = "password_hash", javaType = String.class),
      @Arg(column = "status", javaType = String.class)
  })
  AccountRow findAccountByOrgCodeAndUsername(@Param("orgCode") String orgCode, @Param("username") String username);

  @Select("""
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
      where u.id = #{userId}
      """)
  @ConstructorArgs({
      @Arg(column = "user_id", javaType = Long.class),
      @Arg(column = "org_id", javaType = Long.class),
      @Arg(column = "org_code", javaType = String.class),
      @Arg(column = "org_name", javaType = String.class),
      @Arg(column = "username", javaType = String.class),
      @Arg(column = "display_name", javaType = String.class),
      @Arg(column = "password_hash", javaType = String.class),
      @Arg(column = "status", javaType = String.class)
  })
  AccountRow findAccountByUserId(@Param("userId") Long userId);

  @Select("""
      select distinct r.role_code
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      where ur.user_id = #{userId}
        and r.status = 'ENABLED'
      order by r.role_code
      """)
  List<String> loadRoleCodes(@Param("userId") Long userId);

  @Select("""
      select distinct p.perm_code
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_permission rp on rp.role_id = ur.role_id
      join iam_permission p on p.id = rp.permission_id
      where ur.user_id = #{userId}
        and r.status = 'ENABLED'
        and p.perm_type = #{permType}
      order by p.perm_code
      """)
  List<String> loadPermissionCodesByType(@Param("userId") Long userId, @Param("permType") String permType);

  @Select("""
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
      where ur.user_id = #{userId}
        and r.status = 'ENABLED'
        and rrg.grant_type = 'MENU'
        and pr.resource_type = 'menu'
        and pr.visible = true
        and pr.enabled = true
      order by pr.sort_order, pr.id
      """)
  @ConstructorArgs({
      @Arg(column = "resource_key", javaType = String.class),
      @Arg(column = "resource_name", javaType = String.class),
      @Arg(column = "icon", javaType = String.class),
      @Arg(column = "route_name", javaType = String.class),
      @Arg(column = "perm_code", javaType = String.class),
      @Arg(column = "parent_resource_key", javaType = String.class)
  })
  List<MenuResourceRow> loadMenuResources(@Param("userId") Long userId);

  @Select("""
      select distinct
        rfp.field_resource_key,
        rfp.policy_value
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_field_policy rfp on rfp.role_id = ur.role_id
      where ur.user_id = #{userId}
        and r.status = 'ENABLED'
      order by rfp.field_resource_key
      """)
  @ConstructorArgs({
      @Arg(column = "field_resource_key", javaType = String.class),
      @Arg(column = "policy_value", javaType = String.class)
  })
  List<KeyValueRow> loadFieldRules(@Param("userId") Long userId);

  @Select("""
      select distinct
        rds.scope_resource_key,
        rds.scope_value
      from iam_user_role ur
      join iam_role r on r.id = ur.role_id
      join iam_role_data_scope_rule rds on rds.role_id = ur.role_id
      where ur.user_id = #{userId}
        and r.status = 'ENABLED'
      order by rds.scope_resource_key
      """)
  @ConstructorArgs({
      @Arg(column = "scope_resource_key", javaType = String.class),
      @Arg(column = "scope_value", javaType = String.class)
  })
  List<KeyValueRow> loadDataScopeRules(@Param("userId") Long userId);

  record AccountRow(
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

  record MenuResourceRow(
      String resourceKey,
      String resourceName,
      String icon,
      String routeName,
      String permCode,
      String parentResourceKey
  ) {
  }

  record KeyValueRow(String key, String value) {
  }
}
