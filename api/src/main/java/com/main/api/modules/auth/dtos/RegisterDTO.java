package com.main.api.modules.auth.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterDTO {

  @NotBlank(message = "El nombre es obligatorio")
  @Size(
    min = 2,
    max = 100,
    message = "El nombre debe tener entre 2 y 100 caracteres"
  )
  private String name;

  @NotBlank(message = "El email es obligatorio")
  @Email(message = "El email no es válido")
  @Size(max = 255, message = "El email no debe superar 255 caracteres")
  private String email;

  @NotBlank(message = "La contraseña es obligatoria")
  @Size(
    min = 8,
    max = 72,
    message = "La contraseña debe tener entre 8 y 72 caracteres"
  )
  private String password;

  public RegisterDTO() {}

  public RegisterDTO(String name, String email, String password) {
    this.name = name;
    this.email = email;
    this.password = password;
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

  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }
}
