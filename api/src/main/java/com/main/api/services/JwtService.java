package com.main.api.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  @Value("${jwt.secret:mi-clave-secreta-muy-larga-y-segura-para-produccion}")
  private String secretKey;

  @Value("${jwt.expiration:86400000}")
  private long expirationTime;

  public String generateToken(String email) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expirationTime);

    SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());

    return Jwts.builder()
      .subject(email)
      .issuedAt(now)
      .expiration(expiryDate)
      .signWith(key)
      .compact();
  }

  public String extractEmail(String token) {
    try {
      SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
      Claims claims = Jwts.parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token)
        .getPayload();
      return claims.getSubject();
    } catch (Exception e) {
      return null;
    }
  }

  public boolean isTokenValid(String token) {
    try {
      SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
      Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  public Date getExpirationDate(String token) {
    try {
      SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
      Claims claims = Jwts.parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token)
        .getPayload();
      return claims.getExpiration();
    } catch (Exception e) {
      return null;
    }
  }
}
