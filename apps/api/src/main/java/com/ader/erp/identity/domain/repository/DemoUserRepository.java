package com.ader.erp.identity.domain.repository;

import com.ader.erp.identity.domain.model.DemoUserAccount;
import java.util.Optional;

public interface DemoUserRepository {

  Optional<DemoUserAccount> findByOrgCodeAndUsername(String orgCode, String username);

  Optional<DemoUserAccount> findByUserId(Long userId);
}
