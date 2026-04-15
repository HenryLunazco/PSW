package com.techtrend.pagos.repository;

import com.techtrend.pagos.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findByUserId(UUID userId);

    Optional<Payment> findByCartId(UUID cartId);

    Optional<Payment> findByTransactionCode(String transactionCode);
}
