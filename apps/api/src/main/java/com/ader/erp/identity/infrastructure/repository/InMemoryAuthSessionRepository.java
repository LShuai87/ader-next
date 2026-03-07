package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.identity.domain.model.AuthSession;
import com.ader.erp.identity.domain.repository.AuthSessionRepository;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryAuthSessionRepository implements AuthSessionRepository {

  private final Map<String, AuthSession> sessions = new ConcurrentHashMap<>();

  @Override
  public void save(AuthSession session) {
    sessions.put(session.getSessionId(), session);
  }

  @Override
  public Optional<AuthSession> findActiveById(String sessionId) {
    AuthSession session = sessions.get(sessionId);

    if (session == null || !session.isActive() || session.isExpired(Instant.now())) {
      return Optional.empty();
    }

    return Optional.of(session);
  }

  @Override
  public void invalidate(String sessionId) {
    AuthSession session = sessions.get(sessionId);

    if (session != null) {
      session.invalidate();
    }
  }
}
