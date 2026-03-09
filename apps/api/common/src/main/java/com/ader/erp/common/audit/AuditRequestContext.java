package com.ader.erp.common.audit;

import com.ader.erp.common.util.TraceIdHolder;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.http.HttpHeaders;
import org.springframework.util.StringUtils;

public record AuditRequestContext(
    String traceId,
    String path,
    String method,
    String clientIpHash,
    String userAgentHash
) {

  private static final int HASH_PREFIX_LENGTH = 32;

  public static AuditRequestContext from(HttpServletRequest request) {
    return new AuditRequestContext(
        TraceIdHolder.getTraceId(),
        request.getRequestURI(),
        request.getMethod(),
        hashValue(resolveClientIp(request)),
        hashValue(request.getHeader(HttpHeaders.USER_AGENT))
    );
  }

  private static String resolveClientIp(HttpServletRequest request) {
    String forwardedFor = request.getHeader("X-Forwarded-For");
    if (StringUtils.hasText(forwardedFor)) {
      return forwardedFor.split(",")[0].trim();
    }

    String realIp = request.getHeader("X-Real-Ip");
    if (StringUtils.hasText(realIp)) {
      return realIp.trim();
    }

    return request.getRemoteAddr();
  }

  private static String hashValue(String rawValue) {
    if (!StringUtils.hasText(rawValue)) {
      return null;
    }

    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      byte[] bytes = digest.digest(rawValue.trim().getBytes(StandardCharsets.UTF_8));
      StringBuilder builder = new StringBuilder(bytes.length * 2);
      for (byte value : bytes) {
        builder.append(Character.forDigit((value >> 4) & 0xF, 16));
        builder.append(Character.forDigit(value & 0xF, 16));
      }
      return builder.substring(0, Math.min(builder.length(), HASH_PREFIX_LENGTH));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("Missing SHA-256 support", exception);
    }
  }
}
