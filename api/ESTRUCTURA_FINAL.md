# 📁 Estructura Final del Proyecto - Paginación y Filtros

## 🎯 Resumen de Cambios

Implementamos un sistema completo de **paginación y filtros** en la API REST con Spring Boot. Los cambios incluyen actualización del DTO, repositorio, servicio, controlador y documentación de aprendizaje.

---

## 📂 Estructura de Archivos

```
api/
├── src/main/java/com/main/api/
│   └── modules/
│       └── users/
│           ├── UserController.java (✏️ MODIFICADO)
│           ├── UserService.java (✏️ MODIFICADO)
│           ├── UserRepository.java (✏️ MODIFICADO)
│           ├── dtos/
│           │   └── FilterPaginationDTO.java (✏️ MODIFICADO)
│           ├── entities/
│           │   └── User.java (sin cambios)
│           └── RoleRepository.java
│       └── auth/
│   └── config/
│       ├── SecurityConfig.java
│       └── GlobalExceptionHandler.java (✨ NUEVO)
├── GUIA_PAGINATION_FILTERS.md (✨ NUEVO - Documentación)
├── EJEMPLO_VISUAL_PAGINACION.md (✨ NUEVO - Ejemplos visuales)
├── EJERCICIOS_PRACTICOS.md (✨ NUEVO - Ejercicios)
├── ESTRUCTURA_FINAL.md (✨ NUEVO - Este archivo)
├── pom.xml
└── application.properties
```

---

## 🔄 Flujo de Datos - Paginación

```
Cliente (Frontend)
    ↓
GET /api/v1/users/pagination?page=2&limit=10
    ↓
┌─────────────────────────────────────────┐
│ UserController                          │
│ recibe: page=2, limit=10                │
│ crea: FilterPaginationDTO               │
│ valida: @Valid                          │
└──────────────┬──────────────────────────┘
               ↓
┌─────────────────────────────────────────┐
│ UserService                             │
│ convierte: page 2 → index 1             │
│ crea: PageRequest.of(1, 10, Sort)       │
│ llama: userRepository.findAll(pageable) │
└──────────────┬──────────────────────────┘
               ↓
┌─────────────────────────────────────────┐
│ UserRepository                          │
│ ejecuta: SELECT * FROM users            │
│          LIMIT 10 OFFSET 10             │
└──────────────┬──────────────────────────┘
               ↓
┌─────────────────────────────────────────┐
│ Base de Datos                           │
│ retorna: 10 usuarios (índices 11-20)    │
└──────────────┬──────────────────────────┘
               ↓
┌─────────────────────────────────────────┐
│ Spring                                  │
│ envuelve en: Page<User>                 │
│ agrega metadatos:                       │
│ - totalElements: 100                    │
│ - totalPages: 10                        │
│ - hasNext: true                         │
└──────────────┬──────────────────────────┘
               ↓
┌─────────────────────────────────────────┐
│ Jackson (JSON serializer)               │
│ convierte: Page<User> → JSON            │
└──────────────┬──────────────────────────┘
               ↓
Cliente recibe JSON con datos + metadatos
```

---

## 📋 Archivos Modificados

### 1. FilterPaginationDTO.java
**Cambios:**
- ✅ `int` → `Integer` (permite valores nulos)
- ✅ Validaciones mejoradas con `@NotNull` y mensajes en español
- ✅ Getters retornan valores por defecto si son nulos
- ✅ Constructores actualizados para manejar nulos

**Por qué:**
- `int` primitivo falla con valores vacíos
- `Integer` wrapper permite `null` y mejor manejo de errores

---

### 2. UserRepository.java
**Cambios Agregados:**
- ✅ `Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable)`
- ✅ `Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable)`
- ✅ `@Query Page<User> searchUsers(String search, Pageable pageable)` - búsqueda en nombre O email

**Métodos JPA vs @Query:**

| Método | Tipo | Generado por |
|--------|------|-------------|
| `findByNameContainingIgnoreCase` | Query Method | Spring automático |
| `searchUsers` | Custom @Query | Nosotros escribimos SQL |

---

### 3. UserService.java
**Cambios Agregados:**

1. `getUsersFiltersPagination(FilterPaginationDTO)` → `Page<User>`
2. `searchUsersByName(String, FilterPaginationDTO)` → `Page<User>`
3. `searchUsersByEmail(String, FilterPaginationDTO)` → `Page<User>`
4. `searchUsers(String, FilterPaginationDTO)` → `Page<User>`

**Lógica común en todos:**
```java
Pageable pageable = PageRequest.of(
  filterPagination.getPage() - 1,  // Convertir a 0-based
  filterPagination.getLimit(),
  Sort.by("id").descending()       // Ordenar
);
return userRepository.method(pageable);
```

---

### 4. UserController.java
**Cambios:**
- ✅ Importaciones: `Page`, `@RequestParam`
- ✅ Método actualizado: retorna `Page<User>` en lugar de `List<User>`
- ✅ Agregar `@Valid` al `@ModelAttribute`
- ✅ 4 nuevos endpoints:
  - `/pagination` - solo paginación
  - `/search` - búsqueda avanzada (nombre o email)
  - `/search-by-name` - solo por nombre
  - `/search-by-email` - solo por email

---

### 5. GlobalExceptionHandler.java (NUEVO)
**Propósito:** Manejar excepciones globalmente
**Beneficios:**
- ✅ Respuestas de error consistentes en JSON
- ✅ Mensajes de validación claros en español
- ✅ Evita stacktraces expuestos al cliente

**Ejemplo de respuesta:**
```json
{
  "status": 400,
  "message": "Error de validación",
  "errors": {
    "page": "La página debe ser mayor o igual a 1"
  }
}
```

---

## 🔌 Endpoints Disponibles

### Paginación Simple
```
GET /api/v1/users/pagination?page=1&limit=10
```

### Búsqueda Avanzada (nombre O email)
```
GET /api/v1/users/search?search=juan&page=1&limit=10
```

### Búsqueda por Nombre
```
GET /api/v1/users/search-by-name?name=juan&page=1&limit=10
```

### Búsqueda por Email
```
GET /api/v1/users/search-by-email?email=@gmail&page=1&limit=10
```

---

## 📊 Parámetros de Query

| Parámetro | Tipo | Por Defecto | Mínimo | Máximo | Ejemplo |
|-----------|------|-------------|--------|--------|---------|
| `page` | Integer | 1 | 1 | - | `?page=2` |
| `limit` | Integer | 10 | 1 | 100 | `?limit=25` |
| `search` | String | - | - | - | `?search=juan` |
| `name` | String | - | - | - | `?name=juan` |
| `email` | String | - | - | - | `?email=@gmail` |

---

## 💾 Respuesta JSON

### Estructura de Page<User>

```json
{
  "content": [
    {
      "id": 11,
      "name": "Héctor",
      "email": "hector@email.com",
      "role": {
        "id": 1,
        "name": "USER"
      }
    }
  ],
  "pageable": {
    "pageNumber": 1,
    "pageSize": 10,
    "sort": {
      "sorted": true,
      "empty": false
    },
    "offset": 10,
    "paged": true
  },
  "totalPages": 10,
  "totalElements": 100,
  "last": false,
  "size": 10,
  "number": 1,
  "sort": {
    "sorted": true,
    "empty": false
  },
  "numberOfElements": 10,
  "first": false,
  "empty": false
}
```

### Campos principales:
- **content** - Los datos de esta página
- **totalElements** - Total de registros en BD
- **totalPages** - Número de páginas
- **number** - Página actual (0-based)
- **size** - Elementos por página
- **hasNext** - ¿Hay próxima página?
- **hasPrevious** - ¿Hay página anterior?

---

## 🧪 Ejemplos con cURL

```bash
# Página 1 con 10 usuarios
curl "http://localhost:8080/api/v1/users/pagination?page=1&limit=10"

# Página 2 con 20 usuarios
curl "http://localhost:8080/api/v1/users/pagination?page=2&limit=20"

# Buscar "juan" en página 1
curl "http://localhost:8080/api/v1/users/search?search=juan&page=1&limit=10"

# Buscar por nombre específico
curl "http://localhost:8080/api/v1/users/search-by-name?name=juan&page=1&limit=10"

# Buscar por email
curl "http://localhost:8080/api/v1/users/search-by-email?email=@gmail.com&page=1&limit=10"
```

---

## 📚 Documentación Incluida

### 1. GUIA_PAGINATION_FILTERS.md
**Contenido:**
- Explicación de qué es paginación y filtros
- Componentes clave (Page, Pageable, Sort)
- Implementación paso a paso
- Casos de uso avanzados
- Tips de optimización

### 2. EJEMPLO_VISUAL_PAGINACION.md
**Contenido:**
- Escenario real con 100 usuarios
- Flujo completo de una solicitud
- Visualización de datos por página
- SQL generado
- JSON de respuesta
- Timeline completo

### 3. EJERCICIOS_PRACTICOS.md
**Contenido:**
- Nivel 1 (Básico): Entender conceptos
- Nivel 2 (Intermedio): Crear DTOs y servicios
- Nivel 3 (Avanzado): @Query y Specifications
- Nivel 4 (Desafío): API completa
- Casos de prueba
- Checklist de aprendizaje

---

## 🔑 Conceptos Clave

### 1-based vs 0-based
```
Usuario ve:    página=1  página=2  página=3
Spring usa:    page=0    page=1    page=2
Fórmula:       page - 1
```

### OFFSET en SQL
```
OFFSET = (page - 1) * limit

Ejemplo: página=2, limit=10
OFFSET = (2-1) * 10 = 10
Saltea 10 registros y devuelve los siguientes 10
```

### Sort
```java
Sort.by("id").descending()      // Mayor a menor
Sort.by("name").ascending()     // A-Z
Sort.by("name").and(Sort.by("email").descending())  // Multiple
```

---

## ✅ Validaciones Implementadas

```java
@NotNull(message = "La página no puede ser nula")
@Min(value = 1, message = "La página debe ser mayor o igual a 1")
private Integer page = 1;

@NotNull(message = "El límite no puede ser nulo")
@Positive(message = "El límite debe ser un número positivo")
@Min(value = 1, message = "El límite debe ser mayor o igual a 1")
@Max(value = 100, message = "El límite no puede ser mayor a 100")
private Integer limit = 10;
```

**Proteges contra:**
- ✅ Valores nulos
- ✅ Números negativos
- ✅ Página 0
- ✅ Límites muy grandes (>100)

---

## 🚀 Próximos Pasos (Opcional)

### 1. Mejorar Búsquedas
- Agregar búsqueda full-text
- Implementar búsqueda por rangos de fechas
- Búsqueda por rol

### 2. Performance
- Agregar índices en BD para campos searchables
- Implementar caching con Redis
- Usar proyecciones en lugar de entidades completas

### 3. API Gateway
- Agregar rate limiting
- Autenticación/autorización
- Documentación Swagger/OpenAPI

### 4. Testing
- Tests unitarios para servicios
- Tests de integración para endpoints
- Tests de paginación con diferentes límites

---

## 📖 Cómo Estudiar

### Orden recomendado:
1. **Lee:** GUIA_PAGINATION_FILTERS.md (conceptos teóricos)
2. **Visualiza:** EJEMPLO_VISUAL_PAGINACION.md (flujo completo)
3. **Practica:** EJERCICIOS_PRACTICOS.md (código)
4. **Revisa:** Código fuente (aplicar lo aprendido)

### Tips:
- Corre la aplicación y prueba endpoints con cURL
- Activa `spring.jpa.show-sql=true` para ver queries SQL
- Debugging: agrega System.out.println() en servicio
- Experimenta: cambia los parámetros y observa resultados

---

## 🎓 Checklist Final

- [ ] Entiendo qué es Page<T> y sus propiedades
- [ ] Puedo calcular OFFSET mentalmente
- [ ] Sé convertir page de 1-based a 0-based
- [ ] He probado todos los endpoints
- [ ] He leído la documentación completa
- [ ] He completado los ejercicios básicos (Nivel 1-2)
- [ ] Puedo explicar el flujo completo sin ver código
- [ ] Estoy listo para implementar filtros avanzados

---

## 📞 Resumen de Cambios Importantes

| Aspecto | Antes | Después | Por qué |
|--------|-------|---------|---------|
| **Tipo de página** | `int` | `Integer` | Manejo de nulos |
| **Return type** | `List<User>` | `Page<User>` | Metadatos de paginación |
| **Métodos repo** | Solo findAll | findAll + search methods | Búsquedas específicas |
| **Validaciones** | Básicas | Completas con mensajes | UX mejorada |
| **Manejo errores** | Defecto Spring | GlobalExceptionHandler | Respuestas consistentes |

---

Este documento sirve como **referencia rápida** de la arquitectura final.
Para profundizar, consulta los otros documentos de aprendizaje.
