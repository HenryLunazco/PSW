# Fase 2 — Microservicio de Pagos TechTrend

## ¿Qué se pedía?

Migrar el microservicio de Pagos de una implementación básica (Map en memoria, sin base de datos, sin validación de token) a una integración real con:

- Base de datos H2
- Pruebas de integración con `@SpringBootTest`
- Integración simulada con Auth (token)
- Integración simulada con Carrito (HTTP)
- Manejo de errores con formato estándar

---

## Arquitectura del sistema

```
Auth (:8080)     Catalogo (:8081)     Carrito (:8082)
     |                                      |
     |         Pagos (:8083)                |
     |         ┌─────────────┐             |
     └────────►│ Valida token│◄────────────┘
               │ Llama carrito│
               │ Guarda en H2 │
               └─────────────┘
```

---

## Archivos nuevos y qué hace cada uno

### Base de datos

**`Payment.java`** — antes era un objeto simple, ahora es una entidad JPA con `@Entity`.
Esto le dice a Spring que esta clase representa una tabla en la base de datos.
```
Payment → tabla "payments" en H2
```

**`PaymentRepository.java`** (en paquete `repository`) — antes era un Map en memoria.
Ahora extiende `JpaRepository` y Spring genera automáticamente todas las consultas SQL.
```java
// Ya no necesitas escribir SQL, Spring lo hace solo
findById(id)
findByUserId(userId)
findByTransactionCode(code)
```

**`application.yaml`** — configura H2 como base de datos en memoria.
```yaml
server:
  port: 8083          # Pagos corre en este puerto
services:
  auth.url: :8080     # Donde está Auth
  carrito.url: :8082  # Donde está Carrito
```

---

### Integración con Auth (simulada por contrato)

**`FakeAuthController.java`** — simula el microservicio de Auth dentro del mismo proyecto.
Expone el mismo endpoint que Auth real: `POST /api/auth/login`.

```
Petición:  { "email": "integracion@techtrend.com", "password": "Password123!" }
Respuesta: { "token": "eyJ..." }
```

Cuando Auth real esté disponible en `:8080`, este fake ya no se necesita.
El contrato es idéntico, así que el resto del código no cambia.

**`PaymentController.java`** — lee el header `Authorization: Bearer <token>` en cada request protegido.
- Si no existe el header → responde 401
- Si existe → extrae el token y continúa

---

### Integración con Carrito (simulada por HTTP)

**`FakeCartController.java`** — simula el microservicio de Carrito dentro del mismo proyecto.
Expone: `GET /api/carrito/{usuarioId}/resumen-pago`

Comportamiento simulado:
| userId termina en | Respuesta |
|---|---|
| `0000` | 404 — carrito no existe |
| `1111` | 422 — carrito vacío |
| cualquier otro | 200 — `totalAmount: 4500.00` |

Cuando Carrito real esté en `:8082`, solo se cambia la URL en `application.yaml`.

**`CartClient.java`** — es quien hace la llamada HTTP real al Carrito usando `RestTemplate`.
Envía el token en el header, recibe el resumen y traduce los errores:
```
404 del carrito → CartNotFoundException
422 del carrito → CartEmptyException
```

**`CartSummaryResponse.java`** — DTO que representa la respuesta del Carrito.
Contiene solo `items` (sin `totalAmount`). Carrito NO calcula el total.

**`CartItemResponse.java`** — representa cada ítem dentro del resumen del carrito.
Contiene `productoId`, `cantidad`, `precioUnitario` (sin `subtotal`).

---

### Flujo completo de un pago

**`PaymentServiceImpl.java`** — orquesta todo el flujo:

```
1. Recibe PaymentRequest + token
2. Valida que el token no esté vacío → si falta, lanza 401
3. Llama a CartClient → GET /api/carrito/{userId}/resumen-pago
   ├── 404 → CartNotFoundException
   └── 422 → CartEmptyException
4. Itera los items del carrito
5. Calcula totalAmount: suma de (cantidad * precioUnitario) para cada item
6. Valida que el monto sea mayor a 0 → si no, lanza 400
7. Crea el Payment con status APROBADO
8. Lo guarda en H2
9. Retorna el Payment guardado
```

**`PaymentRequest.java`** — DTO que recibe el controller. Ya no usa `@RequestParam`, ahora usa `@RequestBody`:
```json
{
  "userId": "uuid",
  "cartId": "uuid",
  "paymentMethod": "YAPE"
}
```
El `totalAmount` NO viene del cliente ni del carrito. Pagos lo calcula internamente a partir de los items.

---

### Manejo de errores

**`GlobalExceptionHandler.java`** — captura todas las excepciones y las convierte en respuestas HTTP con formato estándar:

```json
{
  "status": 401,
  "message": "No autenticado o token invalido",
  "timestamp": "2026-04-15T10:00:00Z"
}
```

| Excepción | Código HTTP |
|---|---|
| `UnauthorizedException` | 401 |
| `CartNotFoundException` | 404 |
| `CartEmptyException` | 422 |
| `IllegalArgumentException` | 400 |

**`ErrorResponse.java`** — el objeto que se serializa como JSON en los errores.

Las excepciones de dominio (`UnauthorizedException`, `CartNotFoundException`, `CartEmptyException`) son clases simples que extienden `RuntimeException`.

---

### Pruebas

**`PaymentIntegrationTest.java`** — prueba con `@SpringBootTest` que levanta el contexto completo de Spring con H2 real:
- Inserta un Payment en H2
- Lo consulta con `findById`
- Valida que los datos se guardaron correctamente

**`PaymentServiceTest.java`** — prueba unitaria con Mockito que cubre todos los escenarios:
- Pago exitoso → retorna Payment APROBADO
- Token nulo o vacío → 401
- Carrito no existe → 404
- Carrito vacío → 422
- Monto negativo, cero o nulo → 400
- CRUD completo (save, findById, findByUserId, etc.)

**`application-test.properties`** — configuración de H2 para los tests, separada de producción.

---

### Documentación y colección

**`SwaggerConfig.java`** — configura la documentación automática de la API.
Disponible en: `http://localhost:8083/swagger-ui.html`

**`postman/TechTrend_Pagos.postman_collection.json`** — colección lista para importar en Postman con todos los casos:
- Happy Path (pago exitoso)
- Sad Path (sin token, carrito no existe, carrito vacío)
- Edge Cases (campos null)

**`AppConfig.java`** — registra el bean `RestTemplate` que usa `CartClient` para hacer llamadas HTTP.

---

## Cómo probar

```bash
# 1. Correr todos los tests
./mvnw test

# 2. Levantar la app
./mvnw spring-boot:run
```

Luego abrir:
- Swagger: `http://localhost:8083/swagger-ui.html`
- H2 Console: `http://localhost:8083/h2-console` (JDBC URL: `jdbc:h2:mem:pagosdb`, user: `sa`)
- Postman: importar `postman/TechTrend_Pagos.postman_collection.json`
