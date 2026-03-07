package com.ader.erp.common.response;

import com.ader.erp.common.util.TraceIdHolder;

public record ApiResponse<T>(
    String code,
    String message,
    T data,
    String traceId
) {

  public static <T> ApiResponse<T> success(T data) {
    return new ApiResponse<>("OK", "success", data, TraceIdHolder.getTraceId());
  }

  public static ApiResponse<Void> success() {
    return new ApiResponse<>("OK", "success", null, TraceIdHolder.getTraceId());
  }

  public static ApiResponse<Void> failure(String code, String message) {
    return new ApiResponse<>(code, message, null, TraceIdHolder.getTraceId());
  }
}
