package com.ader.erp.identity.domain.repository;

import com.ader.erp.identity.domain.model.AuthSession;
import java.util.Optional;

public interface AuthSessionRepository {

  void save(AuthSession session, String clientIpHash, String userAgentHash);

  Optional<AuthSession> findActiveById(String sessionId);

  void invalidate(String sessionId);
}
