package com.techtrend.pagos.model;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentRepository {

    Payment save(Payment payment);

    Optional<Payment> findById(UUID id);

    List<Payment> findByUserId(UUID userId);

    Optional<Payment> findByCartId(UUID cartId);

    Optional<Payment> findByTransactionCode(String transactionCode);

    List<Payment> findAll();

    void deleteById(UUID id);
}
