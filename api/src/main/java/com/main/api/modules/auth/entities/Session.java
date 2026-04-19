package com.main.api.modules.auth.entities;

import com.main.api.modules.users.entities.User;
import jakarta.persistence.*;
import java.util.Date;

@Table(name = "sessions")
@Entity(name = "Session")
public class Session {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Column(nullable = false)
  private String token;

  @Column(nullable = false)
  private Date expiresAt;

  @Column(nullable = true)
  private String ipAddress;

  @Column(nullable = true)
  private String userAgent;

  @Column(nullable = false)
  private Date updatedAt;

  @Column(nullable = false)
  private Date createdAt;

  public Session() {}

  public Session(
    User user,
    String token,
    Date expiresAt,
    String ipAddress,
    String userAgent
  ) {
    this.user = user;
    this.token = token;
    this.expiresAt = expiresAt;
    this.ipAddress = ipAddress;
    this.userAgent = userAgent;
    this.updatedAt = new Date();
    this.createdAt = new Date();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public Date getExpiresAt() {
    return expiresAt;
  }

  public void setExpiresAt(Date expiresAt) {
    this.expiresAt = expiresAt;
  }

  public String getIpAddress() {
    return ipAddress;
  }

  public void setIpAddress(String ipAddress) {
    this.ipAddress = ipAddress;
  }

  public String getUserAgent() {
    return userAgent;
  }

  public void setUserAgent(String userAgent) {
    this.userAgent = userAgent;
  }

  public Date getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Date updatedAt) {
    this.updatedAt = updatedAt;
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }
}
