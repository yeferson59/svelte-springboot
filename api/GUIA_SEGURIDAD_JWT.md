# 🔐 Guía Completa: Seguridad con JWT en Spring Boot

## 🎯 ¿Qué es JWT?

JWT (JSON Web Token) es un estándar para autenticación segura:
- **J**SON **W**eb **T**oken
- Token sin estado (no necesita almacenarse en servidor)
- Se envía en cada request en el header `Authorization`
- Contiene información cifrada sobre el usuario

**Flujo:**
```
1. Usuario hace login → Recibe JWT
2. Usuario envía JWT en cada request → Server verifica
3. Si es válido → Accede al recurso
4. Si no es válido → Error 401 Unauthorized
```

---

## 📦 Paso 1: Agregar Dependencia JWT

Agrega esto a `pom.xml` en la sección `<dependencies>`:

```xml
<!-- JWT -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.3</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.3</version>
    <scope>runtime</scope>
</dependency>
```

Después ejecuta:
```bash
mvn clean install
```

---

## 🔧 Paso 2: Crear Servicio JWT

Crea archivo: `src/main/java/com/main/api/services/JwtService.java`

```java
package com.main.api.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

  @Value("${jwt.secret:mi-clave-secreta-muy-larga-y-segura-para-produccion}")
  private String secretKey;

  @Value("${jwt.expiration:86400000}") // 24 horas en milisegundos
  private long expirationTime;

  // Generar JWT
  public String generateToken(String email) {
    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + expirationTime);

    SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());

    return Jwts
      .builder()
      .subject(email)
      .issuedAt(now)
      .expiration(expiryDate)
      .signWith(key, SignatureAlgorithm.HS256)
      .compact();
  }

  // Extraer email del token
  public String extractEmail(String token) {
    try {
      SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
      Claims claims = Jwts
        .parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody();
      return claims.getSubject();
    } catch (Exception e) {
      return null;
    }
  }

  // Validar token
  public boolean isTokenValid(String token) {
    try {
      SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
      Jwts
        .parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token);
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  // Obtener tiempo de expiración
  public Date getExpirationDate(String token) {
    try {
      SecretKey key = Keys.hmacShaKeyFor(secretKey.getBytes());
      Claims claims = Jwts
        .parserBuilder()
        .setSigningKey(key)
        .build()
        .parseClaimsJws(token)
        .getBody();
      return claims.getExpiration();
    } catch (Exception e) {
      return null;
    }
  }
}
```

---

## 🛡️ Paso 3: Crear Filtro JWT

Crea archivo: `src/main/java/com/main/api/filters/JwtAuthenticationFilter.java`

```java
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
      // Extraer JWT del header
      String token = getTokenFromRequest(request);

      if (token != null && jwtService.isTokenValid(token)) {
        // Extraer email del token
        String email = jwtService.extractEmail(token);

        // Crear autenticación
        UsernamePasswordAuthenticationToken auth = 
          new UsernamePasswordAuthenticationToken(
            email,
            null,
            null
          );

        // Guardar en SecurityContext
        SecurityContextHolder.getContext().setAuthentication(auth);
      }
    } catch (Exception e) {
      // Si hay error, continuar sin autenticación
    }

    filterChain.doFilter(request, response);
  }

  // Extraer token del header Authorization
  private String getTokenFromRequest(HttpServletRequest request) {
    String bearerToken = request.getHeader("Authorization");
    
    if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
      return bearerToken.substring(7); // Remover "Bearer "
    }
    
    return null;
  }
}
```

---

## ⚙️ Paso 4: Actualizar SecurityConfig

Reemplaza tu `SecurityConfig.java`:

```java
package com.main.api.config;

import com.main.api.filters.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
    this.jwtAuthenticationFilter = jwtAuthenticationFilter;
  }

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
      .csrf(csrf -> csrf.disable())
      .sessionManagement(session -> 
        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
      )
      .authorizeHttpRequests(auth ->
        auth
          // 🔓 PÚBLICOS - Sin autenticación
          .requestMatchers(
            "/api/v1/auth/register",
            "/api/v1/auth/login",
            "/api/v1/auth/**"
          )
          .permitAll()
          
          // 🔐 PROTEGIDOS - Requieren JWT
          .requestMatchers("/api/v1/users/**")
          .authenticated()
          
          // El resto también requiere autenticación
          .anyRequest()
          .authenticated()
      )
      .addFilterBefore(
        jwtAuthenticationFilter,
        UsernamePasswordAuthenticationFilter.class
      )
      .formLogin(form -> form.disable())
      .httpBasic(http2 -> http2.disable());

    return http.build();
  }

  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
```

---

## 🔑 Paso 5: Actualizar AuthController

Necesitas crear un endpoint de login que retorne el JWT.

Crea/actualiza: `src/main/java/com/main/api/modules/auth/AuthController.java`

```java
package com.main.api.modules.auth;

import com.main.api.modules.auth.dtos.LoginDTO;
import com.main.api.modules.auth.dtos.LoginResponseDTO;
import com.main.api.services.JwtService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AuthService authService;
  private final JwtService jwtService;

  public AuthController(AuthService authService, JwtService jwtService) {
    this.authService = authService;
    this.jwtService = jwtService;
  }

  @PostMapping("/login")
  public LoginResponseDTO login(@Valid @RequestBody LoginDTO loginDTO) {
    // Validar credenciales
    var account = this.authService.validateCredentials(
      loginDTO.getEmail(),
      loginDTO.getPassword()
    );

    if (account == null) {
      throw new RuntimeException("Credenciales inválidas");
    }

    // Generar JWT
    String token = jwtService.generateToken(loginDTO.getEmail());

    // Retornar token
    return new LoginResponseDTO(token, "Bearer");
  }
}
```

---

## 📝 Paso 6: Crear DTOs

### LoginDTO.java
```java
package com.main.api.modules.auth.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginDTO {

  @Email(message = "Email inválido")
  private String email;

  @NotBlank(message = "La contraseña es requerida")
  private String password;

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
```

### LoginResponseDTO.java
```java
package com.main.api.modules.auth.dtos;

public class LoginResponseDTO {

  private String token;
  private String type;

  public LoginResponseDTO(String token, String type) {
    this.token = token;
    this.type = type;
  }

  public String getToken() {
    return token;
  }

  public void setToken(String token) {
    this.token = token;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }
}
```

---

## 🔑 Paso 7: Agregar propiedades JWT

En `application.properties`:

```properties
# JWT
jwt.secret=mi-clave-secreta-muy-larga-y-segura-para-produccion-cambiar-esto
jwt.expiration=86400000
```

---

## 🧪 Cómo Usar

### 1. Registrarse (si no existe endpoint)
```bash
curl -X POST "http://localhost:8080/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"user@email.com",
    "password":"password123"
  }'
```

### 2. Login - Obtener JWT
```bash
curl -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"user@email.com",
    "password":"password123"
  }'
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

### 3. Acceder a Usuarios Protegidos
```bash
curl "http://localhost:8080/api/v1/users/pagination?page=1&limit=10" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 4. Sin Token - Error 401
```bash
curl "http://localhost:8080/api/v1/users/pagination?page=1&limit=10"
```

**Respuesta:**
```
401 Unauthorized
```

---

## 🔐 Estructura de JWT

Un JWT tiene 3 partes separadas por `.`:

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSIsImlhdCI6MTcwNDExMjAwMCwiZXhwIjoxNzA0MTk4NDAwfQ.signature
```

1. **Header** (eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9)
   - Algoritmo y tipo

2. **Payload** (eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSI...)
   - Email, fecha emisión, expiración
   - Base64 encoded (NO encriptado)

3. **Signature** (signature)
   - Verificación de integridad con clave secreta

---

## 🎯 Flujo Completo

```
┌─────────────────────────────────────────────────────┐
│ 1. Usuario intenta login                            │
│    POST /api/v1/auth/login                          │
│    { email, password }                              │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 2. AuthController verifica credenciales             │
│    - ¿Email existe?                                 │
│    - ¿Contraseña es correcta?                       │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 3. JwtService genera token                          │
│    - Email como subject                             │
│    - Fecha actual                                   │
│    - Expiración + 24 horas                          │
│    - Firmado con clave secreta                      │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 4. Retorna token al cliente                         │
│    { token: "eyJhb...", type: "Bearer" }            │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 5. Cliente envía token en header Authorization      │
│    GET /api/v1/users/pagination                     │
│    Authorization: Bearer eyJhb...                   │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 6. JwtAuthenticationFilter intercepta request       │
│    - Extrae token del header                        │
│    - Valida firma y expiración                      │
│    - Extrae email                                   │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 7. Crea UsernamePasswordAuthenticationToken         │
│    - Subject: email del usuario                     │
│    - Se guarda en SecurityContext                   │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 8. SecurityConfig permite acceso                    │
│    - ✅ Token válido                                │
│    - Endpoint es /api/v1/users/** → autenticado    │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 9. Controller ejecuta lógica                        │
│    UserController.getUsersWithPagination()          │
└──────────────┬──────────────────────────────────────┘
               ↓
┌─────────────────────────────────────────────────────┐
│ 10. Retorna Page<User> con usuarios                 │
└─────────────────────────────────────────────────────┘
```

---

## ⚠️ Errores Comunes

### Error 1: "Invalid signature"
**Causa:** Clave secreta diferente en server
**Solución:** Usa la misma `jwt.secret` en properties

### Error 2: "Token expired"
**Causa:** Token con más de 24 horas
**Solución:** El usuario debe hacer login nuevamente

### Error 3: "Malformed JWT"
**Causa:** Token corrupto o incompleto
**Solución:** Verifica que envíes correctamente: `Bearer token`

### Error 4: 401 Unauthorized
**Causa:** No envías token o no es válido
**Solución:** 
```bash
curl -H "Authorization: Bearer <token>" <endpoint>
```

---

## 🔒 Seguridad en Producción

### 1. Cambiar clave secreta
```properties
jwt.secret=una-clave-muy-larga-aleatoria-y-unica-para-produccion
```

### 2. Usar variables de entorno
```properties
jwt.secret=${JWT_SECRET}
jwt.expiration=${JWT_EXPIRATION}
```

### 3. HTTPS obligatorio
- Solo en producción use HTTPS
- Los tokens deben viajar encriptados

### 4. Validar en base de datos
Actualmente solo verificamos la firma. En producción:
```java
// Verificar que el usuario existe y está activo
User user = userRepository.findByEmail(email);
if (user == null || !user.isActive()) {
  throw new UnauthorizedException();
}
```

### 5. Refresh tokens (Opcional)
Para mayor seguridad, genera tokens cortos (15 min) y refresh tokens (7 días)

---

## 🧪 Test con Insomnia/Postman

### 1. Crear request POST Login
```
URL: http://localhost:8080/api/v1/auth/login
Body (JSON):
{
  "email": "user@email.com",
  "password": "password123"
}
```

### 2. Copiar token de respuesta

### 3. Crear request GET Usuarios
```
URL: http://localhost:8080/api/v1/users/pagination?page=1&limit=10
Headers:
Authorization: Bearer <token>
```

---

## 📊 Comparativa: Antes vs Después

### ANTES (Endpoints sin protección)
```
GET /api/v1/users/pagination
→ Acceso público
→ ❌ Cualquiera puede ver usuarios
```

### DESPUÉS (Con JWT)
```
GET /api/v1/users/pagination
→ Requiere JWT en header Authorization
→ ✅ Solo usuarios autenticados acceden
```

---

## 🎓 Resumen

1. ✅ Agregaste dependencia JWT
2. ✅ Creaste JwtService para generar/validar tokens
3. ✅ Creaste JwtAuthenticationFilter para interceptar requests
4. ✅ Actualizaste SecurityConfig para usar JWT
5. ✅ Creaste endpoint /login que retorna JWT
6. ✅ Todos los endpoints /users/** requieren JWT
7. ✅ Endpoints /auth/** públicos

**Resultado:**
- Usuarios sin JWT → ❌ 401 Unauthorized
- Usuarios con JWT válido → ✅ Acceso permitido
- JWT expirado → ❌ 401 Unauthorized

---

## 📚 Próximos Pasos Opcionales

1. Agregar refresh tokens
2. Implementar logout (blacklist de tokens)
3. Agregar roles y permisos
4. Usar asymmetric keys (RS256 en lugar de HS256)
5. Agregar rate limiting en login
6. Integrar con OAuth2/OpenID Connect
