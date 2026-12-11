# Miapi — API de Franquicias, Sucursales y Productos

API REST construida con **Spring Boot** para administrar una red de franquicias.
Permite crear franquicias, agregarles sucursales, registrar productos, actualizar
nombres y stock, eliminar productos y consultar, por sucursal, el producto con mayor
stock de una franquicia.

## Modelo de dominio

```
Franquicia 1 ──── N Sucursal 1 ──── N Producto
```

- Una **franquicia** tiene muchas **sucursales** (nombre único a nivel global).
- Una **sucursal** pertenece a una franquicia y tiene muchos **productos**.
- Un **producto** pertenece a una sucursal y tiene nombre y stock (`>= 0`).

## Stack

| Componente | Versión / tecnología |
|------------|----------------------|
| Lenguaje | Java 17+ (probado con JDK 21) |
| Framework | Spring Boot 4.2.0 (Spring Web MVC) |
| Persistencia | Spring Data JPA / Hibernate |
| Validación | Jakarta Bean Validation |
| Base de datos (runtime) | MySQL 8 |
| Base de datos (tests) | H2 en memoria |
| Build | Maven Wrapper (Maven 3.9.9) |

## Requisitos previos

- **JDK 21** (`java -version`). El proyecto apunta a Java 17, por lo que 17 o 21 funcionan.
- **Docker** (recomendado para levantar MySQL) o una instancia de **MySQL 8** local.
- **Docker Compose v2** (plugin `docker compose`) para la opción con Compose.
- No necesitas Maven instalado: se usa el wrapper `./mvnw`.

## Estructura del proyecto

```
miapi/
├── pom.xml
├── mvnw / mvnw.cmd
├── .mvn/wrapper/maven-wrapper.properties
├── docker-compose.yml                 # MySQL + aplicación
├── Dockerfile                         # imagen multi-stage de la app
├── .env.example                       # plantilla de variables para Compose
├── .dockerignore
└── src/
    ├── main/
    │   ├── java/com/nequi/miapi/
    │   │   ├── MiapiApplication.java
    │   │   ├── common/ApiExceptionHandler.java
    │   │   └── franchise/
    │   │       ├── Franchise.java            Branch.java            Product.java
    │   │       ├── FranchiseController.java  BranchController.java  ProductController.java
    │   │       ├── FranchiseService.java     BranchService.java     ProductService.java
    │   │       ├── *Repository.java          *Request.java          *Response.java
    │   │       └── *NotFoundException.java   DuplicateFranchiseNameException.java
    │   └── resources/application.properties     # MySQL (runtime)
    └── test/
        ├── java/com/nequi/miapi/...             # pruebas MockMvc
        └── resources/application.properties     # H2 (tests)
```

## Configuración

La aplicación toma la conexión a MySQL desde variables de entorno (con valores por defecto):

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `DB_HOST` | Host de MySQL | `localhost` |
| `DB_PORT` | Puerto de MySQL | `3306` |
| `DB_NAME` | Nombre de la base de datos | `miapi` |
| `DB_USER` | Usuario | `root` |
| `DB_PASSWORD` | Contraseña | _(vacía)_ |
| `SERVER_PORT` | Puerto del servidor HTTP | `8080` |

El esquema se crea/actualiza automáticamente (`spring.jpa.hibernate.ddl-auto=update`).

---

## Ejecución local

Elige una de las dos opciones: **Compose** (todo en Docker) o **paso a paso** (MySQL en Docker + app local).

### Opción A — Docker Compose (recomendado)

Levanta MySQL y la aplicación con un solo comando. Requiere el plugin Compose v2 (`docker compose version`).

1. Crea tu archivo `.env` a partir de la plantilla (ajusta puertos y contraseña si lo necesitas):

```bash
cp .env.example .env
```

2. Construye y levanta los servicios:

```bash
docker compose up --build
```

La API quedará disponible en `http://localhost:<SERVER_PORT>` (por defecto `8080`).
El contenedor de la aplicación espera a que MySQL esté saludable antes de arrancar.

Comandos frecuentes:

```bash
docker compose up -d              # iniciar en segundo plano
docker compose logs -f app        # seguir los logs de la app
docker compose down               # detener y eliminar contenedores
docker compose down -v            # además elimina el volumen de datos de MySQL
docker compose up -d mysql        # levantar solo MySQL
```

Variables leídas desde `.env`:

| Variable | Uso | Default |
|----------|-----|---------|
| `DB_PASSWORD` | Contraseña root de MySQL y de la app | `root` |
| `DB_NAME` | Nombre de la base de datos | `miapi` |
| `DB_PORT` | Puerto del host para MySQL | `3306` |
| `SERVER_PORT` | Puerto del host para la app | `8080` |

> Si `8080` está ocupado (p. ej. por otro servicio), define `SERVER_PORT=8081` en `.env`.
> Si `3306` está ocupado, define `DB_PORT=3307` en `.env`.

### Opción B — Paso a paso (MySQL con Docker + app local)

#### 1. Levantar MySQL con Docker

Si tienes el puerto `3306` libre:

```bash
docker run -d --name miapi-mysql \
  -e MYSQL_ALLOW_EMPTY_PASSWORD=yes \
  -e MYSQL_DATABASE=miapi \
  -p 3306:3306 \
  mysql:8.4
```

Si `3306` está ocupado, publica en otro puerto (por ejemplo `3307`) y usa `DB_PORT`:

```bash
docker run -d --name miapi-mysql \
  -e MYSQL_ALLOW_EMPTY_PASSWORD=yes \
  -e MYSQL_DATABASE=miapi \
  -p 3307:3306 \
  mysql:8.4
```

Espera unos segundos a que MySQL termine de inicializar (`docker logs -f miapi-mysql`).

#### 2. Ejecutar la aplicación

```bash
# Contra MySQL en localhost:3306 (valores por defecto)
./mvnw spring-boot:run
```

Si usaste el puerto `3307` o credenciales distintas:

```bash
DB_PORT=3307 DB_NAME=miapi DB_USER=root DB_PASSWORD= ./mvnw spring-boot:run
```

Si el puerto `8080` está ocupado, cambia el puerto del servidor:

```bash
SERVER_PORT=8081 ./mvnw spring-boot:run
```

La API quedará disponible en `http://localhost:<SERVER_PORT>` (por defecto `8080`).

### Opción rápida sin MySQL (H2 en memoria)

Para probar sin base de datos, ejecuta con el classpath de test (H2) y overrides de datasource:

```bash
SPRING_DATASOURCE_URL='jdbc:h2:mem:miapi;DB_CLOSE_DELAY=-1' \
SPRING_DATASOURCE_DRIVER_CLASS_NAME='org.h2.Driver' \
SPRING_DATASOURCE_USERNAME='sa' \
SPRING_DATASOURCE_PASSWORD='' \
SPRING_JPA_HIBERNATE_DDL_AUTO='create-drop' \
SERVER_PORT=8081 \
./mvnw spring-boot:test-run
```

> H2 está en `scope: test`, por eso se usa `spring-boot:test-run` y no `spring-boot:run`.

### Empaquetar y ejecutar el JAR

```bash
./mvnw clean package
java -jar target/miapi-0.0.1-SNAPSHOT.jar
```

---

## Pruebas

Las pruebas usan H2 en memoria; **no requieren MySQL**:

```bash
./mvnw test      # ejecuta las pruebas
./mvnw verify    # compila, ejecuta pruebas y verifica el build
```

Cobertura funcional actual (29 pruebas): creación/renombrado de franquicias y sucursales,
CRUD de productos, actualización de stock, consulta de top-stock por sucursal y validaciones
(400/404/409).

---

## API Reference

- **Base URL:** `http://localhost:<SERVER_PORT>`
- **Formato:** JSON (`Content-Type: application/json`)
- **Errores:** `application/problem+json` (`ProblemDetail`)

### Resumen de endpoints

| Método | Ruta | Descripción | Éxito |
|--------|------|-------------|-------|
| `POST` | `/api/franchises` | Crear franquicia | `201` |
| `PATCH` | `/api/franchises/{franchiseId}` | Renombrar franquicia | `200` |
| `POST` | `/api/franchises/{franchiseId}/branches` | Agregar sucursal | `201` |
| `PATCH` | `/api/branches/{branchId}` | Renombrar sucursal | `200` |
| `POST` | `/api/branches/{branchId}/products` | Agregar producto | `201` |
| `PATCH` | `/api/products/{productId}` | Renombrar producto | `200` |
| `PATCH` | `/api/products/{productId}/stock` | Modificar stock | `200` |
| `DELETE` | `/api/products/{productId}` | Eliminar producto | `204` |
| `GET` | `/api/franchises/{franchiseId}/top-stock-products` | Producto con más stock por sucursal | `200` |

### 1. Crear franquicia

```bash
curl -i -X POST http://localhost:8080/api/franchises \
  -H 'Content-Type: application/json' \
  -d '{"name":"Nequi"}'
```

```json
{ "id": 1, "name": "Nequi" }
```

### 2. Renombrar franquicia

```bash
curl -i -X PATCH http://localhost:8080/api/franchises/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Nequi Colombia"}'
```

```json
{ "id": 1, "name": "Nequi Colombia" }
```

### 3. Agregar sucursal a una franquicia

```bash
curl -i -X POST http://localhost:8080/api/franchises/1/branches \
  -H 'Content-Type: application/json' \
  -d '{"name":"Sucursal Centro"}'
```

```json
{ "id": 1, "name": "Sucursal Centro", "franchiseId": 1 }
```

### 4. Renombrar sucursal

```bash
curl -i -X PATCH http://localhost:8080/api/branches/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Sucursal Norte"}'
```

```json
{ "id": 1, "name": "Sucursal Norte", "franchiseId": 1 }
```

### 5. Agregar producto a una sucursal

```bash
curl -i -X POST http://localhost:8080/api/branches/1/products \
  -H 'Content-Type: application/json' \
  -d '{"name":"Cafe","stock":25}'
```

```json
{ "id": 1, "name": "Cafe", "stock": 25, "branchId": 1 }
```

### 6. Renombrar producto

```bash
curl -i -X PATCH http://localhost:8080/api/products/1 \
  -H 'Content-Type: application/json' \
  -d '{"name":"Cafe Molido"}'
```

```json
{ "id": 1, "name": "Cafe Molido", "stock": 25, "branchId": 1 }
```

### 7. Modificar stock de un producto

```bash
curl -i -X PATCH http://localhost:8080/api/products/1/stock \
  -H 'Content-Type: application/json' \
  -d '{"stock":40}'
```

```json
{ "id": 1, "name": "Cafe Molido", "stock": 40, "branchId": 1 }
```

### 8. Eliminar producto

```bash
curl -i -X DELETE http://localhost:8080/api/products/1
```

Responde `204 No Content` si el producto existía.

### 9. Producto con más stock por sucursal (de una franquicia)

```bash
curl -i http://localhost:8080/api/franchises/1/top-stock-products
```

```json
[
  { "branchId": 1, "branchName": "Sucursal Norte", "productId": 1, "productName": "Cafe Molido", "stock": 40 },
  { "branchId": 2, "branchName": "Sucursal Sur", "productId": 5, "productName": "Te", "stock": 12 }
]
```

- Devuelve una entrada por sucursal **con productos**; las sucursales sin productos se omiten.
- Ante empate de stock se elige el producto de **menor id**.

### Formato de error

Los errores usan `ProblemDetail` con un campo adicional `code`:

```json
{
  "type": "about:blank",
  "title": "Franchise not found",
  "status": 404,
  "detail": "Franchise with id 999 was not found",
  "code": "FRANCHISE_NOT_FOUND"
}
```

| Código | HTTP | Significado |
|--------|------|-------------|
| `FRANCHISE_DUPLICATE_NAME` | `409` | Ya existe una franquicia con ese nombre |
| `FRANCHISE_NOT_FOUND` | `404` | La franquicia indicada no existe |
| `BRANCH_NOT_FOUND` | `404` | La sucursal indicada no existe |
| `PRODUCT_NOT_FOUND` | `404` | El producto indicado no existe |

Las validaciones de entrada (nombre vacío, stock negativo, campos faltantes) responden `400 Bad Request`.

---

## Comandos útiles

```bash
./mvnw clean compile        # compilar
./mvnw test                 # pruebas (H2)
./mvnw clean verify         # build completo + pruebas
./mvnw spring-boot:run      # ejecutar (MySQL)
./mvnw clean package        # generar JAR en target/
```

## Solución de problemas

- **`Port 8080 was already in use`**: inicia con otro puerto, p. ej. `SERVER_PORT=8081 ./mvnw spring-boot:run`.
- **`Communications link failure` / `Connection refused`**: verifica que el contenedor/MySQL esté arriba y que `DB_PORT`, `DB_USER` y `DB_PASSWORD` coincidan.
- **`./mvnw: Permission denied`**: ejecuta `chmod +x mvnw`.
- **IntelliJ importa con error de Guice (`ArtifactHandlerManager`)**: el proyecto fija Maven **3.9.9** en el wrapper porque IntelliJ 2025.2 no soporta Maven 3.10.x. En `Settings → Build Tools → Maven` usa *Use Maven wrapper* o *Bundled (Maven 3)*, y *JDK for importer* = 21.
- **`docker: unknown command: docker compose`**: falta el plugin **Compose v2**. Instálalo (Docker Desktop lo incluye) o instala `docker-compose-plugin`; verifica con `docker compose version`.
- **Compose: `port is already allocated`** (en `3306` u `8080`): cambia `DB_PORT` / `SERVER_PORT` en `.env`, o libera el puerto ocupado.
- **Docker: el contenedor no inicia por nombre duplicado**: usa otro `--name` o elimina el anterior con `docker rm -f miapi-mysql`.

## Limpieza

```bash
# detener la app (si corre en segundo plano)
lsof -ti tcp:8080 | xargs kill 2>/dev/null || true

# si usaste Docker Compose: detener y borrar datos
docker compose down -v

# si usaste la opción paso a paso: eliminar la base de datos de prueba
docker rm -f miapi-mysql
```
