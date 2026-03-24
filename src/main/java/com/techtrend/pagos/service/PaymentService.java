package com.techtrend.pagos.service;

import com.techtrend.pagos.model.Payment;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentService {

    boolean processPayment(UUID userId, UUID cartId, BigDecimal totalAmount, String paymentMethod);

    // Crear o guardar un pago
    Payment save(Payment payment);

    // Buscar un pago por ID
    Optional<Payment> findById(UUID id);

    // Obtener pagos por usuario
    List<Payment> findByUserId(UUID userId);

    // Buscar pago por carrito
    Optional<Payment> findByCartId(UUID cartId);

    // Buscar por código de transacción
    Optional<Payment> findByTransactionCode(String transactionCode);

    // Listar todos los pagos
    List<Payment> findAll();

    // Eliminar pago por ID
    void deleteById(UUID id);
}