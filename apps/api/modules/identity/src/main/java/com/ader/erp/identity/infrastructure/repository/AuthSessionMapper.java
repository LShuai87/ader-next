package com.ader.erp.identity.infrastructure.repository;

import java.time.OffsetDateTime;
import org.apache.ibatis.annotations.Arg;
import org.apache.ibatis.annotations.ConstructorArgs;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
interface AuthSessionMapper {

  @Insert("""
      insert into iam_login_session (
        session_id,
        user_id,
        org_id,
        status,
        issued_at,
        last_seen_at,
        absolute_expire_at,
        client_ip_hash,
        user_agent_hash,
        trace_id
      ) values (
        #{sessionId},
        #{userId},
        #{orgId},
        'ACTIVE',
        #{issuedAt},
        #{lastSeenAt},
        #{absoluteExpireAt},
        #{clientIpHash},
        #{userAgentHash},
        #{traceId}
      )
      """)
  int insertSession(
      @Param("sessionId") String sessionId,
      @Param("userId") Long userId,
      @Param("orgId") Long orgId,
      @Param("issuedAt") OffsetDateTime issuedAt,
      @Param("lastSeenAt") OffsetDateTime lastSeenAt,
      @Param("absoluteExpireAt") OffsetDateTime absoluteExpireAt,
      @Param("clientIpHash") String clientIpHash,
      @Param("userAgentHash") String userAgentHash,
      @Param("traceId") String traceId
  );

  @Update("""
      update iam_login_session
      set status = 'EXPIRED',
          updated_at = #{now}
      where session_id = #{sessionId}
        and status = 'ACTIVE'
        and absolute_expire_at <= #{now}
      """)
  int expireSession(@Param("sessionId") String sessionId, @Param("now") OffsetDateTime now);

  @Select("""
      select
        s.session_id,
        s.user_id,
        s.org_id,
        o.code as org_code,
        u.username,
        u.display_name,
        s.issued_at,
        s.absolute_expire_at
      from iam_login_session s
      join iam_user u on u.id = s.user_id
      join org_company o on o.id = s.org_id
      where s.session_id = #{sessionId}
        and s.status = 'ACTIVE'
        and s.absolute_expire_at > #{now}
        and u.status = 'ENABLED'
        and o.status = 'ENABLED'
      """)
  @ConstructorArgs({
      @Arg(column = "session_id", javaType = String.class),
      @Arg(column = "user_id", javaType = Long.class),
      @Arg(column = "org_id", javaType = Long.class),
      @Arg(column = "org_code", javaType = String.class),
      @Arg(column = "username", javaType = String.class),
      @Arg(column = "display_name", javaType = String.class),
      @Arg(column = "issued_at", javaType = OffsetDateTime.class),
      @Arg(column = "absolute_expire_at", javaType = OffsetDateTime.class)
  })
  SessionRow findActiveSession(@Param("sessionId") String sessionId, @Param("now") OffsetDateTime now);

  @Update("""
      update iam_login_session
      set last_seen_at = #{now},
          updated_at = #{now}
      where session_id = #{sessionId}
      """)
  int touchSession(@Param("sessionId") String sessionId, @Param("now") OffsetDateTime now);

  @Update("""
      update iam_login_session
      set status = 'LOGGED_OUT',
          logout_at = #{now},
          updated_at = #{now}
      where session_id = #{sessionId}
        and status = 'ACTIVE'
      """)
  int invalidateSession(@Param("sessionId") String sessionId, @Param("now") OffsetDateTime now);

  record SessionRow(
      String sessionId,
      Long userId,
      Long orgId,
      String orgCode,
      String username,
      String displayName,
      OffsetDateTime issuedAt,
      OffsetDateTime absoluteExpireAt
  ) {
  }
}
