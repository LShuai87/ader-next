package com.ader.erp.identity.application.service;

import com.ader.erp.common.audit.AuditRequestContext;
import com.ader.erp.common.audit.SecurityAuditService;
import com.ader.erp.common.config.JwtProperties;
import com.ader.erp.common.exception.ApiException;
import com.ader.erp.common.security.AppPrincipal;
import com.ader.erp.common.security.JwtTokenService;
import com.ader.erp.identity.api.request.LoginRequest;
import com.ader.erp.identity.api.response.CurrentUserResponse;
import com.ader.erp.identity.api.response.LoginResponse;
import com.ader.erp.identity.api.response.MenuSnapshotResponse;
import com.ader.erp.identity.domain.model.AuthSession;
import com.ader.erp.identity.domain.model.DemoUserAccount;
import com.ader.erp.identity.domain.model.MenuNode;
import com.ader.erp.identity.domain.model.MenuSnapshot;
import com.ader.erp.identity.domain.repository.AuthSessionRepository;
import com.ader.erp.identity.domain.repository.DemoUserRepository;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthApplicationService {

  private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

  private final DemoUserRepository demoUserRepository;
  private final AuthSessionRepository authSessionRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtTokenService jwtTokenService;
  private final JwtProperties jwtProperties;
  private final SecurityAuditService securityAuditService;

  public AuthApplicationService(
      DemoUserRepository demoUserRepository,
      AuthSessionRepository authSessionRepository,
      PasswordEncoder passwordEncoder,
      JwtTokenService jwtTokenService,
      JwtProperties jwtProperties,
      SecurityAuditService securityAuditService
  ) {
    this.demoUserRepository = demoUserRepository;
    this.authSessionRepository = authSessionRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtTokenService = jwtTokenService;
    this.jwtProperties = jwtProperties;
    this.securityAuditService = securityAuditService;
  }

  @Transactional
  public LoginResponse login(LoginRequest request, AuditRequestContext requestContext) {
    long startedAt = System.nanoTime();

    DemoUserAccount account = demoUserRepository.findByOrgCodeAndUsername(request.orgCode(), request.username())
        .orElseThrow(() -> loginFailure(
            null,
            request,
            requestContext,
            "INVALID_CREDENTIALS",
            startedAt,
            HttpStatus.UNAUTHORIZED,
            "AUTH_UNAUTHORIZED",
            "账号或密码错误"
        ));

    if (!passwordEncoder.matches(request.password(), account.encodedPassword())) {
      throw loginFailure(
          account.currentOrg().id(),
          request,
          requestContext,
          "INVALID_CREDENTIALS",
          startedAt,
          HttpStatus.UNAUTHORIZED,
          "AUTH_UNAUTHORIZED",
          "账号或密码错误"
      );
    }

    if (!"ENABLED".equals(account.status())) {
      throw loginFailure(
          account.currentOrg().id(),
          request,
          requestContext,
          "ACCOUNT_DISABLED",
          startedAt,
          HttpStatus.FORBIDDEN,
          "AUTH_FORBIDDEN",
          "账号已停用"
      );
    }

    Instant issuedAt = Instant.now();
    Instant expiresAt = issuedAt.plusSeconds(jwtProperties.ttlMinutes() * 60);
    String sessionId = "sess_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

    AuthSession session = new AuthSession(
        sessionId,
        account.userId(),
        account.currentOrg().id(),
        account.currentOrg().code(),
        account.username(),
        account.displayName(),
        account.roleCodes(),
        account.menuSnapshot().grants().flattenPermissionCodes(),
        issuedAt,
        expiresAt
    );
    authSessionRepository.save(session, requestContext.clientIpHash(), requestContext.userAgentHash());

    AppPrincipal principal = session.toPrincipal();
    String accessToken = jwtTokenService.generateToken(principal, issuedAt, expiresAt);
    securityAuditService.recordLoginSuccess(principal, requestContext, elapsedMillis(startedAt));

    return new LoginResponse(
        accessToken,
        "Bearer",
        sessionId,
        ISO_FORMATTER.format(expiresAt.atOffset(ZoneOffset.ofHours(8))),
        new LoginResponse.CurrentOrgPayload(
            account.currentOrg().id(),
            account.currentOrg().code(),
            account.currentOrg().name()
        )
    );
  }

  @Transactional
  public CurrentUserResponse getCurrentUser(AppPrincipal principal) {
    DemoUserAccount account = loadAccount(principal.userId());
    AuthSession session = authSessionRepository.findActiveById(principal.sessionId())
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "AUTH_UNAUTHORIZED", "会话已失效"));

    return new CurrentUserResponse(
        new CurrentUserResponse.UserPayload(account.userId(), account.username(), account.displayName(), account.status()),
        new CurrentUserResponse.CurrentOrgPayload(account.currentOrg().id(), account.currentOrg().code(), account.currentOrg().name()),
        account.roleCodes(),
        new CurrentUserResponse.SessionPayload(
            session.getSessionId(),
            ISO_FORMATTER.format(session.getIssuedAt().atOffset(ZoneOffset.ofHours(8))),
            ISO_FORMATTER.format(session.getAbsoluteExpireAt().atOffset(ZoneOffset.ofHours(8)))
        ),
        account.menuSnapshot().permissionVersion()
    );
  }

  @Transactional(readOnly = true)
  public MenuSnapshotResponse getMenus(AppPrincipal principal) {
    MenuSnapshot snapshot = loadAccount(principal.userId()).menuSnapshot();

    return new MenuSnapshotResponse(
        snapshot.permissionVersion(),
        snapshot.defaultRoute(),
        snapshot.menus().stream().map(this::mapMenuNode).toList(),
        new MenuSnapshotResponse.GrantsPayload(
            snapshot.grants().pagePermCodes(),
            snapshot.grants().actionPermCodes(),
            snapshot.grants().fieldRules(),
            snapshot.grants().dataScopes()
        )
    );
  }

  @Transactional
  public void logout(AppPrincipal principal, AuditRequestContext requestContext) {
    long startedAt = System.nanoTime();
    authSessionRepository.invalidate(principal.sessionId());
    securityAuditService.recordLogoutSuccess(principal, requestContext, elapsedMillis(startedAt));
  }

  private DemoUserAccount loadAccount(Long userId) {
    return demoUserRepository.findByUserId(userId)
        .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "AUTH_UNAUTHORIZED", "用户不存在或会话无效"));
  }

  private MenuSnapshotResponse.MenuNodePayload mapMenuNode(MenuNode node) {
    List<MenuSnapshotResponse.MenuNodePayload> children = node.children() == null
        ? List.of()
        : node.children().stream().map(this::mapMenuNode).toList();

    return new MenuSnapshotResponse.MenuNodePayload(
        node.menuKey(),
        node.title(),
        node.icon(),
        node.routeName(),
        node.pageKey(),
        node.pagePermCode(),
        children
    );
  }

  private ApiException loginFailure(
      Long orgId,
      LoginRequest request,
      AuditRequestContext requestContext,
      String reasonCode,
      long startedAt,
      HttpStatus httpStatus,
      String errorCode,
      String message
  ) {
    securityAuditService.recordLoginFailure(
        orgId,
        request.orgCode(),
        request.username(),
        reasonCode,
        requestContext,
        elapsedMillis(startedAt)
    );
    return new ApiException(httpStatus, errorCode, message);
  }

  private long elapsedMillis(long startedAt) {
    return Math.max(0L, (System.nanoTime() - startedAt) / 1_000_000L);
  }
}
