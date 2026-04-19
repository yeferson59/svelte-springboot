package com.main.api.modules.auth.entities;

import com.main.api.modules.users.entities.User;
import jakarta.persistence.*;
import java.util.Date;

@Table(name = "accounts")
@Entity(name = "Account")
public class Account {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  private Long accountId;

  @Column(nullable = false)
  private String providerId;

  @Column(nullable = false)
  private String accessToken;

  @Column(nullable = true)
  private String refreshToken;

  @Column(nullable = false)
  private Date accessTokenExpiresAt;

  @Column(nullable = true)
  private Date refreshTokenExpiresAt;

  @Column(nullable = true)
  private String scope;

  @Column(nullable = true)
  private String idToken;

  @Column(nullable = true)
  private String password;

  @Column(nullable = false)
  private Date updatedAt;

  @Column(nullable = false)
  private Date createdAt;

  public Account() {}

  public Account(
    User user,
    Long accountId,
    String providerId,
    String accessToken,
    Date accessTokenExpiresAt
  ) {
    this.user = user;
    this.accountId = accountId;
    this.providerId = providerId;
    this.accessToken = accessToken;
    this.accessTokenExpiresAt = accessTokenExpiresAt;
    this.updatedAt = new Date();
    this.createdAt = new Date();
  }

  public Long getId() {
    return this.id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public User getUser() {
    return this.user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public Long getAccountId() {
    return this.accountId;
  }

  public void setAccountId(Long accountId) {
    this.accountId = accountId;
  }

  public String getProviderId() {
    return this.providerId;
  }

  public void setProviderId(String providerId) {
    this.providerId = providerId;
  }

  public String getAccessToken() {
    return this.accessToken;
  }

  public void setAccessToken(String accessToken) {
    this.accessToken = accessToken;
  }

  public String getRefreshToken() {
    return this.refreshToken;
  }

  public void setRefreshToken(String refreshToken) {
    this.refreshToken = refreshToken;
  }

  public Date getAccessTokenExpiresAt() {
    return this.accessTokenExpiresAt;
  }

  public void setAccessTokenExpiresAt(Date accessTokenExpiresAt) {
    this.accessTokenExpiresAt = accessTokenExpiresAt;
  }

  public Date getRefreshTokenExpiresAt() {
    return this.refreshTokenExpiresAt;
  }

  public void setRefreshTokenExpiresAt(Date refreshTokenExpiresAt) {
    this.refreshTokenExpiresAt = refreshTokenExpiresAt;
  }

  public String getScope() {
    return this.scope;
  }

  public void setScope(String scope) {
    this.scope = scope;
  }

  public String getIdToken() {
    return this.idToken;
  }

  public void setIdToken(String idToken) {
    this.idToken = idToken;
  }

  public String getPassword() {
    return this.password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public Date getUpdatedAt() {
    return this.updatedAt;
  }

  public void setUpdatedAt(Date updatedAt) {
    this.updatedAt = updatedAt;
  }

  public Date getCreatedAt() {
    return this.createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }
}
