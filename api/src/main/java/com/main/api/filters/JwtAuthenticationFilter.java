package com.main.api.filters;

import com.main.api.services.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtService jwtService;

  public JwtAuthenticationFilter(JwtService jwtService) {
    this.jwtService = jwtService;
  }

  @Override
  protected void doFilterInternal(
    HttpServletRequest request,
    HttpServletResponse response,
    FilterChain filterChain
  ) throws ServletException, IOException {
    try {
      String token = getTokenFromRequest(request);

      if (token != null && jwtService.isTokenValid(token)) {
        // Extraer email del token
        String email = jwtService.extractEmail(token);

        // Crear autenticación
        UsernamePasswordAuthenticationToken auth =
          new UsernamePasswordAuthenticationToken(email, null, null);

        // Guardar en SecurityContext
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    } catch (Exception e) {
      // Si hay error, continuar sin autenticación
      logger.error("Error validando JWT", e);
    }

    filterChain.doFilter(request, response);
  }

  private String getTokenFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");

    if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
      return bearerToken.substring(7); // Remover "Bearer "
    }

    return null;
  }
}
