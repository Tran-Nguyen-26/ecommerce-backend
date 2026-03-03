package com.ttn.ecommerce.infrastructure.security;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ttn.ecommerce.modules.user.infrastructure.UserJpaRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtService jwtService;
  private final UserJpaRepository userRepository;

  @Override
  protected void doFilterInternal(HttpServletRequest request,
          HttpServletResponse response, FilterChain chain)
          throws ServletException, IOException {

    String authHeader = request.getHeader("Authorization");

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      chain.doFilter(request, response);
      return;
    }

    String token = authHeader.substring(7);

    if (!jwtService.isTokenValid(token)) {
      chain.doFilter(request, response);
      return;
    }

    UUID userId = jwtService.extractUserId(token);
    userRepository.findById(userId).ifPresent(user -> {
      UsernamePasswordAuthenticationToken auth =
        new UsernamePasswordAuthenticationToken(
          userId.toString(), null,
          List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
      auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
      SecurityContextHolder.getContext().setAuthentication(auth);
    });

    chain.doFilter(request, response);
  }
}