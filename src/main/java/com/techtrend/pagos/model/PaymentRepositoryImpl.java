package com.techtrend.pagos.model;

import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class PaymentRepositoryImpl implements PaymentRepository {

     private final Map<UUID, Payment> data = new HashMap<>();

     @Override
     public Payment save(Payment payment) {
          data.put(payment.getId(), payment);
          return payment;
     }

     @Override
     public Optional<Payment> findById(UUID id) {
          return Optional.ofNullable(data.get(id));
     }

     @Override
     public List<Payment> findByUserId(UUID userId) {
          return data.values().stream()
                    .filter(p -> p.getUserId().equals(userId))
                    .toList();
     }

     @Override
     public Optional<Payment> findByCartId(UUID cartId) {
          return data.values().stream()
                    .filter(p -> p.getCartId().equals(cartId))
                    .findFirst();
     }

     @Override
     public Optional<Payment> findByTransactionCode(String transactionCode) {
          return data.values().stream()
                    .filter(p -> p.getTransactionCode().equals(transactionCode))
                    .findFirst();
     }

     @Override
     public List<Payment> findAll() {
          return new ArrayList<>(data.values());
     }

     @Override
     public void deleteById(UUID id) {
          data.remove(id);
     }
}
