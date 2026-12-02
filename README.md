# food-court-service

Microservicio de la **plazoleta de comidas**: restaurantes, platos y pedidos. Es el que habla con los otros tres servicios. Base de datos **MySQL** (`foodcourt`).

```
cliente / empleado / propietario / admin --(HTTP + JWT)--> food-court-service --> MySQL (foodcourt)
                                                               |-- users-service        (¿es propietario?, celular del cliente)
                                                               |-- traceability-service (historial y eficiencia)
                                                               '-- messaging-service    (SMS con el PIN)
```

Arquitectura hexagonal (`domain` / `application` / `infrastructure`), Spring Boot 3.5, Java 17, Gradle, Spring Security (JWT), OpenFeign, Swagger. Puerto **8082**.

## Endpoints

| Método | Ruta | Quién | Para qué |
|---|---|---|---|
| `POST` | `/api/v1/restaurants` | `ADMIN` | Crear un restaurante (comprueba en `users-service` que el dueño sea propietario). |
| `GET` | `/api/v1/restaurants?page&size` | `CLIENT` | Listar restaurantes en orden alfabético, paginado (nombre y logo). |
| `POST` | `/api/v1/restaurants/{restaurantId}/employees` | `OWNER` dueño | Vincular un empleado ya creado a su restaurante. |
| `GET` | `/api/v1/restaurants/{restaurantId}/efficiency` | `OWNER` dueño | Tiempo de cada pedido entregado y ranking del tiempo medio por empleado (lo calcula `traceability-service`). |
| `POST` | `/api/v1/dishes` | `OWNER` dueño | Crear un plato (nace activo). |
| `PATCH` | `/api/v1/dishes/{id}` | `OWNER` dueño | Cambiar solo el precio y la descripción. |
| `PATCH` | `/api/v1/dishes/{id}/status` | `OWNER` dueño | Activar o desactivar un plato. |
| `GET` | `/api/v1/restaurants/{restaurantId}/dishes?categoryId&page&size` | `CLIENT` | Listar los platos **activos**, paginado y filtrable por categoría. |
| `POST` | `/api/v1/orders` | `CLIENT` | Hacer un pedido de un solo restaurante; nace `PENDING`. |
| `GET` | `/api/v1/orders?status&page&size` | `EMPLOYEE` | Listar los pedidos de **su** restaurante por estado. |
| `PATCH` | `/api/v1/orders/{orderId}/assign` | `EMPLOYEE` | Asignarse el pedido: `PENDING` → `IN_PREPARATION`. |
| `PATCH` | `/api/v1/orders/{orderId}/ready` | `EMPLOYEE` asignado | Marcarlo listo: genera el PIN de 6 dígitos y se lo manda al cliente por SMS. `IN_PREPARATION` → `READY`. |
| `PATCH` | `/api/v1/orders/{orderId}/deliver` | `EMPLOYEE` asignado | Entregarlo con el PIN (`{"pin":"123456"}`): `READY` → `DELIVERED`. |
| `PATCH` | `/api/v1/orders/{orderId}/cancel` | `CLIENT` dueño del pedido | Cancelarlo, solo si sigue `PENDING`. |

Los errores comunes son `400` datos inválidos, `401` sin token, `403` sin permiso, `404` no existe, `409` conflicto de estado y `503` un servicio vecino no responde.

Reglas que conviene conocer:

- Un cliente **no puede tener dos pedidos activos** (`PENDING`, `IN_PREPARATION` o `READY`).
- El PIN **nunca** aparece en una respuesta. Con 5 fallos el pedido queda bloqueado (`423`); un PIN mal formado da `400` y no gasta intento.
- Cada cambio de estado se registra en `traceability-service`. Si trazabilidad (o el SMS) falla, el cambio **se deshace** y la respuesta es `503` / `422`: no queda un pedido a medias.
- Los pedidos usan bloqueo optimista (`@Version`): dos empleados que intenten asignarse el mismo pedido a la vez, uno recibe `409`.

Swagger: `http://localhost:8082/swagger-ui/index.html`

## Variables de entorno

Ninguna se guarda en el repositorio: se ponen en tu terminal o en la configuración de ejecución de IntelliJ.

| Variable | Obligatoria | Para qué |
|---|---|---|
| `JWT_SECRET` | Sí | Mismo secreto (Base64) que usan los otros tres servicios para firmar y validar el token. |
| `DB_USERNAME` | Sí | Usuario de MySQL. |
| `DB_PASSWORD` | Sí | Clave de MySQL. |

Si olvidas `DB_USERNAME` o `DB_PASSWORD`, el servicio no arranca y el error de MySQL muestra el nombre sin resolver, por ejemplo `Access denied for user '${DB_USERNAME}'`.

Las direcciones de los otros servicios están en `src/main/resources/application.yml` (`users-service.url` = `http://localhost:8081`, `messaging-service.url` = `http://localhost:8083`, `traceability-service.url` = `http://localhost:8084`). El token del usuario se reenvía en cada llamada.

## Cómo correrlo

1. Necesitas **JDK 17** y **Docker** (o un MySQL 8 propio). Si ya levantaste MySQL para `users-service`, usa ese mismo: la base `foodcourt` se crea sola al arrancar.
   ```
   docker run -d --name mysql-users -e MYSQL_ROOT_PASSWORD=<tu clave> -p 3306:3306 mysql:8.4
   ```
2. Levanta antes `users-service` (8081), `traceability-service` (8084) y `messaging-service` (8083); este servicio llama a los tres.
3. Pon las variables de la tabla de arriba y arranca:
   ```
   .\gradlew bootRun
   ```

## Pruebas

```
.\gradlew clean test jacocoTestReport
```

El informe de cobertura queda en `build/reports/jacoco/test/html/index.html`. Las pruebas son unitarias (JUnit 5 y Mockito): no necesitan MySQL ni los otros servicios.
