package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.identity.domain.model.CurrentOrg;
import com.ader.erp.identity.domain.model.DemoUserAccount;
import com.ader.erp.identity.domain.model.MenuSnapshot;
import com.ader.erp.identity.domain.repository.DemoUserRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class MybatisDemoUserRepository implements DemoUserRepository {

  private final MybatisIdentityQuerySupport querySupport;

  public MybatisDemoUserRepository(MybatisIdentityQuerySupport querySupport) {
    this.querySupport = querySupport;
  }

  @Override
  public Optional<DemoUserAccount> findByOrgCodeAndUsername(String orgCode, String username) {
    return querySupport.findAccountByOrgCodeAndUsername(orgCode, username).map(this::toAccount);
  }

  @Override
  public Optional<DemoUserAccount> findByUserId(Long userId) {
    return querySupport.findAccountByUserId(userId).map(this::toAccount);
  }

  private DemoUserAccount toAccount(MybatisIdentityQuerySupport.AccountRecord accountRecord) {
    List<String> roleCodes = querySupport.loadRoleCodes(accountRecord.userId());
    MenuSnapshot menuSnapshot = querySupport.loadMenuSnapshot(accountRecord.userId());

    return new DemoUserAccount(
        accountRecord.userId(),
        accountRecord.orgCode(),
        new CurrentOrg(accountRecord.orgId(), accountRecord.orgCode(), accountRecord.orgName()),
        accountRecord.username(),
        accountRecord.displayName(),
        accountRecord.encodedPassword(),
        accountRecord.status(),
        roleCodes,
        menuSnapshot
    );
  }
}
