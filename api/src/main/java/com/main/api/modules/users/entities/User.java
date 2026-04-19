package com.main.api.modules.users.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.main.api.modules.auth.entities.Account;
import com.main.api.modules.auth.entities.Session;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Table(name = "users")
@Entity(name = "User")
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 255)
  private String name;

  @Column(nullable = false, unique = true, length = 255)
  private String email;

  @ManyToOne
  @JoinColumn(name = "role_id", nullable = false)
  private Role role;

  @OneToMany(mappedBy = "user")
  @JsonIgnore
  private List<Account> accounts = new ArrayList<>();

  @OneToMany(mappedBy = "user")
  @JsonIgnore
  private List<Session> sessions = new ArrayList<>();

  public User() {}

  public User(
    Long id,
    String name,
    String email,
    Role role,
    List<Account> accounts,
    List<Session> sessions
  ) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.role = role;
    this.accounts = accounts;
    this.sessions = sessions;
  }

  public User(String name, String email, Role role) {
    this.name = name;
    this.email = email;
    this.role = role;
  }

  public Long getId() {
    return this.id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getName() {
    return this.name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEmail() {
    return this.email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public Role getRole() {
    return this.role;
  }

  public void setRole(Role role) {
    this.role = role;
  }

  public List<Account> getAccounts() {
    return this.accounts;
  }

  public void setAccounts(List<Account> accounts) {
    this.accounts = accounts;
  }

  public List<Session> getSessions() {
    return this.sessions;
  }

  public void setSessions(List<Session> sessions) {
    this.sessions = sessions;
  }
}
