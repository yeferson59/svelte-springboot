# 🔖 Cheat Sheet: Paginación y Filtros

## Copia y Pega - Snippets Listos

---

## 1️⃣ DTO Básico de Paginación

```java
package com.main.api.shared.dtos;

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

## 2️⃣ Repository con Búsquedas

```java
package com.main.api.modules.users;

import com.main.api.modules.users.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  // Búsquedas simples
  Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable);
  Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

  // Búsqueda avanzada (nombre O email)
  @Query(
    "SELECT u FROM User u WHERE " +
      "LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
      "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))"
  )
  Page<User> searchByNameOrEmail(@Param("search") String search, Pageable pageable);

  // Búsqueda con filtro adicional
  @Query(
    "SELECT u FROM User u WHERE " +
      "(:search IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
      "(:roleId IS NULL OR u.role.id = :roleId)"
  )
  Page<User> searchWithFilter(
    @Param("search") String search,
    @Param("roleId") Long roleId,
    Pageable pageable
  );
}
```

---

## 3️⃣ Service - Métodos Comunes

```java
package com.main.api.modules.users;

import com.main.api.shared.dtos.PaginationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  // 1. Paginación simple
  public Page<User> getAllPaginated(PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("id").descending()
    );
    return userRepository.findAll(pageable);
  }

  // 2. Búsqueda por nombre
  public Page<User> searchByName(String name, PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("name").ascending()
    );
    return userRepository.findByNameContainingIgnoreCase(name, pageable);
  }

  // 3. Búsqueda por email
  public Page<User> searchByEmail(String email, PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("email").ascending()
    );
    return userRepository.findByEmailContainingIgnoreCase(email, pageable);
  }

  // 4. Búsqueda avanzada (nombre O email)
  public Page<User> search(String search, PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("id").descending()
    );
    return userRepository.searchByNameOrEmail(search, pageable);
  }

  // 5. Búsqueda con filtros múltiples
  public Page<User> searchWithFilters(String search, Long roleId, PaginationDTO dto) {
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by("id").descending()
    );
    return userRepository.searchWithFilter(search, roleId, pageable);
  }

  // Helper: Crear Pageable con ordenamiento personalizado
  private Pageable createPageable(PaginationDTO dto, String sortField, String sortDirection) {
    Sort.Direction direction = "DESC".equalsIgnoreCase(sortDirection) 
      ? Sort.Direction.DESC 
      : Sort.Direction.ASC;
    Pageable pageable = PageRequest.of(
      dto.getPage() - 1,
      dto.getLimit(),
      Sort.by(direction, sortField)
    );
    return pageable;
  }
}
```

---

## 4️⃣ Controller - Endpoints

```java
package com.main.api.modules.users;

import com.main.api.shared.dtos.PaginationDTO;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/users")
public class UserController {

  private final UserService userService;

  public UserController(UserService userService) {
    this.userService = userService;
  }

  // 1. Paginación simple
  @GetMapping("/paginated")
  public Page<User> getAllPaginated(
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.getAllPaginated(paginationDTO);
  }

  // 2. Búsqueda por nombre
  @GetMapping("/search-by-name")
  public Page<User> searchByName(
    @RequestParam String name,
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.searchByName(name, paginationDTO);
  }

  // 3. Búsqueda por email
  @GetMapping("/search-by-email")
  public Page<User> searchByEmail(
    @RequestParam String email,
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.searchByEmail(email, paginationDTO);
  }

  // 4. Búsqueda avanzada
  @GetMapping("/search")
  public Page<User> search(
    @RequestParam String search,
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.search(search, paginationDTO);
  }

  // 5. Búsqueda con filtros
  @GetMapping("/search-advanced")
  public Page<User> searchAdvanced(
    @RequestParam(required = false) String search,
    @RequestParam(required = false) Long roleId,
    @Valid @ModelAttribute PaginationDTO paginationDTO
  ) {
    return userService.searchWithFilters(search, roleId, paginationDTO);
  }
}
```

---

## 5️⃣ Sort Dinámico

```java
// En Service
public Page<User> searchWithSort(
  String search,
  String sortBy,
  String sortDirection,
  PaginationDTO dto
) {
  Sort.Direction direction = "DESC".equalsIgnoreCase(sortDirection)
    ? Sort.Direction.DESC
    : Sort.Direction.ASC;

  Pageable pageable = PageRequest.of(
    dto.getPage() - 1,
    dto.getLimit(),
    Sort.by(direction, sortBy)
  );

  return userRepository.searchByNameOrEmail(search, pageable);
}

// En Controller
@GetMapping("/search-with-sort")
public Page<User> searchWithSort(
  @RequestParam String search,
  @RequestParam(defaultValue = "id") String sortBy,
  @RequestParam(defaultValue = "DESC") String sortDirection,
  @Valid @ModelAttribute PaginationDTO paginationDTO
) {
  return userService.searchWithSort(search, sortBy, sortDirection, paginationDTO);
}
```

---

## 6️⃣ Specification para Filtros Dinámicos

```java
// 1. Crear clase Specifications
package com.main.api.modules.users;

import com.main.api.modules.users.entities.User;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecifications {

  public static Specification<User> byName(String name) {
    return (root, query, cb) -> {
      if (name == null || name.isEmpty()) {
        return cb.conjunction();
      }
      return cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    };
  }

  public static Specification<User> byEmail(String email) {
    return (root, query, cb) -> {
      if (email == null || email.isEmpty()) {
        return cb.conjunction();
      }
      return cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%");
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

  public static Specification<User> byIdBetween(Long minId, Long maxId) {
    return (root, query, cb) -> {
      if (minId == null || maxId == null) {
        return cb.conjunction();
      }
      return cb.between(root.get("id"), minId, maxId);
    };
  }
}

// 2. Actualizar Repository
public interface UserRepository extends JpaRepository<User, Long>,
    JpaSpecificationExecutor<User> {
}

// 3. En Service
public Page<User> searchDynamic(
  String name,
  String email,
  Long roleId,
  PaginationDTO dto
) {
  Specification<User> spec = Specification
    .where(UserSpecifications.byName(name))
    .and(UserSpecifications.byEmail(email))
    .and(UserSpecifications.byRoleId(roleId));

  Pageable pageable = PageRequest.of(
    dto.getPage() - 1,
    dto.getLimit(),
    Sort.by("id").descending()
  );

  return userRepository.findAll(spec, pageable);
}

// 4. En Controller
@GetMapping("/search-dynamic")
public Page<User> searchDynamic(
  @RequestParam(required = false) String name,
  @RequestParam(required = false) String email,
  @RequestParam(required = false) Long roleId,
  @Valid @ModelAttribute PaginationDTO paginationDTO
) {
  return userService.searchDynamic(name, email, roleId, paginationDTO);
}
```

---

## 7️⃣ Manejo de Excepciones Global

```java
package com.main.api.config;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(MethodArgumentNotValidException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public ResponseEntity<Map<String, Object>> handleValidationException(
    MethodArgumentNotValidException ex
  ) {
    Map<String, Object> response = new HashMap<>();
    Map<String, String> errors = new HashMap<>();

    ex
      .getBindingResult()
      .getFieldErrors()
      .forEach(error ->
        errors.put(
          error.getField(),
          error.getDefaultMessage() != null
            ? error.getDefaultMessage()
            : "Valor inválido"
        )
      );

    response.put("status", HttpStatus.BAD_REQUEST.value());
    response.put("message", "Error de validación");
    response.put("errors", errors);

    return ResponseEntity.badRequest().body(response);
  }

  @ExceptionHandler(Exception.class)
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
    Map<String, Object> response = new HashMap<>();
    response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
    response.put("message", "Error interno del servidor");
    response.put("error", ex.getMessage());

    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
  }
}
```

---

## 8️⃣ Comandos cURL para Pruebas

```bash
# Paginación simple
curl "http://localhost:8080/api/v1/users/paginated?page=1&limit=10"

# Página 2
curl "http://localhost:8080/api/v1/users/paginated?page=2&limit=10"

# Búsqueda por nombre
curl "http://localhost:8080/api/v1/users/search-by-name?name=juan&page=1&limit=10"

# Búsqueda por email
curl "http://localhost:8080/api/v1/users/search-by-email?email=@gmail&page=1&limit=10"

# Búsqueda avanzada (nombre o email)
curl "http://localhost:8080/api/v1/users/search?search=juan&page=1&limit=10"

# Búsqueda con filtros múltiples
curl "http://localhost:8080/api/v1/users/search-advanced?search=juan&roleId=1&page=1&limit=10"

# Con ordenamiento personalizado
curl "http://localhost:8080/api/v1/users/search-with-sort?search=juan&sortBy=name&sortDirection=ASC&page=1&limit=10"

# Búsqueda dinámica
curl "http://localhost:8080/api/v1/users/search-dynamic?name=juan&email=@gmail&roleId=1&page=1&limit=10"
```

---

## 9️⃣ Configuración en application.properties

```properties
# Ver SQL generado
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Ver parámetros vinculados
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Pool de conexiones
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
```

---

## 🔟 Pattern: Crear DTO de Filtro Avanzado

```java
package com.main.api.modules.users.dtos;

import jakarta.validation.constraints.*;

public class UserFilterDTO {

  private String search;

  private Long roleId;

  @Pattern(regexp = "^(name|email|id)$", message = "Campo de ordenamiento inválido")
  private String sortBy = "id";

  @Pattern(regexp = "^(ASC|DESC)$", message = "Dirección de ordenamiento inválida")
  private String sortDirection = "DESC";

  @NotNull
  @Min(1)
  private Integer page = 1;

  @NotNull
  @Min(1)
  @Max(100)
  private Integer limit = 10;

  // Getters y Setters
  public String getSearch() { return search; }
  public void setSearch(String search) { this.search = search; }

  public Long getRoleId() { return roleId; }
  public void setRoleId(Long roleId) { this.roleId = roleId; }

  public String getSortBy() { return sortBy != null ? sortBy : "id"; }
  public void setSortBy(String sortBy) { this.sortBy = sortBy; }

  public String getSortDirection() { return sortDirection != null ? sortDirection : "DESC"; }
  public void setSortDirection(String sortDirection) { this.sortDirection = sortDirection; }

  public Integer getPage() { return page != null ? page : 1; }
  public void setPage(Integer page) { this.page = page; }

  public Integer getLimit() { return limit != null ? limit : 10; }
  public void setLimit(Integer limit) { this.limit = limit; }
}
```

---

## 1️⃣1️⃣ Fórmulas Rápidas

```
CONVERSIÓN DE PÁGINA:
  Spring usa = Usuario ve - 1
  Ejemplo: page=5 → PageRequest.of(4, ...)

CÁLCULO DE OFFSET:
  OFFSET = (page - 1) * limit
  Ejemplo: page=3, limit=10 → OFFSET = 20

TOTAL DE PÁGINAS:
  totalPages = ceil(totalElements / limit)
  Ejemplo: 100 elementos, limit=10 → 10 páginas

ELEMENTOS EN PÁGINA:
  elementos = min(limit, totalElements - currentOffset)
  Ejemplo: 100 total, page=10, limit=10 → 0 (última vacía)
```

---

## 1️⃣2️⃣ Imports Necesarios

```java
// Spring Data
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Spring Web
import org.springframework.web.bind.annotation.*;

// Jakarta Validation
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

// Spring Context
import org.springframework.stereotype.Service;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Controller;
```

---

## 1️⃣3️⃣ Respuesta JSON de Ejemplo

```json
{
  "content": [
    {
      "id": 11,
      "name": "Juan",
      "email": "juan@email.com"
    },
    {
      "id": 12,
      "name": "María",
      "email": "maria@email.com"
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
    "paged": true,
    "unpaged": false
  },
  "totalElements": 100,
  "totalPages": 10,
  "last": false,
  "size": 10,
  "number": 1,
  "numberOfElements": 10,
  "first": false,
  "empty": false
}
```

---

## 1️⃣4️⃣ Validaciones Comunes

```java
// Página válida
@Min(value = 1, message = "La página debe ser al menos 1")
private Integer page;

// Límite válido
@Min(value = 1, message = "El límite debe ser al menos 1")
@Max(value = 100, message = "El límite no puede exceder 100")
private Integer limit;

// Campo de búsqueda no vacío
@NotBlank(message = "El campo de búsqueda no puede estar vacío")
private String search;

// Enum válido
@Pattern(regexp = "^(ASC|DESC)$", message = "Debe ser ASC o DESC")
private String sortDirection;

// ID debe existir
@NotNull(message = "El ID del rol no puede ser nulo")
private Long roleId;
```

---

## 1️⃣5️⃣ Debugging - Activar Logs

```properties
# application.properties

# SQL completo
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Parámetros de queries
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE

# Logs de Spring Data
logging.level.org.springframework.data=DEBUG

# Logs de tu aplicación
logging.level.com.main.api=DEBUG
```

**En código:**
```java
private static final Logger logger = LoggerFactory.getLogger(UserService.class);

public Page<User> search(String search, PaginationDTO dto) {
  logger.info("Buscando usuarios con: {}", search);
  logger.debug("Page: {}, Limit: {}", dto.getPage(), dto.getLimit());
  
  Pageable pageable = PageRequest.of(dto.getPage() - 1, dto.getLimit());
  Page<User> result = userRepository.searchByNameOrEmail(search, pageable);
  
  logger.info("Encontrados {} usuarios", result.getTotalElements());
  return result;
}
```

---

## Atajos Útiles

| Necesitas | Usa |
|-----------|-----|
| Crear Pageable | `PageRequest.of(page-1, limit)` |
| Agregar sort | `PageRequest.of(page-1, limit, Sort.by("field"))` |
| Sort descendente | `Sort.by("field").descending()` |
| Sort múltiple | `.and(Sort.by("field2"))` |
| Retorno paginado | `Page<Entity>` |
| Contenido sin metadatos | `page.getContent()` |
| Total de elementos | `page.getTotalElements()` |
| Total de páginas | `page.getTotalPages()` |
| ¿Hay siguiente? | `page.hasNext()` |
| ¿Es primera? | `page.isFirst()` |
| Búsqueda flexible | `LOWER(field) LIKE LOWER(CONCAT(...))` |
| Filtro opcional | `(:param IS NULL OR condition)` |
| Specification AND | `Specification.where(spec1).and(spec2)` |
| Specification OR | `Specification.where(spec1).or(spec2)` |
