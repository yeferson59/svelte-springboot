# 📊 Ejemplo Visual: Flujo Completo de Paginación

## 🌐 Escenario Real

Imagina que tienes una tabla con **100 usuarios** en la base de datos:

```
USUARIO 1   → Juan
USUARIO 2   → María
USUARIO 3   → Pedro
USUARIO 4   → Ana
USUARIO 5   → Carlos
...
USUARIO 100 → Sofia
```

---

## 📱 Cliente Hace una Solicitud

```
GET /api/v1/users/pagination?page=2&limit=10
```

**¿Qué significa esto?**
- `page=2` → Quiero la segunda página
- `limit=10` → Quiero 10 usuarios por página

---

## 1️⃣ CONTROLADOR (UserController)

```java
@GetMapping("/pagination")
public Page<User> getUsersWithPagination(
  @Valid @ModelAttribute FilterPaginationDTO filterPagination
) {
  // filterPagination.page = 2
  // filterPagination.limit = 10
  
  return userService.getUsersFiltersPagination(filterPagination);
}
```

**El Controller:**
- ✅ Recibe los parámetros: `page=2&limit=10`
- ✅ Spring crea `FilterPaginationDTO` automáticamente
- ✅ Valida los parámetros (@Valid)
- ✅ Pasa al servicio

---

## 2️⃣ SERVICIO (UserService)

```java
public Page<User> getUsersFiltersPagination(
  FilterPaginationDTO filterPagination
) {
  // Recibimos:
  // filterPagination.getPage() = 2 (lo que el usuario ve)
  // filterPagination.getLimit() = 10 (cuántos por página)
  
  // ⚠️ IMPORTANTE: Spring usa 0-based, usuario ve 1-based
  // Página 1 del usuario = índice 0 en Spring
  // Página 2 del usuario = índice 1 en Spring
  
  int pageSpring = filterPagination.getPage() - 1;  // 2 - 1 = 1
  
  // Crear Pageable
  Pageable pageable = PageRequest.of(
    1,                              // índice 1 (página 2)
    10,                             // 10 elementos
    Sort.by("id").descending()      // ordenar por id descendente
  );
  
  // ✅ Enviar al repositorio
  return userRepository.findAll(pageable);
}
```

**El Service:**
- ✅ Recibe: `page=2, limit=10`
- ✅ Convierte a 0-based: `page=1` (porque 2-1=1)
- ✅ Crea `Pageable` con configuración
- ✅ Llama al repositorio

---

## 3️⃣ REPOSITORIO (UserRepository)

```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  // JpaRepository hereda findAll(Pageable pageable)
  // que es lo que usamos
}
```

**El Repository:**
- ✅ Recibe `Pageable` con: página=1, tamaño=10, orden=DESC
- ✅ Convierte a SQL automáticamente

---

## 4️⃣ BASE DE DATOS

El SQL que se ejecuta:

```sql
SELECT * FROM users
ORDER BY id DESC
LIMIT 10          -- cuántos registros
OFFSET 10;        -- cuántos saltar
```

**¿Cómo calcula OFFSET?**
```
OFFSET = (página - 1) * limite
OFFSET = (1) * 10 = 10

Significa: salta 10 registros y dame los siguientes 10
```

**Visualización:**

```
ÍNDICE  ID  NOMBRE          ← OFFSET empieza aquí
────────────────────────
0       1   Juan           │ Página 1
1       2   María          │ (usuarios 1-10)
2       3   Pedro          │
3       4   Ana            │
4       5   Carlos         │
5       6   Laura          │
6       7   Diego          │
7       8   Elena          │
8       9   Francisco      │
9       10  Gabriela       │
────────────────────────
10      11  Héctor         ← OFFSET = 10 (AQUÍ EMPIEZA)
11      12  Iris           │ Página 2
12      13  Javier         │ (usuarios 11-20)
13      14  Karen          │
14      15  Luis           │
15      16  Marta          │
16      17  Nicolás        │
17      18  Olga           │
18      19  Pablo          │
19      20  Querida        │
────────────────────────
20      21  Roberto        ← Página 3 empieza aquí
...
```

**La BD retorna:**
```
┌─────────────────────────────┐
│ PÁGINA 2 (usuarios 11-20)   │
├─────┬─────────────────┐
│ ID  │ NOMBRE          │
├─────┼─────────────────┤
│ 11  │ Héctor          │
│ 12  │ Iris            │
│ 13  │ Javier          │
│ 14  │ Karen           │
│ 15  │ Luis            │
│ 16  │ Marta           │
│ 17  │ Nicolás         │
│ 18  │ Olga            │
│ 19  │ Pablo           │
│ 20  │ Querida         │
└─────┴─────────────────┘
```

---

## 5️⃣ SPRING ENVUELVE EN Page<User>

```java
// Spring crea automáticamente:
Page<User> resultado = {
  content: [
    { id: 11, name: "Héctor", email: "hector@..." },
    { id: 12, name: "Iris", email: "iris@..." },
    // ... 8 más ...
    { id: 20, name: "Querida", email: "querida@..." }
  ],
  
  // Metadatos útiles:
  totalElements: 100,          // Total de usuarios en BD
  totalPages: 10,              // 100 usuarios / 10 por página = 10 páginas
  number: 1,                   // Estamos en página 1 (0-based)
  size: 10,                    // 10 elementos en esta página
  hasNext: true,               // ¿Hay página 3? SÍ
  hasPrevious: true,           // ¿Hay página 1? SÍ
  isFirst: false,              // ¿Es la primera? NO
  isLast: false                // ¿Es la última? NO
}
```

---

## 6️⃣ RESPUESTA JSON AL CLIENTE

```json
{
  "content": [
    {
      "id": 11,
      "name": "Héctor",
      "email": "hector@email.com",
      "role": { "id": 1, "name": "USER" }
    },
    {
      "id": 12,
      "name": "Iris",
      "email": "iris@email.com",
      "role": { "id": 1, "name": "USER" }
    },
    // ... 8 más ...
    {
      "id": 20,
      "name": "Querida",
      "email": "querida@email.com",
      "role": { "id": 1, "name": "USER" }
    }
  ],
  "pageable": {
    "pageNumber": 1,
    "pageSize": 10,
    "sort": {
      "sorted": true,
      "unsorted": false,
      "empty": false
    },
    "offset": 10,
    "paged": true,
    "unpaged": false
  },
  "totalPages": 10,
  "totalElements": 100,
  "last": false,
  "size": 10,
  "number": 1,
  "sort": {
    "sorted": true,
    "unsorted": false,
    "empty": false
  },
  "numberOfElements": 10,
  "first": false,
  "empty": false
}
```

---

## 🎬 Timeline Completo

```
┌─────────────────────────────────────────────────────────────┐
│                    LÍNEA DE TIEMPO                          │
└─────────────────────────────────────────────────────────────┘

   T=0ms: Cliente envía GET /api/v1/users/pagination?page=2&limit=10
              ↓
   T=1ms: Controller recibe y crea FilterPaginationDTO
              ↓
   T=2ms: Service convierte: page=2 → pageIndex=1
              ↓
   T=3ms: Service crea: PageRequest.of(1, 10, Sort.DESC)
              ↓
   T=4ms: Service llama: userRepository.findAll(pageable)
              ↓
   T=5ms: JPA genera SQL: SELECT * FROM users LIMIT 10 OFFSET 10
              ↓
   T=10ms: Base de datos busca registros 11-20
              ↓
   T=15ms: BD retorna 10 registros
              ↓
   T=16ms: Spring convierte a Page<User>
              ↓
   T=17ms: Controller retorna Page<User>
              ↓
   T=18ms: Spring serializa a JSON
              ↓
   T=20ms: Cliente recibe JSON con usuarios 11-20
```

---

## 🧮 Tabla de Conversiones

| Lo que Usuario Ve | Spring Usa Internamente | OFFSET SQL |
|---|---|---|
| página=1, limit=10 | page=0, limit=10 | OFFSET 0 (usuarios 1-10) |
| página=2, limit=10 | page=1, limit=10 | OFFSET 10 (usuarios 11-20) |
| página=3, limit=10 | page=2, limit=10 | OFFSET 20 (usuarios 21-30) |
| página=5, limit=25 | page=4, limit=25 | OFFSET 100 (usuarios 101-125) |

---

## 🔍 Con Búsqueda + Paginación

```
GET /api/v1/users/search?search=juan&page=2&limit=5
```

**Flujo:**

```
1. Controller recibe: search="juan", page=2, limit=5

2. Service crea SQL:
   SELECT * FROM users 
   WHERE LOWER(name) LIKE '%juan%' 
      OR LOWER(email) LIKE '%juan%'
   ORDER BY id DESC
   LIMIT 5 OFFSET 5

3. BD ejecuta búsqueda primero, luego aplica paginación

4. Ejemplo resultado:
   - Total encontrado: 23 usuarios con "juan"
   - Página 2: usuarios 6-10 de los 23 resultados
   - totalElements: 23
   - totalPages: 5 (23 / 5 = 4.6 → redondea a 5)

5. JSON incluye:
   {
     "content": [6 usuarios con "juan"],
     "totalElements": 23,
     "totalPages": 5,
     "number": 1,
     "hasNext": true,
     "hasPrevious": true
   }
```

---

## 📈 Optimizaciones

### ✅ BUENO - Sin Búsqueda
```
Usuarios totales: 100
Página 2: retorna 10 usuarios
```

### ✅ BUENO - Con Búsqueda Indexada
```
Búsqueda: "juan" (nombre indexado)
Resultados encontrados: 15
Página 2: retorna 5 usuarios de 15
```

### ⚠️ CUIDADO - Sin Índices
```
Búsqueda lenta porque BD debe escanear TODA la tabla
Si la tabla tiene 1,000,000 registros, es muy lento
```

### ⚠️ CUIDADO - Sin Límite
```
Cliente pide: page=1&limit=1000000
BD retorna millones de registros
Colapso de memoria y red
```

---

## 🛠️ Debugging

### Ver el SQL generado

Agregar a `application.properties`:
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

**Salida:**
```sql
Hibernate: 
    select
        u1_0.id,
        u1_0.name,
        u1_0.email,
        u1_0.role_id 
    from
        users u1_0 
    order by
        u1_0.id desc 
    limit
        ? offset ?
```

### Ver parámetros
```
Binding parameter [1] as [10] - [10]
Binding parameter [2] as [10] - [10]
```

---

## 🎓 Conceptos Clave a Recordar

| Concepto | Explicación |
|----------|------------|
| **Page<T>** | Objeto que contiene datos + metadatos de paginación |
| **Pageable** | Configuración: qué página, cuántos items, cómo ordenar |
| **0-based** | Spring cuenta desde 0; usuario ve desde 1 |
| **LIMIT** | Cuántos registros retorna (el `limit` en la query) |
| **OFFSET** | Cuántos registros saltar (se calcula como `(page-1)*limit`) |
| **Sort** | Cómo ordenar: ASC o DESC |
| **Content** | Los datos reales de la página |
| **Metadata** | totalPages, totalElements, hasNext, etc. |
