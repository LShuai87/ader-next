package com.ader.erp.identity.api.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
    @NotBlank(message = "组织编码不能为空")
    String orgCode,
    @NotBlank(message = "账号不能为空")
    String username,
    @NotBlank(message = "密码不能为空")
    String password
) {
}
