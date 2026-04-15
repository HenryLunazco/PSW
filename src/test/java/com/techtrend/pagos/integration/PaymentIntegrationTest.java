package com.techtrend.pagos.integration;

import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PaymentIntegrationTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
    }

    @Test
    @DisplayName("Debe guardar un Payment en H2 y recuperarlo por ID")
    void should_saveAndFindPayment_inH2() {
        // Arrange
        Payment payment = Payment.builder()
                .userId(UUID.randomUUID())
                .cartId(UUID.randomUUID())
                .totalAmount(new BigDecimal("4500.00"))
                .paymentMethod("YAPE")
                .status(Payment.PaymentStatus.APROBADO)
                .transactionCode(UUID.randomUUID().toString())
                .build();

        // Act
        Payment saved = paymentRepository.save(payment);
        Optional<Payment> found = paymentRepository.findById(saved.getId());

        // Assert
        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(new BigDecimal("4500.00"), found.get().getTotalAmount());
        assertEquals(Payment.PaymentStatus.APROBADO, found.get().getStatus());
        assertEquals("YAPE", found.get().getPaymentMethod());
    }

    @Test
    @DisplayName("Debe encontrar pagos por userId")
    void should_findPayments_byUserId() {
        UUID userId = UUID.randomUUID();

        paymentRepository.save(Payment.builder()
                .userId(userId).cartId(UUID.randomUUID())
                .totalAmount(new BigDecimal("100.00"))
                .status(Payment.PaymentStatus.APROBADO)
                .transactionCode(UUID.randomUUID().toString())
                .build());

        paymentRepository.save(Payment.builder()
                .userId(userId).cartId(UUID.randomUUID())
                .totalAmount(new BigDecimal("200.00"))
                .status(Payment.PaymentStatus.PENDIENTE)
                .transactionCode(UUID.randomUUID().toString())
                .build());

        var results = paymentRepository.findByUserId(userId);
        assertEquals(2, results.size());
    }

    @Test
    @DisplayName("Debe encontrar pago por transactionCode")
    void should_findPayment_byTransactionCode() {
        String txCode = "TX-INTEGRACION-001";

        paymentRepository.save(Payment.builder()
                .userId(UUID.randomUUID()).cartId(UUID.randomUUID())
                .totalAmount(new BigDecimal("750.00"))
                .status(Payment.PaymentStatus.APROBADO)
                .transactionCode(txCode)
                .build());

        Optional<Payment> found = paymentRepository.findByTransactionCode(txCode);
        assertTrue(found.isPresent());
        assertEquals(txCode, found.get().getTransactionCode());
    }

    @Test
    @DisplayName("Debe retornar vacío cuando el ID no existe")
    void should_returnEmpty_when_idNotFound() {
        Optional<Payment> found = paymentRepository.findById(UUID.randomUUID());
        assertFalse(found.isPresent());
    }
}
