package com.ader.erp.identity.api;

import com.ader.erp.common.audit.AuditRequestContext;
import com.ader.erp.common.response.ApiResponse;
import com.ader.erp.common.security.AppPrincipal;
import com.ader.erp.identity.api.request.LoginRequest;
import com.ader.erp.identity.api.response.CurrentUserResponse;
import com.ader.erp.identity.api.response.LoginResponse;
import com.ader.erp.identity.api.response.MenuSnapshotResponse;
import com.ader.erp.identity.application.service.AuthApplicationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AuthApplicationService authApplicationService;

  public AuthController(AuthApplicationService authApplicationService) {
    this.authApplicationService = authApplicationService;
  }

  @PostMapping("/login")
  public ApiResponse<LoginResponse> login(
      @Valid @RequestBody LoginRequest request,
      HttpServletRequest httpServletRequest
  ) {
    return ApiResponse.success(authApplicationService.login(request, AuditRequestContext.from(httpServletRequest)));
  }

  @PostMapping("/logout")
  public ApiResponse<Void> logout(
      @AuthenticationPrincipal AppPrincipal principal,
      HttpServletRequest httpServletRequest
  ) {
    authApplicationService.logout(principal, AuditRequestContext.from(httpServletRequest));
    return ApiResponse.success();
  }

  @GetMapping("/me")
  public ApiResponse<CurrentUserResponse> currentUser(@AuthenticationPrincipal AppPrincipal principal) {
    return ApiResponse.success(authApplicationService.getCurrentUser(principal));
  }

  @GetMapping("/menus")
  public ApiResponse<MenuSnapshotResponse> menus(@AuthenticationPrincipal AppPrincipal principal) {
    return ApiResponse.success(authApplicationService.getMenus(principal));
  }
}
