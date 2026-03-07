package com.ader.erp.identity.api;

import com.ader.erp.common.response.ApiResponse;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/roles")
public class RoleController {

  @GetMapping
  @PreAuthorize("hasAuthority('system.role.page')")
  public ApiResponse<List<RoleSummary>> listRoles() {
    return ApiResponse.success(List.of(
        new RoleSummary("SYS_ADMIN", "系统管理员"),
        new RoleSummary("SALES_CLERK", "销售员"),
        new RoleSummary("WAREHOUSE_CLERK", "仓库员")
    ));
  }

  public record RoleSummary(String code, String name) {
  }
}
