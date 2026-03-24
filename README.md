# 💳 Microservicio de Pagos — TechTrend

Este microservicio es el encargado de procesar y gestionar todas las transacciones de pago para la plataforma de e-commerce **TechTrend**, asegurando que los pedidos se validen correctamente mediante la integración de pruebas unitarias robustas.

## 🚀 Instrucciones de Ejecución

### Requisitos Previos
*   **Java 17** o superior.
*   **Maven 3.6+** para la gestión de dependencias.
*   **Postgresql** (instancia local o en la nube) — El proyecto usa UUID para los identificadores.

### Construir y Ejecutar
1.  Clonar el repositorio:
    ```bash
    git clone https://github.com/HilaryVivanco/TechTrend_Pagos.git
    cd TechTrend_Pagos
    ```
2.  Compilar el proyecto:
    ```bash
    mvn clean install
    ```
3.  Ejecutar el microservicio:
    ```bash
    mvn spring-boot:run
    ```

### Ejecutar Pruebas Unitarias
Para validar los 4 escenarios de la planificación:
```bash
mvn test
```

## 📚 Documentación de API (Swagger)
Una vez iniciada la aplicación, puedes probar los endpoints interactivos en:
`http://localhost:8080/swagger-ui/index.html`

## 🛠️ Tecnologías Aplicadas
*   **Core:** Spring Boot 3.4.0 (Spring Web, SpringDoc OpenAPI).
*   **Datos:** Postgres, UUID para IDs, BigDecimal para importes financieros.
*   **Gestión:** Lombok para código limpio.
*   **Pruebas:** JUnit 5, Mockito y Spring Boot Test.

## 📐 Estructura de Endpoints
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `POST` | `/payments/process` | Lógica principal de procesamiento de pagos. |
| `GET` | `/payments` | Listar todas las transacciones. |
| `GET` | `/payments/{id}` | Obtener detalle de un pago por UUID. |
| `POST` | `/payments` | Crear un registro de pago manualmente. |
| `DELETE` | `/payments/{id}` | Eliminar registro de pago. |

## 👥 Equipo de Desarrollo
| # | Integrante | Rol |
| :--- | :--- | :--- |
| 1 | VIVANCO RAMOS, Hilary Bridget | Líder / Developer |
| 2 | CHACON APARCANA, Angie Derlyn | Developer |
| 3 | HILARES ARDILES, Juan Jose | Developer |
| 4 | LUNAZCO CONDORAY, Henry Alex | Developer |

---

*Proyecto desarrollado para el Desafío de Código de Calidad — Quality Quest 2026*
