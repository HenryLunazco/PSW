# 💳 Microservicio de Pagos — TechTrend

> **Quality Quest | Fase 2 — API Integration & Validation**
> Proyecto de E-Commerce | Plataforma TechTrend

Este microservicio gestiona y procesa todas las transacciones de pago de TechTrend. En la **Fase 2** migramos de una implementación con Mocks en memoria a una integración real con base de datos H2, pruebas de integración con `@SpringBootTest`, y conexión simulada por contrato con los microservicios de Autenticación y Carrito.

---

## 🏗️ Arquitectura del Sistema

```
Auth (:8080)          Catálogo (:8081)         Carrito (:8082)
     |                                               |
     |              Pagos (:8083)                    |
     |              ┌──────────────────┐             |
     └─────────────►│ Valida token JWT │◄────────────┘
                    │ Llama a Carrito  │
                    │ Persiste en H2   │
                    └──────────────────┘
```

En Fase 2, mientras los otros equipos terminan su implementación, Pagos usa:
- **`FakeAuthController`** — simula Auth en el mismo contexto Spring
- **`FakeCartController`** — simula Carrito en el mismo contexto Spring

Al conectar con los servicios reales, solo se cambia la URL en `application.yaml`.

---

## 🤝 Contrato API

### Auth (Luis Fernando) → Pagos (Hilary)
| Acuerdo | Detalle |
|---|---|
| Token en header | `Authorization: Bearer <token>` |
| Token inválido/ausente | HTTP `401 Unauthorized` |

### Carrito (Oscar) → Pagos (Hilary)
| Acuerdo | Detalle |
|---|---|
| Endpoint | `GET /api/carrito/{userId}/resumen-pago` |
| Respuesta exitosa | `{ "totalAmount": 4500.00 }` |
| Carrito no existe | HTTP `404 Not Found` |
| Carrito vacío | HTTP `422 Unprocessable Entity` |

---

## 🚀 Instrucciones de Ejecución

### Requisitos Previos
- **Java 17** o superior
- **Maven 3.6+**

### Clonar y Ejecutar
```bash
# 1. Clonar el repositorio
git clone https://github.com/HilaryVivanco/TechTrend_Pagos.git
cd TechTrend_Pagos

# 2. Ejecutar los tests (H2 automático)
mvn test

# 3. Levantar la aplicación
mvn spring-boot:run
```

### URLs disponibles al levantar
| Recurso | URL |
|---|---|
| API Principal | `http://localhost:8083` |
| Swagger UI | `http://localhost:8083/swagger-ui.html` |
| H2 Console | `http://localhost:8083/h2-console` |

> H2 Console: JDBC URL `jdbc:h2:mem:pagosdb`, usuario `sa`, sin contraseña.

---

## 📐 Endpoints REST

| Método | Endpoint | Auth | Descripción |
|---|---|---|---|
| `POST` | `/payments/process` | ✅ Bearer Token | Procesa un pago completo |
| `GET` | `/payments` | ❌ | Listar todas las transacciones |
| `GET` | `/payments/{id}` | ❌ | Obtener pago por UUID |
| `DELETE` | `/payments/{id}` | ❌ | Eliminar registro de pago |
| `POST` | `/api/auth/login` | ❌ | Login simulado (Fake Auth) |
| `GET` | `/api/carrito/{userId}/resumen-pago` | ✅ | Resumen de carrito (Fake Cart) |

### Ejemplo — Procesar Pago
```json
POST /payments/process
Authorization: Bearer <token>

{
  "userId": "550e8400-e29b-41d4-a716-446655440099",
  "cartId": "550e8400-e29b-41d4-a716-446655440088",
  "paymentMethod": "YAPE"
}
```

### Formato de Error
```json
{
  "status": 401,
  "message": "No autenticado o token invalido",
  "timestamp": "2026-04-16T10:00:00Z"
}
```

---

## 🧪 Pruebas

### Pruebas de Integración con H2 (`@SpringBootTest`)

Ubicación: `src/test/java/.../integration/PaymentIntegrationTest.java`

| # | Test | Qué valida |
|---|---|---|
| 1 | `should_saveAndFindPayment_inH2` | Ciclo completo: guardar y recuperar por ID |
| 2 | `should_findPayments_byUserId` | Búsqueda de pagos por usuario |
| 3 | `should_findPayment_byTransactionCode` | Búsqueda por código de transacción |
| 4 | `should_returnEmpty_when_idNotFound` | ID inexistente devuelve `Optional.empty()` |

### Ejecutar todos los tests
```bash
mvn test
# Resultado esperado:
# Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
# BUILD SUCCESS
```

---

## 📬 Colección Postman

Archivo: `postman/TechTrend_Pagos.postman_collection.json`

| Carpeta | Escenarios |
|---|---|
| 🟢 Happy Path | Login + pago exitoso (200/201) |
| 🔴 Sad Path | Sin token (401), carrito no existe (404), carrito vacío (422) |
| 🟡 Edge Cases | Campos nulos (400) |

---

## 🛠️ Tecnologías

| Categoría | Tecnología |
|---|---|
| Framework | Spring Boot 3.4.0 |
| Base de datos (runtime) | H2 en memoria |
| ORM | Hibernate / Spring Data JPA |
| Pruebas unitarias | JUnit 5 + Mockito |
| Pruebas integración | Spring Boot Test (`@SpringBootTest`) |
| Cobertura | JaCoCo 0.8.11 |
| Documentación | SpringDoc OpenAPI (Swagger) |
| Utilidades | Lombok |

---

## 👥 Equipo de Desarrollo

| # | Integrante | Rol |
|---|---|---|
| 1 | VIVANCO RAMOS, Hilary Bridget | Líder / Contrato API / Endpoints |
| 2 | CHACON APARCANA, Angie Derlyn | Pruebas de Integración H2 |
| 3 | HILARES ARDILES, Juan Jose | Demostración Postman |
| 4 | LUNAZCO CONDORAY, Henry Alex | Ejecución mvn test / Persistencia |

---

*Proyecto desarrollado para el Desafío de Código de Calidad — Quality Quest 2026*
*TechTrend E-Commerce | Microservicio de Pagos — Fase 2*
