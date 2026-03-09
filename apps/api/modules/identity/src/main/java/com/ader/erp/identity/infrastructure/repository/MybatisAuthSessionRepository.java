package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.common.util.TraceIdHolder;
import com.ader.erp.identity.domain.model.AuthSession;
import com.ader.erp.identity.domain.repository.AuthSessionRepository;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class MybatisAuthSessionRepository implements AuthSessionRepository {

  private final AuthSessionMapper authSessionMapper;
  private final MybatisIdentityQuerySupport querySupport;

  public MybatisAuthSessionRepository(
      AuthSessionMapper authSessionMapper,
      MybatisIdentityQuerySupport querySupport
  ) {
    this.authSessionMapper = authSessionMapper;
    this.querySupport = querySupport;
  }

  @Override
  public void save(AuthSession session, String clientIpHash, String userAgentHash) {
    Instant now = Instant.now();
    authSessionMapper.insertSession(
        session.getSessionId(),
        session.getUserId(),
        session.getOrgId(),
        toOffsetDateTime(session.getIssuedAt()),
        toOffsetDateTime(session.getIssuedAt()),
        toOffsetDateTime(session.getAbsoluteExpireAt()),
        clientIpHash,
        userAgentHash,
        Optional.ofNullable(TraceIdHolder.getTraceId()).orElse("trace-" + now.toEpochMilli())
    );
  }

  @Override
  @Transactional(propagation = Propagation.REQUIRES_NEW)
  public Optional<AuthSession> findActiveById(String sessionId) {
    OffsetDateTime now = toOffsetDateTime(Instant.now());
    authSessionMapper.expireSession(sessionId, now);

    AuthSessionMapper.SessionRow sessionRow = authSessionMapper.findActiveSession(sessionId, now);
    if (sessionRow == null) {
      return Optional.empty();
    }

    authSessionMapper.touchSession(sessionId, now);

    List<String> roleCodes = querySupport.loadRoleCodes(sessionRow.userId());
    Set<String> permissionCodes = querySupport.loadGrantedPermissionCodes(sessionRow.userId());

    return Optional.of(new AuthSession(
        sessionRow.sessionId(),
        sessionRow.userId(),
        sessionRow.orgId(),
        sessionRow.orgCode(),
        sessionRow.username(),
        sessionRow.displayName(),
        roleCodes,
        permissionCodes,
        sessionRow.issuedAt().toInstant(),
        sessionRow.absoluteExpireAt().toInstant()
    ));
  }

  @Override
  public void invalidate(String sessionId) {
    authSessionMapper.invalidateSession(sessionId, toOffsetDateTime(Instant.now()));
  }

  private static OffsetDateTime toOffsetDateTime(Instant instant) {
    return OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
  }
}
