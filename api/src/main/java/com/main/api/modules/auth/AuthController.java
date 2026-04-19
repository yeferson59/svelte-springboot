package com.main.api.modules.auth;

import com.main.api.modules.auth.dtos.LoginDTO;
import com.main.api.modules.auth.dtos.LoginResponseDTO;
import com.main.api.modules.auth.dtos.RegisterDTO;
import com.main.api.modules.auth.entities.Session;
import com.main.api.services.JwtService;
import jakarta.validation.Valid;
import java.util.Date;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/auth")
public class AuthController {

  private final AuthService authService;
  private final JwtService jwtService;

  public AuthController(AuthService authService, JwtService jwtService) {
    this.authService = authService;
    this.jwtService = jwtService;
  }

  @PostMapping("/register")
  @ResponseStatus(HttpStatus.CREATED)
  public AuthResponse register(@Valid @RequestBody RegisterDTO dto) {
    Session session = this.authService.register(dto);
    return AuthResponse.from(session);
  }

  @PostMapping("/login")
  @ResponseStatus(HttpStatus.OK)
  public LoginResponseDTO login(@Valid @RequestBody LoginDTO dto) {
    this.authService.login(dto);

    // Generar JWT
    String token = jwtService.generateToken(dto.getEmail());

    // Retornar token
    return new LoginResponseDTO(token, "Bearer", dto.getEmail());
  }

  public static class AuthResponse {

    private Long userId;
    private String token;
    private Date expiresAt;

    public AuthResponse() {}

    public AuthResponse(Long userId, String token, Date expiresAt) {
      this.userId = userId;
      this.token = token;
      this.expiresAt = expiresAt;
    }

    public static AuthResponse from(Session session) {
      return new AuthResponse(
        session.getUser().getId(),
        session.getToken(),
        session.getExpiresAt()
      );
    }

    public Long getUserId() {
      return userId;
    }

    public void setUserId(Long userId) {
      this.userId = userId;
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
  }
}
