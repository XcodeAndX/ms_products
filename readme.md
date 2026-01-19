# ms-products

Microservicio de **Productos**. Provee un CRUD básico para productos y protege los endpoints mediante **API Key**. Forma parte de una arquitectura de microservicios y está pensado para integrarse con **ms-inventory**.

---

## Descripción

Este servicio gestiona el recurso **Product**, compuesto por los siguientes campos:

* `id` (UUID)
* `name` (String)
* `price` (BigDecimal)

El esquema de base de datos se gestiona automáticamente mediante **Hibernate** (`ddl-auto`).

---

## Stack tecnológico

* Java 17+
* Spring Boot
* Spring Web
* Spring Data JPA (Hibernate)
* Spring Security (API Key)
* PostgreSQL
* Maven

---

## Seguridad (API Key)

Todos los endpoints requieren autenticación mediante un header configurable.

Configuración:

* `API_KEY_HEADER` (ejemplo: `X-API-KEY`)
* `API_KEY_VALUE` (ejemplo: `product-secret-key`)

Ejemplo de uso:

```bash
curl http://localhost:8081/products \
  -H "X-API-KEY: product-secret-key"
```

Comportamiento esperado:

* Sin header: `401 Unauthorized`
* Header inválido: `401 Unauthorized`
* Header válido: `200 OK`

---

## Configuración

### Base de datos

Variables de entorno requeridas:

* `DB_URL`
  Ejemplo: `jdbc:postgresql://localhost:5432/products_db`
* `DB_USER`
  Ejemplo: `product_user`
* `DB_PASS`
  Ejemplo: `product_pass`

Configuración JPA relevante:

```properties
spring.jpa.hibernate.ddl-auto=update
```

---

## Ejecución local (sin Docker)

1. Asegurar una instancia de PostgreSQL activa.
2. Definir variables de entorno (PowerShell):

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/products_db"
$env:DB_USER="product_user"
$env:DB_PASS="product_pass"
$env:API_KEY_HEADER="X-API-KEY"
$env:API_KEY_VALUE="product-secret-key"
```

3. Ejecutar el servicio:

```bash
mvn clean test
mvn spring-boot:run
```

---

## Ejecución con Docker Compose

Si el proyecto incluye un `docker-compose.yml`:

```bash
docker compose up --build
```

El servicio quedará disponible en:

```
http://localhost:8081
```

---

## Endpoints

Los endpoints expuestos siguen el estándar **JSON:API**.

* `POST /products`
* `GET /products/{id}`
* `GET /products?page=0&size=10`
* `PUT /products/{id}`
* `DELETE /products/{id}`

---

## Tests

Ejecutar la suite de pruebas:

```bash
mvn test
```

Incluye:

* Pruebas unitarias del service
* Validación de errores (producto no encontrado, etc.)

---

## Notas técnicas


* El mensaje de log *"Using generated security password"* puede aparecer por auto-configuración de Spring Security, pero no afecta el funcionamiento mientras la validación por API Key esté activa.
* Diseñado con foco en simplicidad, claridad y evaluación técnica.

---

## Relación con otros servicios

Este microservicio es consumido por:

* **ms-inventory**, que consulta productos vía HTTP usando API Key.
