package com.techtrend.pagos.service;

import com.techtrend.pagos.dto.PaymentRequest;
import com.techtrend.pagos.model.Payment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentService {

    /**
     * Flujo completo: valida token → consulta carrito → procesa → guarda en H2
     */
    Payment processPayment(PaymentRequest request, String token);

    Payment save(Payment payment);

    Optional<Payment> findById(UUID id);

    List<Payment> findByUserId(UUID userId);

    Optional<Payment> findByCartId(UUID cartId);

    Optional<Payment> findByTransactionCode(String transactionCode);

    List<Payment> findAll();

    void deleteById(UUID id);
}
