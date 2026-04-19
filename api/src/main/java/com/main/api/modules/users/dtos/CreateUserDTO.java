package com.main.api.modules.users.dtos;

import jakarta.validation.constraints.*;

public class CreateUserDTO {

  @NotBlank(message = "Name is required")
  @Size(min = 2, max = 255)
  private String name;

  @Email
  @NotBlank(message = "Email is required")
  @Size(min = 5, max = 255)
  private String email;

  @NotNull(message = "Role ID is required")
  private Long roleId;

  public CreateUserDTO() {}

  public CreateUserDTO(String name, String email, Long roleId) {
    this.name = name;
    this.email = email;
    this.roleId = roleId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public Long getRoleId() {
    return roleId;
  }

  public void setRoleId(Long roleId) {
    this.roleId = roleId;
  }
}
