package com.techtrend.pagos.controller;

import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.service.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/payments")
public class PaymentController {

     private final PaymentService paymentService;

     public PaymentController(PaymentService paymentService) {
          this.paymentService = paymentService;
     }

     @PostMapping("/process")
     public Object processPayment(
               @RequestParam(required = false) UUID userId,
               @RequestParam(required = false) UUID cartId,
               @RequestParam(required = false) BigDecimal totalAmount,
               @RequestParam(required = false) String paymentMethod) {

          try {
               boolean result = paymentService.processPayment(userId, cartId, totalAmount, paymentMethod);
               return result;
          } catch (SecurityException e) {
               return "Error: " + e.getMessage();
          } catch (IllegalArgumentException e) {
               return "Error: " + e.getMessage();
          }
     }

     // Crear pago
     @PostMapping
     public Payment createPayment(@RequestBody Payment payment) {
          return paymentService.save(payment);
     }

     // Obtener por ID
     @GetMapping("/{id}")
     public Optional<Payment> getById(@PathVariable UUID id) {
          return paymentService.findById(id);
     }

     // Obtener pagos por usuario
     @GetMapping("/user/{userId}")
     public List<Payment> getByUser(@PathVariable UUID userId) {
          return paymentService.findByUserId(userId);
     }

     // Obtener por carrito
     @GetMapping("/cart/{cartId}")
     public Optional<Payment> getByCart(@PathVariable UUID cartId) {
          return paymentService.findByCartId(cartId);
     }

     // Listar todos
     @GetMapping
     public List<Payment> getAll() {
          return paymentService.findAll();
     }

     // Eliminar pago
     @DeleteMapping("/{id}")
     public void delete(@PathVariable UUID id) {
          paymentService.deleteById(id);
     }
}