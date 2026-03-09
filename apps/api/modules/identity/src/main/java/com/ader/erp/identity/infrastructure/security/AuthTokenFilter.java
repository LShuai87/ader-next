package com.ader.erp.identity.infrastructure.security;

import com.ader.erp.common.security.AppPrincipal;
import com.ader.erp.common.security.JwtTokenService;
import com.ader.erp.identity.domain.repository.AuthSessionRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.stream.Collectors;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

  private final JwtTokenService jwtTokenService;
  private final AuthSessionRepository authSessionRepository;

  public AuthTokenFilter(JwtTokenService jwtTokenService, AuthSessionRepository authSessionRepository) {
    this.jwtTokenService = jwtTokenService;
    this.authSessionRepository = authSessionRepository;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain
  ) throws ServletException, IOException {
    String headerValue = request.getHeader(HttpHeaders.AUTHORIZATION);

    if (!StringUtils.hasText(headerValue) || !headerValue.startsWith("Bearer ")) {
      filterChain.doFilter(request, response);
      return;
    }

    String token = headerValue.substring(7);

    try {
      JwtTokenService.JwtClaims claims = jwtTokenService.parse(token);
      authSessionRepository.findActiveById(claims.sessionId()).ifPresent(session -> {
        AppPrincipal principal = session.toPrincipal();
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            principal,
            token,
            principal.permissionCodes().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet())
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
      });
    } catch (JwtException exception) {
      SecurityContextHolder.clearContext();
    }

    filterChain.doFilter(request, response);
  }
}
