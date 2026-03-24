package com.techtrend.pagos.controller;

import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
@Tag(name = "Pagos")
public class PaymentController {

     private final PaymentService paymentService;

     public PaymentController(PaymentService paymentService) {
          this.paymentService = paymentService;
     }

     @Operation(summary = "Procesar pago")
     @PostMapping("/process")
     public Object processPayment(
             @RequestParam(required = false) UUID userId,
             @RequestParam(required = false) UUID cartId,
             @RequestParam(required = false) BigDecimal totalAmount,
             @RequestParam(required = false) String paymentMethod) {

          try {
               boolean result = paymentService.processPayment(userId, cartId, totalAmount, paymentMethod);
               return result;
          } catch (Exception e) {
               return "Error: " + e.getMessage();
          }
     }

     @Operation(summary = "Crear pago")
     @PostMapping
     public Payment createPayment(@RequestBody Payment payment) {
          return paymentService.save(payment);
     }

     @Operation(summary = "Obtener pago por ID")
     @GetMapping("/{id}")
     public Optional<Payment> getById(@PathVariable UUID id) {
          return paymentService.findById(id);
     }

     @Operation(summary = "Listar pagos por usuario")
     @GetMapping("/user/{userId}")
     public List<Payment> getByUser(@PathVariable UUID userId) {
          return paymentService.findByUserId(userId);
     }

     @Operation(summary = "Obtener pago por carrito")
     @GetMapping("/cart/{cartId}")
     public Optional<Payment> getByCart(@PathVariable UUID cartId) {
          return paymentService.findByCartId(cartId);
     }

     @Operation(summary = "Listar todos los pagos")
     @GetMapping
     public List<Payment> getAll() {
          return paymentService.findAll();
     }

     @Operation(summary = "Eliminar pago")
     @DeleteMapping("/{id}")
     public void delete(@PathVariable UUID id) {
          paymentService.deleteById(id);
     }
}