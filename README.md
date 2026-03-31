# Calidad de Código y Refactorización con JaCoCo

> **S06 | EE1 — Reto de Mejora de Calidad de Código**

> **Curso:** Pruebas de Software (PSW) — Valle Grande

---

## 📁 Estructura del Proyecto

```
src/
├── main/java/vallegrande/edu/pe/
│   ├── Main.java                          # Clase principal de demostración
│   ├── enums/
│   │   └── TipoCliente.java               # Enum refactorizado para tipos de cliente
│   └── service/
│       └── PedidoService.java             # Servicio principal (refactorizado)
└── test/java/service/
    └── PedidoServiceTest.java             # Suite de 9 pruebas unitarias
```

---

## 🔍 Análisis Crítico

### ❓ ¿Qué problemas tenía el código original?

El código original presentaba los siguientes problemas de calidad:

1. **Cadenas de texto mágicas ("magic strings"):** El tipo de cliente se comparaba con literales como `"VIP"` y `"REGULAR"` usando `String.equals()`. Esto es propenso a errores tipográficos en tiempo de desarrollo y no permite que el compilador detecte valores inválidos.

2. **Números mágicos ("magic numbers"):** Los valores `0.2`, `0.1`, `500` y `20` estaban hardcodeados dentro de la lógica del servicio, sin explicar su propósito. Cualquier cambio requería buscar y modificar el número directamente en el código.

3. **Falta total de validación de entradas:** El método aceptaba cualquier valor sin restricciones:
   - Un precio negativo producía un total negativo (sin error).
   - Una cantidad negativa era procesada sin avisar.
   - Un `null` en el tipo de cliente causaba un `NullPointerException` no controlado.

4. **Método extenso con múltiples responsabilidades:** Todo el cálculo ocurría en un solo método (`calcularTotal`), mezclando la lógica de descuentos por cliente y el descuento adicional por umbrales, dificultando leer y entender la "receta" del cálculo.

5. **Acoplamiento de datos y lógica:** El porcentaje de descuento de cada tipo de cliente estaba disperso en el `if-else` del servicio, en lugar de estar asociado al tipo en sí.

**Código original problemático:**
```java
// ❌ Antes: magic strings, magic numbers, sin validación, sin separación
public double calcularTotal(double precio, int cantidad, String tipoCliente) {
    double total = precio * cantidad;
    if (tipoCliente.equals("VIP")) {           // magic string, riesgo de NPE
        total = total - (total * 0.2);         // magic number
    } else if (tipoCliente.equals("REGULAR")) {
        total = total - (total * 0.1);         // magic number
    }
    if (total > 500) {                         // magic number
        total = total - 20;                    // magic number
    }
    return total;
}
```

---

### ❓ ¿Cómo ayudó JaCoCo a identificarlos?

JaCoCo (Java Code Coverage) generó un reporte HTML que reveló lo siguiente:

- **`Main.java` con 0% de cobertura:** La clase principal nunca era ejecutada por los tests, indicando que el código de demostración era inútil para la suite de pruebas.
- **Ramas no cubiertas inicialmente:** Antes de la expansión de pruebas, el reporte mostraba que condiciones como `total > 500` con valor exacto, entradas nulas y valores negativos nunca eran evaluadas. JaCoCo diferencia entre instrucciones ejecutadas y ramas (branches) tomadas, lo cual expuso estos huecos.
- **Cobertura "falsa":** Aunque `PedidoService` aparecía cubierto al 100%, la falta de validaciones significaba que muchos estados inválidos nunca eran ejercitados, lo cual JaCoCo visibilizó al no encontrar ramas de error.

> JaCoCo fue la herramienta objetiva que demostró que "el código se ejecuta" no es lo mismo que "el código está bien probado".

---

### ❓ ¿Qué mejoras se implementaron?

#### 1. Enum `TipoCliente` — Eliminación de Magic Strings

```java
// ✅ Después: el tipo de cliente encapsula su propio descuento
public enum TipoCliente {
    VIP(0.20),
    REGULAR(0.10),
    OTRO(0.0);

    private final double descuento;

    TipoCliente(double descuento) { this.descuento = descuento; }
    public double getDescuento() { return descuento; }
}
```

#### 2. Constantes con nombre explicativo — Eliminación de Magic Numbers

```java
private static final double UMBRAL_DESCUENTO_ADICIONAL = 500.0;
private static final double DESCUENTO_ADICIONAL = 20.0;
```

#### 3. Validación de entradas — Robustez y contratos claros

```java
private void validarEntradas(double precio, int cantidad, TipoCliente tipoCliente) {
    if (precio < 0)        throw new IllegalArgumentException("El precio no puede ser negativo");
    if (cantidad < 0)      throw new IllegalArgumentException("La cantidad no puede ser negativa");
    if (tipoCliente == null) throw new IllegalArgumentException("El tipo de cliente no puede ser nulo");
}
```

#### 4. Separación de responsabilidades — Métodos pequeños y claros

```java
// ✅ Después: cada método tiene una única responsabilidad
public double calcularTotal(double precio, int cantidad, TipoCliente tipoCliente) {
    validarEntradas(precio, cantidad, tipoCliente);
    double subtotal = precio * cantidad;
    double totalConDescuento = aplicarDescuentoPorCliente(subtotal, tipoCliente);
    return aplicarDescuentoAdicional(totalConDescuento);
}
```

#### 5. Suite de pruebas ampliada (4 → 9 tests)

| # | Prueba | Propósito |
|---|--------|-----------|
| 1 | `testClienteVIP` | Descuento 20% cliente VIP |
| 2 | `testClienteRegular` | Descuento 10% cliente REGULAR |
| 3 | `testSinDescuento` | Sin descuento tipo OTRO |
| 4 | `testDescuentoAdicional` | Descuento adicional cuando total > 500 |
| 5 | `testTotalExactamente500` | Borde: total = 500 (sin descuento adicional) |
| 6 | `testTotalLigeramenteMasDe500` | Borde: total = 501 (con descuento adicional) |
| 7 | `testErrorPrecioNegativo` | Excepción si precio < 0 |
| 8 | `testErrorCantidadNegativa` | Excepción si cantidad < 0 |
| 9 | `testErrorTipoClienteNull` | Excepción si tipoCliente es null |

---

### ❓ ¿El código ahora es más mantenible? ¿Por qué?

**Sí, significativamente más mantenible.** Las razones son:

- **Extensibilidad:** Agregar un nuevo tipo de cliente (ej. `PLATINUM(0.30)`) solo requiere añadir una línea al Enum. No hay que tocar la lógica de `PedidoService`.
- **Legibilidad:** Los nombres de los métodos (`validarEntradas`, `aplicarDescuentoPorCliente`, `aplicarDescuentoAdicional`) actúan como documentación viva, explicando el algoritmo de manera autoexplicativa.
- **Seguridad:** Las validaciones previenen que el sistema entre en estados inconsistentes, cumpliendo el principio de "fail fast" (fallar rápido y con un mensaje claro).
- **Testabilidad:** Al separar responsabilidades, cada método puede ser probado de forma aislada, facilitando la identificación de errores.
- **Sin ambigüedad:** Las constantes con nombre (`UMBRAL_DESCUENTO_ADICIONAL`) eliminan dudas sobre qué representa un número en el código.

---

## 📊 Evidencia de Cobertura — Reporte JaCoCo Final

Ejecutar con: `mvn clean test`
El reporte HTML se genera en: `target/site/jacoco/index.html`

### Resultados Finales

| Paquete | Instrucciones | Ramas | Métodos | Clases |
|---------|:-------------:|:-----:|:-------:|:------:|
| `vallegrande.edu.pe.service` | ✅ **100%** | ✅ **100%** | ✅ **100%** | ✅ **100%** |
| `vallegrande.edu.pe.enums` | ✅ **100%** | n/a | ✅ **100%** | ✅ **100%** |
| `vallegrande.edu.pe` (Main) | ⚠️ 0% | ⚠️ 0% | ⚠️ 0% | ⚠️ 0% |
| **Total** | **70%** | **100%** | **80%** | **67%** |

> **Nota:** La clase `Main.java` no tiene pruebas unitarias ya que es un punto de entrada de demostración (clase de arranque), no contiene lógica de negocio. La cobertura del 100% en `PedidoService` y `TipoCliente` representa la cobertura del código de negocio real.

### Resumen de Ejecución

```
[INFO]  T E S T S
[INFO] Running service.PedidoServiceTest
[INFO] Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
```

---

## 🛠️ Cómo ejecutar el proyecto

### Pre-requisitos
- Java 17+
- Maven 3.6+

### Comandos

```bash
# Compilar y ejecutar pruebas
mvn clean test

# Ver reporte de cobertura (abrir en navegador)
start target/site/jacoco/index.html
```

---

## 📝 Resumen de Mejoras Realizadas

| Aspecto | Antes | Después |
|---------|-------|---------|
| Tipos de cliente | `String "VIP"`, `"REGULAR"` | `enum TipoCliente { VIP, REGULAR, OTRO }` |
| Porcentajes de descuento | Hardcodeados (`0.2`, `0.1`) | Encapsulados en el Enum |
| Umbrales | Números mágicos (`500`, `20`) | Constantes nombradas |
| Validaciones | Ninguna (NPE en producción) | `IllegalArgumentException` con mensajes claros |
| Estructura del método | 1 método monolítico | 4 métodos con responsabilidad única |
| Pruebas unitarias | 4 tests (casos básicos) | 9 tests (casos básicos + bordes + errores) |
| Cobertura de ramas | 100% (sin casos de error) | 100% (incluyendo validaciones) |

---

> *"Un buen desarrollador no solo hace que el código funcione, sino que lo hace claro, mantenible y bien probado."*
