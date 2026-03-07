package com.ader.erp.identity.infrastructure.repository;

import com.ader.erp.identity.domain.model.CurrentOrg;
import com.ader.erp.identity.domain.model.DemoUserAccount;
import com.ader.erp.identity.domain.model.MenuNode;
import com.ader.erp.identity.domain.model.MenuSnapshot;
import com.ader.erp.identity.domain.model.PermissionGrants;
import com.ader.erp.identity.domain.repository.DemoUserRepository;
import jakarta.annotation.PostConstruct;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryDemoUserRepository implements DemoUserRepository {

  private static final CurrentOrg DEFAULT_ORG = new CurrentOrg(1L, "ADER", "Ader Demo");

  private final PasswordEncoder passwordEncoder;
  private final Map<String, DemoUserAccount> usersByCompositeKey = new LinkedHashMap<>();
  private final Map<Long, DemoUserAccount> usersById = new LinkedHashMap<>();

  public InMemoryDemoUserRepository(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  @PostConstruct
  void initialize() {
    register(new DemoUserAccount(
        1L,
        DEFAULT_ORG.code(),
        DEFAULT_ORG,
        "admin",
        "系统管理员",
        passwordEncoder.encode("admin123"),
        "ENABLED",
        List.of("SYS_ADMIN"),
        buildAdminSnapshot()
    ));

    register(new DemoUserAccount(
        2L,
        DEFAULT_ORG.code(),
        DEFAULT_ORG,
        "sales",
        "销售员",
        passwordEncoder.encode("sales123"),
        "ENABLED",
        List.of("SALES_CLERK"),
        buildSalesSnapshot()
    ));

    register(new DemoUserAccount(
        3L,
        DEFAULT_ORG.code(),
        DEFAULT_ORG,
        "warehouse",
        "仓库员",
        passwordEncoder.encode("warehouse123"),
        "ENABLED",
        List.of("WAREHOUSE_CLERK"),
        buildWarehouseSnapshot()
    ));
  }

  @Override
  public Optional<DemoUserAccount> findByOrgCodeAndUsername(String orgCode, String username) {
    return Optional.ofNullable(usersByCompositeKey.get(buildKey(orgCode, username)));
  }

  @Override
  public Optional<DemoUserAccount> findByUserId(Long userId) {
    return Optional.ofNullable(usersById.get(userId));
  }

  private void register(DemoUserAccount account) {
    usersByCompositeKey.put(buildKey(account.orgCode(), account.username()), account);
    usersById.put(account.userId(), account);
  }

  private String buildKey(String orgCode, String username) {
    return orgCode + "::" + username;
  }

  private MenuSnapshot buildAdminSnapshot() {
    return new MenuSnapshot(
        OffsetDateTime.now().toString(),
        "dashboard.home",
        List.of(
            buildDashboardMenu(),
            new MenuNode(
                "menu.system",
                "系统管理",
                "pi pi-cog",
                null,
                null,
                null,
                List.of(
                    new MenuNode("menu.system.roles", "角色管理", "pi pi-id-card", "system.role.list", "system.role.list", "system.role.page", List.of())
                )
            ),
            buildSalesMenu(),
            buildInventoryMenu()
        ),
        new PermissionGrants(
            Set.of(
                "dashboard.home.page",
                "system.role.page",
                "sales.order.page",
                "inventory.txn.page",
                "inventory.balance.page"
            ),
            Set.of(
                "system.role.create",
                "system.role.edit",
                "sales.order.create",
                "sales.order.export",
                "inventory.txn.create",
                "inventory.txn.export",
                "inventory.balance.export"
            ),
            Map.of("sales.order.amount", "EDITABLE"),
            Map.of("sales.order", "ALL", "inventory.txn", "ALL")
        )
    );
  }

  private MenuSnapshot buildSalesSnapshot() {
    return new MenuSnapshot(
        OffsetDateTime.now().toString(),
        "sales.order.list",
        List.of(buildDashboardMenu(), buildSalesMenu()),
        new PermissionGrants(
            Set.of("dashboard.home.page", "sales.order.page"),
            Set.of("sales.order.create", "sales.order.export"),
            Map.of("sales.order.amount", "EDITABLE"),
            Map.of("sales.order", "SELF")
        )
    );
  }

  private MenuSnapshot buildWarehouseSnapshot() {
    return new MenuSnapshot(
        OffsetDateTime.now().toString(),
        "inventory.txn.list",
        List.of(buildDashboardMenu(), buildInventoryMenu()),
        new PermissionGrants(
            Set.of("dashboard.home.page", "inventory.txn.page", "inventory.balance.page"),
            Set.of("inventory.txn.create", "inventory.txn.export", "inventory.balance.export"),
            Map.of(),
            Map.of("inventory.txn", "WAREHOUSE", "inventory.balance", "WAREHOUSE")
        )
    );
  }

  private MenuNode buildDashboardMenu() {
    return new MenuNode(
        "menu.dashboard",
        "工作台",
        "pi pi-home",
        null,
        null,
        null,
        List.of(
            new MenuNode("menu.dashboard.home", "工作台首页", "pi pi-home", "dashboard.home", "dashboard.home", "dashboard.home.page", List.of())
        )
    );
  }

  private MenuNode buildSalesMenu() {
    return new MenuNode(
        "menu.sales",
        "销售",
        "pi pi-shopping-cart",
        null,
        null,
        null,
        List.of(
            new MenuNode("menu.sales.orders", "销售订单", "pi pi-file", "sales.order.list", "sales.order.list", "sales.order.page", List.of())
        )
    );
  }

  private MenuNode buildInventoryMenu() {
    return new MenuNode(
        "menu.inventory",
        "库存",
        "pi pi-box",
        null,
        null,
        null,
        List.of(
            new MenuNode("menu.inventory.txns", "库存事务", "pi pi-arrow-right-arrow-left", "inventory.txn.list", "inventory.txn.list", "inventory.txn.page", List.of()),
            new MenuNode("menu.inventory.balance", "库存余额", "pi pi-database", "inventory.balance.list", "inventory.balance.list", "inventory.balance.page", List.of())
        )
    );
  }
}
