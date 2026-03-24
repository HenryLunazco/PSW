package com.techtrend.pagos.service;

import com.techtrend.pagos.service.Impl.PaymentServiceImpl;
import com.techtrend.pagos.model.PaymentRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    @DisplayName("Prueba 3: Si el usuario no está autenticado (null), se lanza SecurityException")
    void should_rejectTransaction_when_userIsNotAuthenticated() {
        // [HenryAlex] test: usuario no autenticado rechaza transacción
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("150.00");
        String method = "TARJETA";

        assertThrows(SecurityException.class, () -> {
            paymentService.processPayment(null, cartId, totalAmount, method);
        });
    }
}
