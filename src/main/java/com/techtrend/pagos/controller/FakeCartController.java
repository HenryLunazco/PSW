package com.techtrend.pagos.controller;

import com.techtrend.pagos.dto.CartItemResponse;
import com.techtrend.pagos.dto.CartSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Simula el microservicio de Carrito (contrato: GET /api/carrito/{usuarioId}/resumen-pago).
 * En producción este endpoint pertenece al microservicio Carrito real en :8082.
 *
 * Comportamiento simulado:
 * - UUID que termina en "0000" → 404 (carrito no existe)
 * - UUID que termina en "1111" → 422 (carrito vacío)
 * - Cualquier otro UUID       → 200 con items según contrato
 */
@RestController
@RequestMapping("/api/carrito")
@Tag(name = "Carrito (Simulado)")
public class FakeCartController {

    @Operation(summary = "Resumen de pago del carrito (Nuevo Endpoint)")
    @GetMapping("/resumen-pago")
    public ResponseEntity<?> getCartSummaryNoId(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestHeader(value = "X-User-Context", required = false) String userContext) {
        
        // Lógica de simulación para pruebas de integración (404/422)
        if (userContext != null) {
            if (userContext.endsWith("0000")) return ResponseEntity.status(404).body("Carrito no encontrado");
            if (userContext.endsWith("1111")) return ResponseEntity.status(422).body("El carrito está vacío");
        }
        
        CartItemResponse item = new CartItemResponse();
        item.setProductoId(99L);
        item.setCantidad(1);
        item.setPrecioUnitario(new BigDecimal("1500.00"));

        CartSummaryResponse response = new CartSummaryResponse();
        response.setUsuarioId(1L);
        response.setItems(List.of(item));
        response.setGeneratedAt(ZonedDateTime.now().toString());

        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Resumen de pago del carrito simulado (Legacy)")
    @GetMapping("/{usuarioId}/resumen-pago")
    public ResponseEntity<?> getCartSummary(
            @PathVariable UUID usuarioId,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        String id = usuarioId.toString();

        if (id.endsWith("0000")) {
            return ResponseEntity.notFound().build();
        }

        if (id.endsWith("1111")) {
            return ResponseEntity.unprocessableEntity()
                    .body("El carrito está vacío");
        }

        // Respuesta según contrato: solo items, sin totalAmount
        CartItemResponse item = new CartItemResponse();
        item.setProductoId(10L);
        item.setCantidad(2);
        item.setPrecioUnitario(new BigDecimal("2250.00"));

        CartSummaryResponse response = new CartSummaryResponse();
        response.setUsuarioId(1L);
        response.setItems(List.of(item));
        response.setGeneratedAt(ZonedDateTime.now().toString());

        return ResponseEntity.ok(response);
    }
}
