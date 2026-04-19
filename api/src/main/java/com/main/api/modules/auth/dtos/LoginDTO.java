package com.main.api.modules.auth.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class LoginDTO {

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

  public LoginDTO() {}

  public LoginDTO(String email, String password) {
    this.email = email;
    this.password = password;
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
