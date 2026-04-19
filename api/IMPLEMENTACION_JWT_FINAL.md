# 🎯 Implementación JWT - Resumen Final

## ✅ Lo que YA hicimos

### 1. ✅ Agregamos dependencias JWT al pom.xml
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

### 2. ✅ Creamos JwtService.java
Ubicación: `src/main/java/com/main/api/services/JwtService.java`
- Genera tokens JWT
- Valida tokens
- Extrae email del token
- Obtiene fecha de expiración

### 3. ✅ Creamos JwtAuthenticationFilter.java
Ubicación: `src/main/java/com/main/api/filters/JwtAuthenticationFilter.java`
- Intercepta todas las requests
- Extrae token del header Authorization
- Valida el token
- Crea autenticación en SecurityContext

### 4. ✅ Actualizamos SecurityConfig.java
- Agrega JwtAuthenticationFilter antes de UsernamePasswordAuthenticationFilter
- Endpoints /auth/** son públicos
- Endpoints /api/v1/users/** requieren autenticación
- Sesiones sin estado (STATELESS)

### 5. ✅ Creamos LoginResponseDTO.java
Ubicación: `src/main/java/com/main/api/modules/auth/dtos/LoginResponseDTO.java`
- Retorna token al cliente
- Incluye tipo de autenticación (Bearer)
- Incluye email del usuario

### 6. ✅ Actualizamos AuthController.java
- Inyectamos JwtService
- En método login(), generamos JWT
- Retornamos LoginResponseDTO con el token

---

## 📝 PASO 8: Agregar propiedades JWT (PENDIENTE)

Abre: `src/main/resources/application.properties`

Agrega al final:

```properties
# ===== JWT Configuration =====
jwt.secret=mi-clave-secreta-muy-larga-y-segura-para-produccion-cambiar-esto
jwt.expiration=86400000
```

**Notas:**
- `jwt.secret`: Clave para firmar tokens. Cambiar en producción
- `jwt.expiration`: Tiempo en milisegundos. 86400000 = 24 horas

---

## 🧪 PRUEBAS

### Test 1: Login sin JWT (Debe fallar)

```bash
curl -X GET "http://localhost:8080/api/v1/users/pagination?page=1&limit=10"
```

**Respuesta esperada:**
```
401 Unauthorized
```

### Test 2: Login - Obtener JWT

```bash
curl -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"user@email.com",
    "password":"password"
  }'
```

**Respuesta esperada:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSIsImlhdCI6MTcwNDExMjAwMCwiZXhwIjoxNzA0MTk4NDAwfQ.signature",
  "type": "Bearer",
  "email": "user@email.com"
}
```

**Copia el token para el siguiente test.**

### Test 3: Con JWT - Debe funcionar

```bash
curl -X GET "http://localhost:8080/api/v1/users/pagination?page=1&limit=10" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Respuesta esperada:**
```json
{
  "content": [usuarios...],
  "totalPages": 10,
  "totalElements": 100,
  ...
}
```

---

## 🎯 Checklist Final

- [ ] Agregué dependencias JWT al pom.xml
- [ ] Ejecuté `mvn clean install`
- [ ] Creé JwtService.java
- [ ] Creé JwtAuthenticationFilter.java
- [ ] Actualicé SecurityConfig.java
- [ ] Creé LoginResponseDTO.java
- [ ] Actualicé AuthController.java
- [ ] Agregué propiedades JWT a application.properties
- [ ] Probé login sin JWT → Error 401 ✅
- [ ] Probé login → Obtuve token ✅
- [ ] Probé con JWT → Funciona ✅

---

## 🚀 ¡Listo!

Tu API ahora tiene autenticación JWT:
- ✅ Usuarios sin token no pueden acceder a /users/**
- ✅ Login genera JWT válido
- ✅ Con JWT válido se accede a todos los endpoints
- ✅ Endpoints /auth/** sin protección

---

## 📱 Cómo Usar desde Frontend

### JavaScript/Fetch

```javascript
// 1. Login
const loginResponse = await fetch('http://localhost:8080/api/v1/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    email: 'user@email.com',
    password: 'password'
  })
});

const { token } = await loginResponse.json();

// 2. Guardar token
localStorage.setItem('token', token);

// 3. Usar token en requests
const usersResponse = await fetch('http://localhost:8080/api/v1/users/pagination', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

const users = await usersResponse.json();
console.log(users);
```

### Axios

```javascript
// 1. Login
const { data } = await axios.post('http://localhost:8080/api/v1/auth/login', {
  email: 'user@email.com',
  password: 'password'
});

// 2. Guardar token
const token = data.token;

// 3. Usar en requests
axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;

const users = await axios.get('http://localhost:8080/api/v1/users/pagination');
console.log(users.data);
```

---

## 🔒 Seguridad - Cosas Importantes

### EN DESARROLLO (Lo que hicimos)
- ✅ JWT firmado con HS256
- ✅ Clave secreta en application.properties
- ✅ Token expira en 24 horas

### EN PRODUCCIÓN (Implementar después)
- 🔐 Usar variables de entorno para la clave
- 🔐 HTTPS obligatorio
- 🔐 Clave secreta más larga y aleatoria
- 🔐 Token más corto (15 minutos) + refresh token
- 🔐 Verificar que el usuario existe y está activo
- 🔐 Rate limiting en endpoint /login

---

## ❓ Preguntas Frecuentes

### ¿Qué es "Bearer"?
Es un esquema de autenticación HTTP. Significa que el token se envía como:
```
Authorization: Bearer <token>
```

### ¿Puedo cambiar la duración del token?
Sí, en `application.properties`:
```properties
jwt.expiration=3600000  # 1 hora en lugar de 24
```

### ¿Qué pasa si el token expira?
El usuario recibe 401 Unauthorized y debe hacer login nuevamente.

### ¿Puedo ver el contenido del token?
Sí, en https://jwt.io/ (es Base64, no encriptado).

### ¿Es seguro Base64?
No es encriptado. Es solo codificado. La seguridad está en:
- Firma HMAC con clave secreta
- HTTPS en producción

---

## 🐛 Si algo no funciona

### Error: "No qualifying bean of type 'JwtService'"
→ Revisa que JwtService.java esté en package correcto
→ Revisa que tenga @Service

### Error: "Failed to create SecurityFilterChain"
→ Revisa que JwtAuthenticationFilter.java tenga @Component
→ Revisa que SecurityConfig.java importe correctamente

### Error: "401 Unauthorized" incluso con token
→ Revisa que el token tenga formato "Bearer token"
→ Revisa que jwt.secret sea igual en JwtService
→ Revisa que el token no esté expirado

### El token es muy largo
→ Es normal, contiene header + payload + signature en Base64

---

## 📚 Resumen del Flujo

```
1. Usuario hace POST /api/v1/auth/login
   ↓
2. AuthController recibe LoginDTO
   ↓
3. AuthService valida credenciales
   ↓
4. AuthController llama JwtService.generateToken()
   ↓
5. JwtService crea JWT firmado
   ↓
6. AuthController retorna LoginResponseDTO con token
   ↓
7. Cliente guarda token en localStorage
   ↓
8. Cliente envía GET /api/v1/users/pagination con "Authorization: Bearer token"
   ↓
9. JwtAuthenticationFilter intercepta
   ↓
10. JwtAuthenticationFilter valida token
    ↓
11. Si válido → Crea autenticación → Permite acceso
    Si no válido → No autentica → SecurityConfig rechaza (401)
    ↓
12. UserController ejecuta la lógica
    ↓
13. Retorna resultado al cliente
```

---

## ✅ Próximos Pasos (Opcional)

1. Implementar refresh tokens
2. Agregar logout (blacklist de tokens)
3. Agregar roles y permisos
4. Usar asymmetric keys (RS256)
5. Rate limiting en login
6. Two-factor authentication

---

## 🎓 Conclusión

¡JWT está implementado! Ahora:
- ✅ Login genera token
- ✅ Endpoints /users/** protegidos
- ✅ Solo usuarios autenticados acceden
- ✅ Tokens válidos por 24 horas
- ✅ Seguro y escalable

¡Tu API está lista para producción (con ajustes de seguridad)!
