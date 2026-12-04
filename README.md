# Café Origen API

API REST para la gestión de **categorías** y **productos** de un catálogo de cafetería. Construida con Spring Boot y PostgreSQL, expone operaciones CRUD, validación de datos, manejo centralizado de errores y documentación OpenAPI interactiva.

## Stack tecnológico

| Tecnología | Versión |
| --- | --- |
| Java | 17 |
| Spring Boot | 4.2.0 |
| Spring Web MVC | starter incluido |
| Spring Data JPA / Hibernate | starter incluido |
| PostgreSQL | driver en scope `runtime` |
| Bean Validation (Jakarta) | starter incluido |
| springdoc-openapi (Swagger UI) | 3.2.0 |
| Maven Wrapper | 3.3.4 (Maven 3.10.1) |

## Arquitectura

```
Cliente HTTP
    │
    ▼
Controllers  ──►  Services (productos)  ──►  Repositories (JPA)  ──►  PostgreSQL
    │                     │                        │
    │                     └── Reglas de negocio    └── Entidades: Categoría, Producto
    ▼
DTOs (records) + @RestControllerAdvice (respuestas de error uniformes)
```

- **Controllers:** `GET`, `POST`, `PUT` y `DELETE` bajo `/api/categorias` y `/api/productos`.
- **Service:** `ProductoService` concentra la validación de negocio de productos. Las categorías son gestionadas directamente por el controlador a través de su repositorio.
- **DTOs:** `ProductoRequest`, `ProductoResponse`, `CategoriaResponse` y `ErrorResponse` son `record`s inmutables; las entidades JPA no se exponen directamente en las respuestas.
- **Persistencia:** repositorios `JpaRepository` sobre el esquema `cafe`. Hibernate no modifica el esquema (`ddl-auto=none`).

## Requisitos previos

- JDK 17 o superior.
- PostgreSQL con un servidor escuchando en el **puerto 5433**.
- Variables de entorno configuradas para la conexión (ver [Configuración](#configuración)).

## Puesta en marcha

### 1. Crear la base de datos

El script [`cafe_db.sql`](cafe_db.sql) crea el rol `cafe_app`, la base de datos `cafe`, el esquema `cafe`, las tablas y los permisos necesarios:

```bash
psql -U postgres -f cafe_db.sql
```

El esquema queda definido así:

```sql
CREATE SCHEMA cafe AUTHORIZATION cafe_app;

CREATE TABLE cafe.categorias (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255)
);

CREATE TABLE cafe.productos (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255),
    descripcion VARCHAR(255),
    precio INTEGER NOT NULL,
    categoria_id BIGINT REFERENCES cafe.categorias(id)
);
```

El propio script incluye datos de ejemplo opcionales al final (comentados).

### 2. Configurar el password

El password de la base de datos **no está hardcodeado**; se lee de la variable de entorno `DB_PASSWORD`. El valor debe coincidir con el del rol creado por `cafe_db.sql` (`cafe_app` por defecto):

```powershell
# PowerShell (Windows)
$env:DB_PASSWORD = "cafe_app"
```

```bash
# Bash / macOS / Linux
export DB_PASSWORD=cafe_app
```

### 3. Ejecutar la aplicación

```powershell
# Windows
.\mvnw.cmd spring-boot:run
```

```bash
# macOS / Linux
./mvnw spring-boot:run
```

La API queda disponible en `http://localhost:8080` (puerto por defecto de Spring Boot).

### Build y pruebas

```bash
./mvnw clean package          # genera target/cafe-origen-api-0.0.1-SNAPSHOT.jar
./mvnw test                   # ejecuta la suite de pruebas
java -jar target/cafe-origen-api-0.0.1-SNAPSHOT.jar
```

## Configuración

Propiedades en [`src/main/resources/application.properties`](src/main/resources/application.properties):

| Propiedad | Valor | Descripción |
| --- | --- | --- |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5433/cafe?currentSchema=cafe` | Conexión a PostgreSQL. |
| `spring.datasource.username` | `cafe_app` | Usuario de la base de datos. |
| `spring.datasource.password` | `${DB_PASSWORD}` | Password inyectado por variable de entorno. |
| `spring.jpa.hibernate.ddl-auto` | `none` | Hibernate no crea ni altera tablas; el esquema viene de `cafe_db.sql`. |
| `spring.jpa.properties.hibernate.default_schema` | `cafe` | Esquema por defecto para las entidades. |
| `spring.jpa.database-platform` | `org.hibernate.dialect.PostgreSQLDialect` | Dialecto explícito. |
| `spring.jpa.open-in-view` | `false` | Desactiva la sesión JPA ligada al request HTTP. |

## Endpoints

### Categorías — `/api/categorias`

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| `GET` | `/api/categorias` | Lista todas las categorías. | `200` · `[{ id, nombre }]` |
| `GET` | `/api/categorias/{id}` | Obtiene una categoría por id. | `200` · `{ id, nombre }` / `404` |
| `POST` | `/api/categorias` | Crea una categoría. El cuerpo **no debe incluir `id`**. | `201` · `{ id, nombre }` / `400` |
| `PUT` | `/api/categorias/{id}` | Actualiza el `nombre` de una categoría. | `200` · `{ id, nombre }` / `404` |
| `DELETE` | `/api/categorias/{id}` | Elimina una categoría. | `204` / `404` / `409` |

### Productos — `/api/productos`

| Método | Ruta | Descripción | Respuesta |
| --- | --- | --- | --- |
| `GET` | `/api/productos` | Lista todos los productos con su categoría. | `200` · `[ProductoResponse]` |
| `GET` | `/api/productos/{id}` | Obtiene un producto por id. | `200` · `ProductoResponse` / `404` |
| `POST` | `/api/productos` | Crea un producto. | `201` · `ProductoResponse` / `400` |
| `PUT` | `/api/productos/{id}` | Actualiza nombre, descripción, precio y categoría. | `200` · `ProductoResponse` / `400` / `404` |
| `DELETE` | `/api/productos/{id}` | Elimina un producto. | `204` / `404` |

### Ejemplos

Crear una categoría:

```http
POST /api/categorias
Content-Type: application/json

{ "nombre": "Bebidas" }
```

```json
{ "id": 1, "nombre": "Bebidas" }
```

Crear un producto:

```http
POST /api/productos
Content-Type: application/json

{
  "nombre": "Café Origen",
  "descripcion": "Café de especialidad",
  "precio": 12000,
  "categoriaId": 1
}
```

```json
{
  "id": 1,
  "nombre": "Café Origen",
  "descripcion": "Café de especialidad",
  "precio": 12000,
  "categoria": { "id": 1, "nombre": "Bebidas" }
}
```

## Validaciones y reglas de negocio

**Productos** (`ProductoRequest` + `ProductoService`):

- `nombre`: obligatorio, no vacío y máximo 60 caracteres.
- `precio`: entero mayor que cero.
- `categoriaId`: obligatorio y debe corresponder a una categoría existente.
- Al crear, el `id` del producto se fuerza a `null` para que lo genere la base de datos.

**Categorías** (`Categoria`):

- `nombre`: obligatorio y máximo 60 caracteres.
- No se permite enviar `id` en el cuerpo al crear.
- No se puede eliminar una categoría que tenga productos asociados (restricción de clave foránea).

## Manejo de errores

Todas las respuestas de error usan el mismo formato (`ErrorResponse`):

```json
{
  "estado": 400,
  "mensaje": "Datos de entrada inválidos. Revisa los campos indicados.",
  "errores": {
    "nombre": "El nombre es obligatorio"
  }
}
```

| Situación | Código | Mensaje |
| --- | --- | --- |
| Recurso no encontrado | `404` | `"Producto con id X no encontrado"` / equivalente para categoría. |
| Regla de negocio incumplida | `400` | Mensaje descriptivo de la regla. |
| Error de validación Bean Validation | `400` | `"Datos de entrada inválidos..."` + mapa de errores por campo. |
| Cuerpo JSON ilegible | `400` | `"El cuerpo de la petición no es válido o no se pudo leer."` |
| Conflicto de integridad (FK) | `409` | `"No se puede realizar la operación: hay productos asociados a esta categoría."` |
| Error inesperado | `500` | `"Error inesperado: ..."` |

## Modelo de datos

```mermaid
erDiagram
    CATEGORIAS ||--o{ PRODUCTOS : "contiene"
    CATEGORIAS {
        bigint id PK
        varchar nombre
    }
    PRODUCTOS {
        bigint id PK
        varchar nombre
        varchar descripcion
        integer precio
        bigint categoria_id FK
    }
```

## Documentación interactiva

Con la aplicación en ejecución:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Especificación OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Estructura del proyecto

```
cafe-origen-api/
├── cafe_db.sql                       # DDL, permisos y datos de ejemplo
├── pom.xml                           # Dependencias y plugin de Spring Boot
├── mvnw / mvnw.cmd / .mvn/           # Maven Wrapper
├── postman/                          # Artefactos de Postman (spec de ejemplo)
└── src/main/
    ├── java/com/cafeorigen/cafe_origen_api/
    │   ├── CafeOrigenApiApplication.java
    │   ├── controller/               # CategoriaController, ProductoController
    │   ├── dto/                      # Request/Response records
    │   ├── exception/                # Excepciones y @RestControllerAdvice
    │   ├── model/                    # Entidades JPA
    │   ├── repository/               # Repositorios Spring Data JPA
    │   └── service/                  # ProductoService
    └── resources/application.properties
```

> **Nota:** la spec incluida en `postman/specs/` (`New Specification.yaml`) es una plantilla de ejemplo ("Sample API") y aún no documenta los endpoints de este proyecto. La fuente de verdad de la API es Swagger UI / `/v3/api-docs`.
