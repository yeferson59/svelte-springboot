# 🔐 JWT Implementation - Diagrama Visual

## 🎯 ¿Qué hicimos?

Implementamos autenticación JWT en tu API para proteger los endpoints de `/users/**`.

---

## 📊 Flujo Completo (Step by Step)

```
┌─────────────────────────────────────────────────────────────────────┐
│                                                                     │
│                    ANTES: Sin Autenticación                        │
│                                                                     │
│  GET /api/v1/users/pagination                                      │
│  → ✅ Acceso público                                               │
│  → ❌ PROBLEMA: Cualquiera puede acceder                           │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘

                              ⬇️  JWT  ⬇️

┌─────────────────────────────────────────────────────────────────────┐
│                                                                     │
│                    DESPUÉS: Con JWT                                │
│                                                                     │
│  GET /api/v1/users/pagination                                      │
│  Authorization: Bearer token                                       │
│  → ✅ Protegido                                                    │
│  → ✅ Solo usuarios autenticados acceden                           │
│                                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🔑 Login - Obtener Token JWT

```
┌──────────────────────────────────────────────────────────────┐
│ CLIENTE                                                      │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  POST /api/v1/auth/login                                     │
│  {                                                           │
│    "email": "user@email.com",                               │
│    "password": "password123"                                │
│  }                                                           │
│                                                              │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ SERVIDOR - AuthController                                  │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 1️⃣  Recibe LoginDTO (email + password)                     │
│ 2️⃣  AuthService valida credenciales                        │
│ 3️⃣  ¿Existen en BD? ✅ Sí                                   │
│ 4️⃣  ¿Contraseña correcta? ✅ Sí                             │
│ 5️⃣  Llama: jwtService.generateToken(email)                 │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ JwtService.generateToken(email)                            │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Crea JWT con:                                              │
│ • Subject: user@email.com                                  │
│ • IssuedAt: 2024-01-01 10:00:00                           │
│ • Expiration: 2024-01-02 10:00:00 (+24h)                  │
│ • Algorithm: HS256 (HMAC SHA-256)                         │
│ • Signature: Firmado con jwt.secret                        │
│                                                             │
│ JWT Generado:                                              │
│ eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.                    │
│ eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSIsImlhdCI6MTcwNDExMjAwMDB9 │
│ .Qvr-signature...                                         │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ AuthController - Retorna respuesta                         │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ LoginResponseDTO {                                          │
│   "token": "eyJhbGc...",                                   │
│   "type": "Bearer",                                        │
│   "email": "user@email.com"                                │
│ }                                                           │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌──────────────────────────────────────────────────────────────┐
│ CLIENTE                                                      │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│ Recibe token:                                               │
│ ✅ "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."              │
│                                                              │
│ Guarda en localStorage:                                      │
│ localStorage.setItem('token', token)                        │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## 🔐 Usar Token - Acceder a Endpoints Protegidos

```
┌──────────────────────────────────────────────────────────────┐
│ CLIENTE                                                      │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  GET /api/v1/users/pagination?page=1&limit=10              │
│  Headers: {                                                 │
│    "Authorization": "Bearer eyJhbGc..."                     │
│  }                                                           │
│                                                              │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ JwtAuthenticationFilter                                     │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 1️⃣  Intercepta request                                      │
│ 2️⃣  Extrae header: "Authorization: Bearer ..."             │
│ 3️⃣  Extrae token (quita "Bearer ")                         │
│ 4️⃣  Valida token: jwtService.isTokenValid(token)           │
│                                                             │
│ ¿Token válido?                                              │
│  ✅ SÍ → Continúa                                           │
│  ❌ NO → Skip (sin autenticación)                           │
│                                                             │
│ 5️⃣  Extrae email: jwtService.extractEmail(token)           │
│ 6️⃣  Crea autenticación:                                     │
│     UsernamePasswordAuthenticationToken(email, null, null)  │
│ 7️⃣  Guarda en SecurityContext                              │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ SecurityConfig                                              │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Revisa: ¿Hay autenticación?                                │
│  ✅ SÍ → ¿Es endpoint /users/**? SÍ → PERMITIDO             │
│  ❌ NO → RECHAZADO (401 Unauthorized)                       │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ UserController.getUsersWithPagination()                     │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Ejecuta lógica:                                             │
│ • Crea Pageable                                             │
│ • Llama UserService                                         │
│ • Retorna Page<User>                                        │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌──────────────────────────────────────────────────────────────┐
│ CLIENTE                                                      │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│ ✅ 200 OK                                                   │
│                                                              │
│ {                                                            │
│   "content": [usuarios...],                                 │
│   "totalPages": 10,                                         │
│   "totalElements": 100,                                     │
│   ...                                                        │
│ }                                                            │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## ⚠️ Sin Token - Error 401

```
┌──────────────────────────────────────────────────────────────┐
│ CLIENTE (sin token)                                          │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│  GET /api/v1/users/pagination?page=1&limit=10              │
│  (sin header Authorization)                                 │
│                                                              │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ JwtAuthenticationFilter                                     │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ 1️⃣  Busca header Authorization → ❌ NO EXISTE              │
│ 2️⃣  token = null                                           │
│ 3️⃣  No crea autenticación                                   │
│ 4️⃣  SecurityContext sin autenticación                      │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌─────────────────────────────────────────────────────────────┐
│ SecurityConfig                                              │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│ Revisa: ¿Hay autenticación?                                │
│  ❌ NO → ¿Es endpoint /users/**? SÍ                         │
│       → ¿Requiere autenticación? SÍ                         │
│       → RECHAZADO                                            │
│                                                             │
└─────────────────────┬──────────────────────────────────────┘
                      │
                      ⬇️
┌──────────────────────────────────────────────────────────────┐
│ CLIENTE                                                      │
├──────────────────────────────────────────────────────────────┤
│                                                              │
│ ❌ 401 Unauthorized                                         │
│                                                              │
│ (Error: Usuario no autenticado)                             │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

---

## 🏗️ Estructura de JWT

```
JWT = Header.Payload.Signature

┌─────────────────────────────────────────────────────────────┐
│ HEADER                                                      │
├─────────────────────────────────────────────────────────────┤
│ {                                                           │
│   "alg": "HS256",     ← Algoritmo (HMAC SHA-256)           │
│   "typ": "JWT"        ← Tipo                               │
│ }                                                           │
│                                                             │
│ Base64: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9             │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ PAYLOAD                                                     │
├─────────────────────────────────────────────────────────────┤
│ {                                                           │
│   "sub": "user@email.com",      ← Subject (email)         │
│   "iat": 1704112000,             ← Issued At (fecha)      │
│   "exp": 1704198400              ← Expiration (24h)       │
│ }                                                           │
│                                                             │
│ Base64: eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSIsImlhdCI6...    │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│ SIGNATURE                                                   │
├─────────────────────────────────────────────────────────────┤
│ HMACSHA256(                                                 │
│   base64UrlEncode(header) + "." +                          │
│   base64UrlEncode(payload),                                │
│   jwt.secret  ← Clave secreta                              │
│ )                                                           │
│                                                             │
│ Hex: Qvr-signature-hash...                                │
└─────────────────────────────────────────────────────────────┘

TOKEN COMPLETO:
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyQGVtYWlsLmNvbSI...Qvr-sig...
```

---

## 📂 Archivos Creados/Modificados

```
✅ CREADOS:
  • src/main/java/com/main/api/services/JwtService.java
  • src/main/java/com/main/api/filters/JwtAuthenticationFilter.java
  • src/main/java/com/main/api/modules/auth/dtos/LoginResponseDTO.java

✏️  MODIFICADOS:
  • pom.xml (agregar dependencias JWT)
  • src/main/java/com/main/api/config/SecurityConfig.java
  • src/main/java/com/main/api/modules/auth/AuthController.java
  • src/main/resources/application.properties (agregar jwt.secret y jwt.expiration)
```

---

## 🚀 Estado de Endpoints

```
PÚBLICOS (sin autenticación):
  ✅ POST   /api/v1/auth/login           → Obtener JWT
  ✅ POST   /api/v1/auth/register        → Registrar usuario
  ✅ GET    /api/v1/auth/**              → Cualquier endpoint auth

PROTEGIDOS (requieren JWT):
  🔐 GET    /api/v1/users                → Sin JWT = 401
  🔐 GET    /api/v1/users/pagination     → Sin JWT = 401
  🔐 GET    /api/v1/users/search         → Sin JWT = 401
  🔐 GET    /api/v1/users/{id}           → Sin JWT = 401
  🔐 POST   /api/v1/users                → Sin JWT = 401
  🔐 PATCH  /api/v1/users/{id}           → Sin JWT = 401
  🔐 DELETE /api/v1/users/{id}           → Sin JWT = 401
```

---

## 🧪 Ejemplos cURL

### Login
```bash
curl -X POST "http://localhost:8080/api/v1/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email":"user@email.com",
    "password":"password"
  }'
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "email": "user@email.com"
}
```

### Usar Token
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

curl -X GET "http://localhost:8080/api/v1/users/pagination?page=1&limit=10" \
  -H "Authorization: Bearer $TOKEN"
```

### Sin Token (Error)
```bash
curl -X GET "http://localhost:8080/api/v1/users/pagination?page=1&limit=10"
```

**Respuesta:**
```
401 Unauthorized
```

---

## 🔄 Ciclo de Vida del Token

```
┌─────────────────────────────────────┐
│ T=0: Token Generado                 │
│ Estado: ✅ VÁLIDO                    │
│ Expira en: 24 horas                 │
└─────────────────────┬───────────────┘
                      │
          ⏰ Tiempo pasa...
                      │
         ⬇️ (23 horas después)
                      │
┌─────────────────────────────────────┐
│ T=23h: Token Válido pero Viejo      │
│ Estado: ✅ VÁLIDO                    │
│ Expira en: 1 hora                   │
└─────────────────────┬───────────────┘
                      │
          ⏰ Tiempo pasa...
                      │
         ⬇️ (24 horas después)
                      │
┌─────────────────────────────────────┐
│ T=24h: Token Expirado               │
│ Estado: ❌ INVÁLIDO                  │
│ Acción: Usuario debe hacer login    │
│         para obtener nuevo token    │
└─────────────────────────────────────┘
```

---

## 🔒 Seguridad - Checklist

```
✅ Implementado:
  • JWT firmado con HS256
  • Token con expiración (24h)
  • Filtro que valida en cada request
  • Endpoints /users/** protegidos
  • Endpoints /auth/** públicos

⚠️  Para Producción:
  • [ ] HTTPS obligatorio (no HTTP)
  • [ ] jwt.secret en variable de entorno (no en código)
  • [ ] jwt.secret más largo y aleatorio
  • [ ] Token más corto (15 min) + refresh token
  • [ ] Verificar que usuario existe y está activo
  • [ ] Rate limiting en /login
  • [ ] CORS configurado correctamente
  • [ ] Token en httpOnly cookie (no localStorage)
```

---

## 📊 Comparativa

```
SIN JWT:
┌─────────────────────────────────────┐
│ GET /users/pagination               │
│ → ✅ 200 OK (cualquiera)            │
│ → ❌ INSEGURO                       │
└─────────────────────────────────────┘

CON JWT:
┌─────────────────────────────────────┐
│ GET /users/pagination (sin token)   │
│ → ❌ 401 Unauthorized               │
│                                     │
│ GET /users/pagination (con token)   │
│ → ✅ 200 OK (solo autenticado)     │
│ → ✅ SEGURO                         │
└─────────────────────────────────────┘
```

---

## ✅ Resumen

```
🎯 OBJETIVO: Proteger endpoints de /users/** con autenticación JWT

📋 PASOS COMPLETADOS:
  1. ✅ Agregadas dependencias JWT
  2. ✅ Creado JwtService (generar/validar tokens)
  3. ✅ Creado JwtAuthenticationFilter (interceptar requests)
  4. ✅ Actualizado SecurityConfig (registrar filtro)
  5. ✅ Actualizado AuthController (generar JWT en login)
  6. ✅ Creado LoginResponseDTO (retornar token)
  7. ✅ Agregadas propiedades JWT

🚀 RESULTADO:
  • Login genera JWT válido
  • Sin token → 401 Unauthorized
  • Con token → Acceso permitido
  • Endpoints protegidos correctamente

🔐 API LISTA PARA USAR CON JWT
```

---

## 🎓 Próximos Pasos (Opcional)

```
1. Refresh Tokens
   → Token corto (15 min) + refresh token (7 días)
   → POST /api/v1/auth/refresh → Nuevo token

2. Logout
   → Blacklist de tokens
   → POST /api/v1/auth/logout

3. Roles y Permisos
   → @PreAuthorize("hasRole('ADMIN')")
   → Controlar qué pueden hacer

4. Refresh Token en Cookie
   → httpOnly cookie (más seguro)
   → En lugar de localStorage

5. Rate Limiting
   → Limitar intentos de login
   → Evitar ataques de fuerza bruta
```

---

¡Implementación JWT Completada! 🎉
