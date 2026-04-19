# 📚 Guía: Paginación y Filtros en Spring Data JPA

## 🎯 ¿Qué es Paginación?

La paginación es dividir un conjunto grande de datos en "páginas" más pequeñas para:
- ✅ Mejorar performance (no cargar todo de una vez)
- ✅ Mejorar UX (evitar que se bloquee la aplicación)
- ✅ Reducir uso de memoria

**Ejemplo:**
- Tienes 100 usuarios
- Si pides 10 por página: necesitas 10 páginas
- Página 1: usuarios 1-10
- Página 2: usuarios 11-20
- Página 3: usuarios 21-30... etc

---

## 🔍 ¿Qué son Filtros?

Los filtros te permiten buscar datos específicos según criterios:
- Buscar usuarios por nombre
- Buscar usuarios por email
- Buscar usuarios por rol
- Combinaciones de criterios

---

## 📋 Componentes Clave

### 1. **Page<T>** (Objeto de Resultado)
```java
public interface Page<T> extends Slice<T> {
  int getTotalPages();           // Total de páginas
  long getTotalElements();       // Total de elementos
  List<T> getContent();          // Los datos de esta página
  boolean hasNext();             // ¿Hay próxima página?
  boolean hasPrevious();         // ¿Hay página anterior?
}
```

**Respuesta JSON de Page:**
```json
{
  "content": [
    { "id": 1, "name": "Juan", "email": "juan@email.com" },
    { "id": 2, "name": "María", "email": "maria@email.com" }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": { "sorted": true, "orders": [...] },
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalPages": 10,
  "totalElements": 100,
  "last": false,
  "size": 10,
  "number": 0,
  "sort": { "sorted": true, "orders": [...] },
  "numberOfElements": 10,
  "first": true,
  "empty": false
}
```

### 2. **Pageable** (Configuración de Paginación)
Define:
- Página actual (0-based, así que página 1 = 0)
- Tamaño de página (cuántos elementos por página)
- Ordenamiento

```java
// Creando un Pageable manualmente
Pageable pageable = PageRequest.of(
  0,                              // página 0 (primera página)
  10,                             // 10 elementos por página
  Sort.by("id").descending()      // ordenar por id descendente
);
```

### 3. **Sort** (Ordenamiento)
```java
// Ordenar ascendente
Sort.by("name").ascending()

// Ordenar descendente
Sort.by("id").descending()

// Múltiples criterios
Sort.by("name").ascending()
    .and(Sort.by("email").descending())
```

---

## 💻 Implementación Paso a Paso

### Paso 1: DTO de Paginación (FilterPaginationDTO)
```java
public class FilterPaginationDTO {
  private Integer page = 1;      // 1-based (usuario ve página 1)
  private Integer limit = 10;    // cuántos elementos por página

  public Integer getPage() {
    return this.page != null ? this.page : 1;
  }

  public Integer getLimit() {
    return this.limit != null ? this.limit : 10;
  }
}
```

**Por qué Integer y no int:**
- `int` es primitivo y no puede ser null
- Si envías `page=` (vacío), Spring no puede convertirlo y falla
- `Integer` permite null y se maneja mejor

---

### Paso 2: Métodos en Repository

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

  // 1️⃣ Búsqueda simple por nombre (contiene la palabra)
  Page<User> findByNameContainingIgnoreCase(String name, Pageable pageable);

  // 2️⃣ Búsqueda simple por email
  Page<User> findByEmailContainingIgnoreCase(String email, Pageable pageable);

  // 3️⃣ Búsqueda avanzada con @Query (nombre O email)
  @Query(
    "SELECT u FROM User u WHERE " +
      "LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
      "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))"
  )
  Page<User> searchUsers(@Param("search") String search, Pageable pageable);
}
```

**¿Qué hacen estos métodos?**

1. `findByNameContainingIgnoreCase(String name, Pageable pageable)`
   - Busca usuarios cuyo nombre CONTENGA la palabra (case-insensitive)
   - Ejemplo: búsqueda="Juan" → encontrará "Juan", "juanito", "juanín"
   - Retorna una `Page` con los resultados paginados

2. `@Query` personalizado
   - `LIKE '%search%'` → búsqueda flexible
   - `LOWER()` → ignora mayúsculas/minúsculas
   - `OR` → busca en nombre O email
   - `CONCAT()` → agrega % antes y después

---

### Paso 3: Métodos en Service

```java
@Service
public class UserService {

  private final UserRepository userRepository;

  // Método 1: Solo paginación (sin filtros)
  public Page<User> getUsersFiltersPagination(
    FilterPaginationDTO filterPagination
  ) {
    // Convertir página 1-based a 0-based para Spring
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,    // Resta 1 porque Spring usa 0-based
      filterPagination.getLimit(),
      Sort.by("id").descending()
    );

    return userRepository.findAll(pageable);
  }

  // Método 2: Búsqueda por nombre
  public Page<User> searchUsersByName(
    String name,
    FilterPaginationDTO filterPagination
  ) {
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,
      filterPagination.getLimit(),
      Sort.by("name").ascending()
    );

    return userRepository.findByNameContainingIgnoreCase(name, pageable);
  }

  // Método 3: Búsqueda avanzada
  public Page<User> searchUsers(
    String search,
    FilterPaginationDTO filterPagination
  ) {
    Pageable pageable = PageRequest.of(
      filterPagination.getPage() - 1,
      filterPagination.getLimit(),
      Sort.by("id").descending()
    );

    return userRepository.searchUsers(search, pageable);
  }
}
```

**Punto importante: Conversión de página**
```
Usuario ve página 1 ↔ Spring usa página 0
Usuario ve página 2 ↔ Spring usa página 1
Usuario ve página 3 ↔ Spring usa página 2

Por eso restamos 1: filterPagination.getPage() - 1
```

---

### Paso 4: Endpoints en Controller

```java
@RestController
@RequestMapping("api/v1/users")
public class UserController {

  // ✅ Endpoint 1: Solo paginación
  // GET /api/v1/users/pagination?page=1&limit=10
  @GetMapping("/pagination")
  public Page<User> getUsersWithPagination(
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return userService.getUsersFiltersPagination(filterPagination);
  }

  // ✅ Endpoint 2: Búsqueda avanzada (nombre O email)
  // GET /api/v1/users/search?search=juan&page=1&limit=10
  @GetMapping("/search")
  public Page<User> searchUsers(
    @RequestParam String search,
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return userService.searchUsers(search, filterPagination);
  }

  // ✅ Endpoint 3: Búsqueda por nombre
  // GET /api/v1/users/search-by-name?name=juan&page=1&limit=10
  @GetMapping("/search-by-name")
  public Page<User> searchUsersByName(
    @RequestParam String name,
    @Valid @ModelAttribute FilterPaginationDTO filterPagination
  ) {
    return userService.searchUsersByName(name, filterPagination);
  }
}
```

---

## 🧪 Ejemplos de Uso (cURL)

### Ejemplo 1: Paginación Simple
```bash
# Primera página
curl "http://localhost:8080/api/v1/users/pagination?page=1&limit=10"

# Segunda página
curl "http://localhost:8080/api/v1/users/pagination?page=2&limit=10"

# Tercera página con menos resultados por página
curl "http://localhost:8080/api/v1/users/pagination?page=3&limit=5"
```

**Respuesta:**
```json
{
  "content": [
    {"id": 1, "name": "Juan", "email": "juan@email.com"},
    {"id": 2, "name": "María", "email": "maria@email.com"}
  ],
  "totalPages": 10,
  "totalElements": 100,
  "number": 0,
  "size": 10,
  "hasNext": true,
  "hasPrevious": false
}
```

### Ejemplo 2: Búsqueda por Nombre
```bash
curl "http://localhost:8080/api/v1/users/search-by-name?name=juan&page=1&limit=10"
```

### Ejemplo 3: Búsqueda Avanzada
```bash
curl "http://localhost:8080/api/v1/users/search?search=juan&page=1&limit=10"
```

---

## 🔧 Casos de Uso Avanzados

### Caso 1: Filtros Múltiples
```java
// En Repository
@Query(
  "SELECT u FROM User u WHERE " +
    "(:name IS NULL OR LOWER(u.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
    "(:roleId IS NULL OR u.role.id = :roleId)"
)
Page<User> findByNameAndRole(
  @Param("name") String name,
  @Param("roleId") Long roleId,
  Pageable pageable
);

// En Service
public Page<User> searchByNameAndRole(
  String name,
  Long roleId,
  FilterPaginationDTO filterPagination
) {
  Pageable pageable = PageRequest.of(
    filterPagination.getPage() - 1,
    filterPagination.getLimit()
  );
  return userRepository.findByNameAndRole(name, roleId, pageable);
}
```

### Caso 2: Specification para Filtros Dinámicos
```java
// En Repository
public interface UserRepository extends JpaRepository<User, Long>,
    JpaSpecificationExecutor<User> {
}

// En Service
public Page<User> searchDynamic(String name, Long roleId, 
    FilterPaginationDTO filterPagination) {
  Specification<User> spec = (root, query, cb) -> {
    List<Predicate> predicates = new ArrayList<>();
    
    if (name != null && !name.isEmpty()) {
      predicates.add(
        cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%")
      );
    }
    
    if (roleId != null) {
      predicates.add(cb.equal(root.get("role").get("id"), roleId));
    }
    
    return cb.and(predicates.toArray(new Predicate[0]));
  };
  
  Pageable pageable = PageRequest.of(
    filterPagination.getPage() - 1,
    filterPagination.getLimit()
  );
  
  return userRepository.findAll(spec, pageable);
}
```

---

## 📊 Comparativa de Métodos

| Método | Complejidad | Casos de Uso | Performance |
|--------|-------------|-------------|------------|
| `findByNameContaining` | Baja | Búsquedas simples | ⭐⭐⭐⭐ |
| `@Query` custom | Media | Búsquedas específicas | ⭐⭐⭐⭐ |
| `Specification` | Alta | Filtros dinámicos | ⭐⭐⭐ |

---

## ⚡ Tips de Optimización

### 1. Índices en Base de Datos
```sql
-- Para búsquedas frecuentes por nombre
CREATE INDEX idx_user_name ON users(name);
CREATE INDEX idx_user_email ON users(email);
```

### 2. Limitar Máximo de Resultados
```java
@Max(value = 100)  // Evita que pidan 10,000 por página
private Integer limit = 10;
```

### 3. Usar @Transactional(readOnly = true)
```java
@Transactional(readOnly = true)
public Page<User> searchUsers(String search, FilterPaginationDTO filter) {
  // ...
}
```

---

## 🎓 Resumen

```
FilterPaginationDTO
      ↓
  Controller
      ↓
  Service (crea Pageable)
      ↓
  Repository (ejecuta query)
      ↓
  Base de Datos
      ↓
  Page<User>
      ↓
  JSON Response
```

**Flujo:**
1. Usuario envía: `?page=2&limit=10`
2. DTO convierte y valida
3. Service crea `PageRequest.of(1, 10)` (1 = 2-1)
4. Repository ejecuta: `LIMIT 10 OFFSET 10`
5. Base de datos retorna 10 registros
6. Spring envuelve en `Page<User>`
7. Se serializa a JSON con metadatos
