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
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    @Test
    @DisplayName("Debe retornar true cuando el pago se procesa exitosamente")
    void should_returnTrue_when_paymentIsProcessedSuccessfully() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("250.00");
        String method = "TARJETA";
        when(paymentRepository.save(any(Payment.class))).thenReturn(new Payment());

        // Act
        boolean result = paymentService.processPayment(userId, cartId, totalAmount, method);

        // Assert
        assertTrue(result);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Debe retornar false cuando el carrito es nulo")
    void should_returnFalse_when_cartIsNull() {
        // Arrange
        UUID userId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("100.00");
        String method = "YAPE";

        // Act
        boolean result = paymentService.processPayment(userId, null, totalAmount, method);

        // Assert
        assertFalse(result);
    }

    @Test
    @DisplayName("Debe rechazar la transacción cuando el usuario no está autenticado")
    void should_rejectTransaction_when_userIsNotAuthenticated() {
        // Arrange
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("150.00");
        String method = "TARJETA";

        // Act & Assert
        assertThrows(SecurityException.class, () -> paymentService.processPayment(null, cartId, totalAmount, method));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el monto es negativo")
    void should_throwException_when_amountIsNegative() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = new BigDecimal("-50.00");
        String method = "TARJETA";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                paymentService.processPayment(userId, cartId, totalAmount, method)
        );
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el monto es cero")
    void should_throwException_when_amountIsZero() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        BigDecimal totalAmount = BigDecimal.ZERO;
        String method = "TARJETA";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                paymentService.processPayment(userId, cartId, totalAmount, method)
        );
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el monto es nulo")
    void should_throwException_when_amountIsNull() {
        // Arrange
        UUID userId = UUID.randomUUID();
        UUID cartId = UUID.randomUUID();
        String method = "TARJETA";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () ->
                paymentService.processPayment(userId, cartId, null, method)
        );
    }

    @Test
    @DisplayName("Debe guardar el pago cuando se proporciona un pago válido")
    void should_savePayment_when_validPaymentProvided() {
        // Arrange
        Payment payment = Payment.builder().id(UUID.randomUUID()).build();
        when(paymentRepository.save(payment)).thenReturn(payment);

        // Act
        Payment savedPayment = paymentService.save(payment);

        // Assert
        assertNotNull(savedPayment);
        assertEquals(payment.getId(), savedPayment.getId());
        verify(paymentRepository).save(payment);
    }

    @Test
    @DisplayName("Debe encontrar el pago cuando el ID existe")
    void should_findPayment_when_idExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        Payment payment = Payment.builder().id(id).build();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(payment));

        // Act
        Optional<Payment> result = paymentService.findById(id);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        verify(paymentRepository).findById(id);
    }

    @Test
    @DisplayName("Debe encontrar pagos cuando el ID de usuario existe")
    void should_findPayments_when_userIdExists() {
        // Arrange
        UUID userId = UUID.randomUUID();
        List<Payment> payments = Arrays.asList(new Payment(), new Payment());
        when(paymentRepository.findByUserId(userId)).thenReturn(payments);

        // Act
        List<Payment> result = paymentService.findByUserId(userId);

        // Assert
        assertEquals(2, result.size());
        verify(paymentRepository).findByUserId(userId);
    }

    @Test
    @DisplayName("Debe encontrar el pago cuando el ID de carrito existe")
    void should_findPayment_when_cartIdExists() {
        // Arrange
        UUID cartId = UUID.randomUUID();
        Payment payment = new Payment();
        when(paymentRepository.findByCartId(cartId)).thenReturn(Optional.of(payment));

        // Act
        Optional<Payment> result = paymentService.findByCartId(cartId);

        // Assert
        assertTrue(result.isPresent());
        verify(paymentRepository).findByCartId(cartId);
    }

    @Test
    @DisplayName("Debe encontrar el pago cuando el código de transacción existe")
    void should_findPayment_when_transactionCodeExists() {
        // Arrange
        String code = "TX-123";
        Payment payment = new Payment();
        when(paymentRepository.findByTransactionCode(code)).thenReturn(Optional.of(payment));

        // Act
        Optional<Payment> result = paymentService.findByTransactionCode(code);

        // Assert
        assertTrue(result.isPresent());
        verify(paymentRepository).findByTransactionCode(code);
    }

    @Test
    @DisplayName("Debe retornar todos los pagos cuando se solicita")
    void should_findAllPayments_when_invoked() {
        // Arrange
        List<Payment> payments = Arrays.asList(new Payment(), new Payment());
        when(paymentRepository.findAll()).thenReturn(payments);

        // Act
        List<Payment> result = paymentService.findAll();

        // Assert
        assertEquals(2, result.size());
        verify(paymentRepository).findAll();
    }

    @Test
    @DisplayName("Debe eliminar el pago cuando el ID existe")
    void should_deletePayment_when_idExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        doNothing().when(paymentRepository).deleteById(id);

        // Act
        paymentService.deleteById(id);

        // Assert
        verify(paymentRepository).deleteById(id);
    }
}

