# 🎯 Ejercicios Prácticos: Paginación y Filtros

## Nivel 1: Básico

### Ejercicio 1.1: Entender Page<T>
**Objetivo:** Entender qué información contiene un Page

**Tarea:**
Dada esta respuesta de la API:
```json
{
  "content": [
    {"id": 1, "name": "Juan"},
    {"id": 2, "name": "María"}
  ],
  "totalElements": 100,
  "totalPages": 10,
  "number": 0,
  "size": 10,
  "hasNext": true
}
```

**Preguntas:**
1. ¿Cuántos usuarios hay en total en la BD?
2. ¿En qué página estamos?
3. ¿Cuántos usuarios por página?
4. ¿Cuántas páginas en total?
5. ¿Hay más páginas después de esta?

**Respuestas:**
1. 100 usuarios
2. Página 1 (number: 0 = primera página en 0-based)
3. 10 usuarios por página
4. 10 páginas totales
5. Sí, hay página 2

---

### Ejercicio 1.2: Calcular OFFSET
**Objetivo:** Entender cómo se calcula el OFFSET en SQL

**Tarea:**
Calcula el OFFSET para cada solicitud:

1. `page=1&limit=10` → OFFSET = ?
2. `page=2&limit=10` → OFFSET = ?
3. `page=3&limit=10` → OFFSET = ?
4. `page=1&limit=25` → OFFSET = ?
5. `page=5&limit=20` → OFFSET = ?

**Fórmula:** `OFFSET = (page - 1) * limit`

**Respuestas:**
1. OFFSET = (1-1) * 10 = **0**
2. OFFSET = (2-1) * 10 = **10**
3. OFFSET = (3-1) * 10 = **20**
4. OFFSET = (1-1) * 25 = **0**
5. OFFSET = (5-1) * 20 = **80**

---

### Ejercicio 1.3: Conversión 1-based a 0-based
**Objetivo:** Entender por qué restamos 1

**Tarea:**
Completa la tabla:

| Usuario ve | Spring usa | Razón |
|---|---|---|
| page=1 | page=? | |
| page=2 | page=? | |
| page=5 | page=? | |
| page=10 | page=? | |

**Respuestas:**

| Usuario ve | Spring usa | Razón |
|---|---|---|
| page=1 | page=0 | Usuario empieza a contar desde 1 |
| page=2 | page=1 | Spring empieza a contar desde 0 |
| page=5 | page=4 | Por eso restamos 1 |
| page=10 | page=9 | Conversión: page - 1 |

---

## Nivel 2: Intermedio

### Ejercicio 2.1: Crear un DTO de Paginación
**Objetivo:** Practicar crear un DTO con validaciones

**Tarea:**
Crea un DTO `PaginationDTO` con:
- Campo `page` (Integer, por defecto 1, mínimo 1)
- Campo `limit` (Integer, por defecto 10, mínimo 1, máximo 100)
- Constructores (vacío y con parámetros)
- Getters y setters

**Solución:**
```java
package com.main.api.modules.users.dtos;

import jakarta.validation.constraints.*;

public class PaginationDTO {

  @NotNull(message = "La página no puede ser nula")
  @Min(value = 1, message = "La página debe ser al menos 1")
  private Integer page = 1;

  @NotNull(message = "El límite no puede ser nulo")
  @Min(value = 1, message = "El límite debe ser al menos 1")
  @Max(value = 100, message = "El límite no puede exceder 100")
  private Integer limit = 10;

  public PaginationDTO() {
    this.page = 1;
    this.limit = 10;
  }

  public PaginationDTO(Integer page, Integer limit) {
    this.page = page != null ? page : 1;
    this.limit = limit != null ? limit : 10;
  }

  public Integer getPage() {
    return page != null ? page : 1;
  }

  public void setPage(Integer page) {
    this.page = page;
  }

  public Integer getLimit() {
    return limit != null ? limit : 10;
  }

  public void setLimit(Integer limit) {
    this.limit = limit;
  }
}
```

---

### Ejercicio 2.2: Agregar método al Repository
**Objetivo:** Practicar crear métodos de búsqueda en JPA

**Tarea:**
Agrega estos métodos al `UserRepository`:
1. Búsqueda por nombre que contenga un texto (case-insensitive)
2. Búsqueda por email que contenga un texto (case-insensitive)
3. Todos deben retornar `Page<User>` con `Pageable`

**Solución:**
```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  
  // Búsqueda por nombre
  Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable);
  
  // Búsqueda por email
  Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);
}
```

---

### Ejercicio 2.3: Implementar servicio con paginación
**Objetivo:** Practicar crear servicios con paginación

**Tarea:**
Crea métodos en `UserService` para:
1. `getAllUsersPaginated(PaginationDTO dto)` - retornar Page<User>
2. `searchUsersByName(String name, PaginationDTO dto)` - retornar Page<User>
3. `searchUsersByEmail(String email, PaginationDTO dto)` - retornar Page<User>

Recuerda: convertir `page` de 1-based a 0-based

**Solución:**
```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@Service
public class UserService {
  
  private final UserRepository userRepository;
  
  // Paginación simple
  public Page<User> getAllUsersPaginated(PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("id").descending()
    );
    return userRepository.findAll(pageable);
  }
  
  // Búsqueda por nombre
  public Page<User> searchUsersByName(String name, PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("name").ascending()
    );
    return userRepository.findByNameContainingIgnoreCase(name, pageable);
  }
  
  // Búsqueda por email
  public Page<User> searchUsersByEmail(String email, PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("email").ascending()
    );
    return userRepository.findByEmailContainingIgnoreCase(email, pageable);
  }
}
```

---

### Ejercicio 2.4: Crear endpoints
**Objetivo:** Practicar crear endpoints que retornen Page

**Tarea:**
Crea 3 endpoints:
1. `GET /api/v1/users/paginated` - paginación simple
2. `GET /api/v1/users/search-by-name` - buscar por nombre
3. `GET /api/v1/users/search-by-email` - buscar por email

Todos deben aceptar `page` y `limit` como parámetros.

**Solución:**
```java
@RestController
@RequestMapping("api/v1/users")
public class UserController {
  
  private final UserService userService;
  
  @GetMapping("/paginated")
  public Page<User> getAllUsersPaginated(
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.getAllUsersPaginated(paginationDTO);
  }
  
  @GetMapping("/search-by-name")
  public Page<User> searchByName(
    @RequestParam String name,
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.searchUsersByName(name, paginationDTO);
  }
  
  @GetMapping("/search-by-email")
  public Page<User> searchByEmail(
    @RequestParam String email,
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.searchUsersByEmail(email, paginationDTO);
  }
}
```

---

## Nivel 3: Avanzado

### Ejercicio 3.1: Búsqueda con @Query
**Objetivo:** Usar queries personalizadas con búsqueda flexible

**Tarea:**
Agrega a `UserRepository` un método que busque en nombre O email:

```java
@Query("SELECT u FROM User u WHERE ...")
Page<User> searchByNameOrEmail(...);
```

**Solución:**
```java
@Query(
  "SELECT u FROM User u WHERE " +
    "LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
    "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))"
)
Page<User> searchByNameOrEmail(
  @Param("search") String search,
  Pageable pageable
);
```

---

### Ejercicio 3.2: Múltiples filtros
**Objetivo:** Implementar búsqueda con múltiples parámetros

**Tarea:**
Crea un DTO `UserSearchDTO` con campos:
- `searchTerm` (String, opcional)
- `roleId` (Long, opcional)
- `page` (Integer, default 1)
- `limit` (Integer, default 10)

Luego, implementa en Repository y Service métodos para buscar con ambos filtros.

**Solución - DTO:**
```java
public class UserSearchDTO {
  private String searchTerm;
  private Long roleId;
  
  @NotNull
  @Min(1)
  private Integer page = 1;
  
  @NotNull
  @Min(1)
  @Max(100)
  private Integer limit = 10;
  
  // Getters y setters...
}
```

**Solución - Repository:**
```java
@Query(
  "SELECT u FROM User u WHERE " +
    "(:searchTerm IS NULL OR " +
    "  LOWER(u.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
    "  LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) " +
    "AND (:roleId IS NULL OR u.role.id = :roleId)"
)
Page<User> searchUsers(
  @Param("searchTerm") String searchTerm,
  @Param("roleId") Long roleId,
  Pageable pageable
);
```

**Solución - Service:**
```java
public Page<User> searchUsers(UserSearchDTO searchDTO) {
  Pageable pageable = PageRequest.of(
    searchDTO.getPage() - 1,
    searchDTO.getLimit(),
    Sort.by("id").descending()
  );
  
  return userRepository.searchUsers(
    searchDTO.getSearchTerm(),
    searchDTO.getRoleId(),
    pageable
  );
}
```

---

### Ejercicio 3.3: Specification para filtros dinámicos
**Objetivo:** Usar Specifications para máxima flexibilidad

**Tarea:**
Crea un método que use Specification para filtrar por:
- Nombre (opcional)
- Rol (opcional)
- Rango de IDs (opcional)

**Solución - Actualizar Repository:**
```java
import org.springframework.data.jpa.domain.Specification;

public interface UserRepository 
  extends JpaRepository<User, Long>, 
          JpaSpecificationExecutor<User> {
}
```

**Solución - Crear Specification:**
```java
public class UserSpecifications {
  
  public static Specification<User> byName(String name) {
    return (root, query, cb) -> {
      if (name == null || name.isEmpty()) {
        return cb.conjunction();
      }
      return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    };
  }
  
  public static Specification<User> byRoleId(Long roleId) {
    return (root, query, cb) -> {
      if (roleId == null) {
        return cb.conjunction();
      }
      return cb.equal(root.get("role").get("id"), roleId);
    };
  }
  
  public static Specification<User> byIdRange(Long minId, Long maxId) {
    return (root, query, cb) -> {
      if (minId == null || maxId == null) {
        return cb.conjunction();
      }
      return cb.between(root.get("id"), minId, maxId);
    };
  }
}
```

**Solución - Service:**
```java
public Page<User> searchDynamic(String name, Long roleId, 
    Long minId, Long maxId, PaginationDTO dto) {
  
  Specification<User> spec = Specification
    .where(UserSpecifications.byName(name))
    .and(UserSpecifications.byRoleId(roleId))
    .and(UserSpecifications.byIdRange(minId, maxId));
  
  Pageable pageable = PageRequest.of(
    dto.getPage() - 1,
    dto.getLimit(),
    Sort.by("id").descending()
  );
  
  return userRepository.findAll(spec, pageable);
}
```

---

## Nivel 4: Desafío Final

### Ejercicio 4.1: API Completa con Paginación Avanzada
**Objetivo:** Implementar una API completa con filtros avanzados

**Tarea:**
Implementa un endpoint que acepte:
- `search` - busca en nombre y email
- `roleId` - filtra por rol
- `sortBy` - campo por el que ordenar (name, email, id)
- `sortDirection` - ASC o DESC
- `page` - número de página
- `limit` - elementos por página

**Solución - DTO:**
```java
public class AdvancedUserFilterDTO {
  
  private String search;
  private Long roleId;
  
  @Pattern(regexp = "^(name|email|id)$")
  private String sortBy = "id";
  
  @Pattern(regexp = "^(ASC|DESC)$")
  private String sortDirection = "DESC";
  
  @NotNull
  @Min(1)
  private Integer page = 1;
  
  @NotNull
  @Min(1)
  @Max(100)
  private Integer limit = 10;
  
  // Getters...
}
```

**Solución - Service:**
```java
public Page<User> advancedSearch(AdvancedUserFilterDTO filter) {
  // Construir Sort dinámicamente
  Sort.Direction direction = Sort.Direction.fromString(filter.getSortDirection());
  Sort sort = Sort.by(direction, filter.getSortBy());
  
  // Construir Specification
  Specification<User> spec = Specification
    .where(UserSpecifications.byName(filter.getSearch()))
    .and(UserSpecifications.byRoleId(filter.getRoleId()));
  
  // Construir Pageable
  Pageable pageable = PageRequest.of(
    filter.getPage() - 1,
    filter.getLimit(),
    sort
  );
  
  return userRepository.findAll(spec, pageable);
}
```

**Solución - Controller:**
```java
@GetMapping("/advanced-search")
public Page<User> advancedSearch(
  @Valid @ModelAttribute AdvancedUserFilterDTO filterDTO
) {
  return userService.advancedSearch(filterDTO);
}
```

---

## 🧪 Casos de Prueba (cURL)

```bash
# Ejercicio 2.1: Paginación simple
curl "http://localhost:8080/api/v1/users/paginated?page=1&limit=10"

# Ejercicio 2.2: Búsqueda por nombre
curl "http://localhost:8080/api/v1/users/search-by-name?name=juan&page=1&limit=10"

# Ejercicio 2.3: Búsqueda por email
curl "http://localhost:8080/api/v1/users/search-by-email?email=@gmail&page=1&limit=10"

# Ejercicio 3.2: Con múltiples filtros
curl "http://localhost:8080/api/v1/users/search?searchTerm=juan&roleId=1&page=1&limit=10"

# Ejercicio 4.1: Búsqueda avanzada
curl "http://localhost:8080/api/v1/users/advanced-search?search=juan&roleId=1&sortBy=name&sortDirection=ASC&page=1&limit=10"
```

---

## ✅ Checklist de Aprendizaje

- [ ] Entiendo qué es Page<T> y sus propiedades
- [ ] Puedo calcular OFFSET mentalmente
- [ ] Sé convertir page de 1-based a 0-based
- [ ] Puedo crear un DTO de paginación
- [ ] Puedo escribir métodos en Repository con Pageable
- [ ] Puedo implementar servicios con paginación
- [ ] Puedo crear endpoints que retornen Page
- [ ] Entiendo @Query y búsquedas personalizadas
- [ ] Puedo filtrar con múltiples parámetros
- [ ] Entiendo Specifications
- [ ] Puedo hacer sort dinámico
- [ ] Puedo debuggear queries SQL

---

## 📚 Referencias Útiles

- `PageRequest.of(page, size, sort)`
- `Page<T>.getContent()`
- `Page<T>.getTotalPages()`
- `Page<T>.getTotalElements()`
- `Sort.by("field").ascending()`
- `Specification<T>`
- `@Query` con `@Param`
