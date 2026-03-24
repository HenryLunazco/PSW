package com.techtrend.pagos.service;

import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.model.PaymentRepository;
import com.techtrend.pagos.service.Impl.PaymentServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    @DisplayName("Prueba 1: Si el pago se procesa correctamente, la operación retorna true")
    void should_returnTrue_when_paymentIsProcessedSuccessfully() {

        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("250.00");
        String method = "TARJETA";
        when(paymentRepository.save(any(Payment.class))).thenReturn(new Payment());

        boolean result = paymentService.processPayment(userId, cartId, totalAmount, method);

        assertTrue(result);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Prueba 3: Si el usuario no está autenticado (null), se lanza SecurityException")
    void should_rejectTransaction_when_userIsNotAuthenticated() {
        // [HenryAlex] test: usuario no autenticado rechaza transacción
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("150.00");
        String method = "TARJETA";

        assertThrows(SecurityException.class, () -> paymentService.processPayment(null, cartId, totalAmount, method));
    }

    @Test
    @DisplayName("Prueba 2: Si el carrito no existe o está vacío, la operación retorna false")
    void should_returnFalse_when_cartIsNull() {

        UUID userId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("100.00");
        String method = "YAPE";

        boolean result = paymentService.processPayment(
                userId,
                null, // 👈 carrito inexistente
                totalAmount,
                method);

        assertFalse(result);
    }
}
