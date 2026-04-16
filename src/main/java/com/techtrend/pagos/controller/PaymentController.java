package com.techtrend.pagos.controller;

import com.techtrend.pagos.dto.PaymentRequest;
import com.techtrend.pagos.exception.UnauthorizedException;
import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
@Tag(name = "Pagos")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Operation(summary = "Procesar pago (flujo completo con Auth y Carrito)")
    @PostMapping("/process")
    public ResponseEntity<Payment> processPayment(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody PaymentRequest request) {

        String token = extractToken(authHeader);
        
        // Obtenemos el userId del contexto de seguridad (puesto por el filtro JWT)
        Object principal = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal();
        
        if (principal instanceof String) {
            try {
                // Si el body no trae userId, usamos el del Token
                if (request.getUserId() == null) {
                    // Nota: si el DTO tiene @NotNull, fallará antes. 
                    // Debemos hacerlo opcional en el DTO o setearlo aquí.
                    request.setUserId(UUID.fromString("00000000-0000-0000-0000-00000000000" + principal));
                }
            } catch (Exception e) {
                // Manejo básico si el principal no es UUID compatible
            }
        }

        Payment result = paymentService.processPayment(request, token);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Operation(summary = "Crear pago directamente")
    @PostMapping
    public ResponseEntity<Payment> createPayment(@RequestBody Payment payment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.save(payment));
    }

    @Operation(summary = "Obtener pago por ID")
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getById(@PathVariable UUID id) {
        return paymentService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar pagos por usuario")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Payment>> getByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(paymentService.findByUserId(userId));
    }

    @Operation(summary = "Obtener pago por carrito")
    @GetMapping("/cart/{cartId}")
    public ResponseEntity<Payment> getByCart(@PathVariable UUID cartId) {
        return paymentService.findByCartId(cartId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Listar todos los pagos")
    @GetMapping
    public ResponseEntity<List<Payment>> getAll() {
        return ResponseEntity.ok(paymentService.findAll());
    }

    @Operation(summary = "Eliminar pago")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        paymentService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Extrae el token del header "Bearer <token>"
    private String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("No autenticado o token invalido");
        }
        return authHeader.substring(7);
    }
}
