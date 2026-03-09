package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.common.util.TraceIdHolder;
import com.ader.erp.identity.domain.model.AuthSession;
import com.ader.erp.identity.domain.repository.AuthSessionRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcAuthSessionRepository implements AuthSessionRepository {

  private static final String INSERT_SESSION_SQL = """
      insert into iam_login_session (
        session_id,
        user_id,
        org_id,
        status,
        issued_at,
        last_seen_at,
        absolute_expire_at,
        trace_id
      ) values (
        :sessionId,
        :userId,
        :orgId,
        'ACTIVE',
        :issuedAt,
        :lastSeenAt,
        :absoluteExpireAt,
        :traceId
      )
      """;

  private static final String EXPIRE_SESSION_SQL = """
      update iam_login_session
      set status = 'EXPIRED',
          updated_at = :now
      where session_id = :sessionId
        and status = 'ACTIVE'
        and absolute_expire_at <= :now
      """;

  private static final String FIND_ACTIVE_SESSION_SQL = """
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
      where s.session_id = :sessionId
        and s.status = 'ACTIVE'
        and s.absolute_expire_at > :now
        and u.status = 'ENABLED'
        and o.status = 'ENABLED'
      """;

  private static final String TOUCH_SESSION_SQL = """
      update iam_login_session
      set last_seen_at = :now,
          updated_at = :now
      where session_id = :sessionId
      """;

  private static final String INVALIDATE_SESSION_SQL = """
      update iam_login_session
      set status = 'LOGGED_OUT',
          logout_at = :now,
          updated_at = :now
      where session_id = :sessionId
        and status = 'ACTIVE'
      """;

  private final NamedParameterJdbcTemplate jdbcTemplate;
  private final JdbcIdentityQuerySupport querySupport;

  public JdbcAuthSessionRepository(
      NamedParameterJdbcTemplate jdbcTemplate,
      JdbcIdentityQuerySupport querySupport
  ) {
    this.jdbcTemplate = jdbcTemplate;
    this.querySupport = querySupport;
  }

  @Override
  public void save(AuthSession session) {
    Instant now = Instant.now();
    MapSqlParameterSource parameters = new MapSqlParameterSource()
        .addValue("sessionId", session.getSessionId())
        .addValue("userId", session.getUserId())
        .addValue("orgId", session.getOrgId())
        .addValue("issuedAt", toOffsetDateTime(session.getIssuedAt()))
        .addValue("lastSeenAt", toOffsetDateTime(session.getIssuedAt()))
        .addValue("absoluteExpireAt", toOffsetDateTime(session.getAbsoluteExpireAt()))
        .addValue("traceId", Optional.ofNullable(TraceIdHolder.getTraceId()).orElse("trace-" + now.toEpochMilli()));

    jdbcTemplate.update(INSERT_SESSION_SQL, parameters);
  }

  @Override
  public Optional<AuthSession> findActiveById(String sessionId) {
    Instant now = Instant.now();
    MapSqlParameterSource parameters = new MapSqlParameterSource()
        .addValue("sessionId", sessionId)
        .addValue("now", toOffsetDateTime(now));

    jdbcTemplate.update(EXPIRE_SESSION_SQL, parameters);

    List<SessionRecord> results = jdbcTemplate.query(FIND_ACTIVE_SESSION_SQL, parameters, SESSION_ROW_MAPPER);
    if (results.isEmpty()) {
      return Optional.empty();
    }

    jdbcTemplate.update(TOUCH_SESSION_SQL, parameters);

    SessionRecord sessionRecord = results.getFirst();
    List<String> roleCodes = querySupport.loadRoleCodes(sessionRecord.userId());
    Set<String> permissionCodes = querySupport.loadGrantedPermissionCodes(sessionRecord.userId());

    return Optional.of(new AuthSession(
        sessionRecord.sessionId(),
        sessionRecord.userId(),
        sessionRecord.orgId(),
        sessionRecord.orgCode(),
        sessionRecord.username(),
        sessionRecord.displayName(),
        roleCodes,
        permissionCodes,
        sessionRecord.issuedAt(),
        sessionRecord.absoluteExpireAt()
    ));
  }

  @Override
  public void invalidate(String sessionId) {
    MapSqlParameterSource parameters = new MapSqlParameterSource()
        .addValue("sessionId", sessionId)
        .addValue("now", toOffsetDateTime(Instant.now()));
    jdbcTemplate.update(INVALIDATE_SESSION_SQL, parameters);
  }

  private static OffsetDateTime toOffsetDateTime(Instant instant) {
    return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
  }

  private static final RowMapper<SessionRecord> SESSION_ROW_MAPPER = new RowMapper<>() {
    @Override
    public SessionRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
      return new SessionRecord(
          rs.getString("session_id"),
          rs.getLong("user_id"),
          rs.getLong("org_id"),
          rs.getString("org_code"),
          rs.getString("username"),
          rs.getString("display_name"),
          rs.getObject("issued_at", OffsetDateTime.class).toInstant(),
          rs.getObject("absolute_expire_at", OffsetDateTime.class).toInstant()
      );
    }
  };

  private record SessionRecord(
      String sessionId,
      Long userId,
      Long orgId,
      String orgCode,
      String username,
      String displayName,
      Instant issuedAt,
      Instant absoluteExpireAt
  ) {
  }
}
