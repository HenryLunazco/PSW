package com.techtrend.pagos.service;

import com.techtrend.pagos.client.CartClient;
import com.techtrend.pagos.dto.CartItemResponse;
import com.techtrend.pagos.dto.CartSummaryResponse;
import com.techtrend.pagos.dto.PaymentRequest;
import com.techtrend.pagos.exception.CartEmptyException;
import com.techtrend.pagos.exception.CartNotFoundException;
import com.techtrend.pagos.exception.UnauthorizedException;
import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.repository.PaymentRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private CartClient cartClient;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    // Helper para construir un PaymentRequest válido
    private PaymentRequest buildRequest(UUID userId) {
        PaymentRequest req = new PaymentRequest();
        req.setUserId(userId != null ? userId : UUID.randomUUID());
        req.setCartId(UUID.randomUUID());
        req.setPaymentMethod("TARJETA");
        return req;
    }

    private CartSummaryResponse cartWith(BigDecimal amount) {
        CartItemResponse item = new CartItemResponse();
        item.setProductoId(1L);
        item.setCantidad(1);
        item.setPrecioUnitario(amount);

        CartSummaryResponse cart = new CartSummaryResponse();
        cart.setItems(List.of(item));
        return cart;
    }

    // ─── processPayment ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe retornar pago APROBADO cuando el pago se procesa exitosamente")
    void should_returnApprovedPayment_when_paymentIsProcessedSuccessfully() {
        // Arrange
        PaymentRequest req = buildRequest(null);
        when(cartClient.getCartSummary(req.getUserId(), "valid-token"))
                .thenReturn(cartWith(new BigDecimal("250.00")));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Payment result = paymentService.processPayment(req, "valid-token");

        // Assert
        assertNotNull(result);
        assertEquals(Payment.PaymentStatus.APROBADO, result.getStatus());
        assertEquals(new BigDecimal("250.00"), result.getTotalAmount());
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    @DisplayName("Debe lanzar UnauthorizedException cuando el token es nulo")
    void should_throwUnauthorized_when_tokenIsNull() {
        assertThrows(UnauthorizedException.class,
                () -> paymentService.processPayment(buildRequest(null), null));
    }

    @Test
    @DisplayName("Debe rechazar la transacción cuando el usuario no está autenticado (token vacío)")
    void should_rejectTransaction_when_userIsNotAuthenticated() {
        assertThrows(UnauthorizedException.class,
                () -> paymentService.processPayment(buildRequest(null), "  "));
    }

    @Test
    @DisplayName("Debe lanzar CartNotFoundException cuando el carrito no existe (404)")
    void should_throwCartNotFound_when_cartDoesNotExist() {
        PaymentRequest req = buildRequest(null);
        when(cartClient.getCartSummary(req.getUserId(), "token"))
                .thenThrow(new CartNotFoundException("Carrito no encontrado"));

        assertThrows(CartNotFoundException.class,
                () -> paymentService.processPayment(req, "token"));
    }

    @Test
    @DisplayName("Debe lanzar CartEmptyException cuando el carrito está vacío (422)")
    void should_throwCartEmpty_when_cartIsEmpty() {
        PaymentRequest req = buildRequest(null);
        when(cartClient.getCartSummary(req.getUserId(), "token"))
                .thenThrow(new CartEmptyException("El carrito está vacío"));

        assertThrows(CartEmptyException.class,
                () -> paymentService.processPayment(req, "token"));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el monto del carrito es negativo")
    void should_throwException_when_amountIsNegative() {
        PaymentRequest req = buildRequest(null);
        when(cartClient.getCartSummary(req.getUserId(), "token"))
                .thenReturn(cartWith(new BigDecimal("-50.00")));

        assertThrows(IllegalArgumentException.class,
                () -> paymentService.processPayment(req, "token"));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el monto del carrito es cero")
    void should_throwException_when_amountIsZero() {
        PaymentRequest req = buildRequest(null);
        when(cartClient.getCartSummary(req.getUserId(), "token"))
                .thenReturn(cartWith(BigDecimal.ZERO));

        assertThrows(IllegalArgumentException.class,
                () -> paymentService.processPayment(req, "token"));
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el monto del carrito es nulo")
    void should_throwException_when_amountIsNull() {
        PaymentRequest req = buildRequest(null);
        when(cartClient.getCartSummary(req.getUserId(), "token"))
                .thenReturn(cartWith(null));

        assertThrows(IllegalArgumentException.class,
                () -> paymentService.processPayment(req, "token"));
    }

    // ─── CRUD ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debe guardar el pago cuando se proporciona un pago válido")
    void should_savePayment_when_validPaymentProvided() {
        Payment payment = Payment.builder().id(UUID.randomUUID()).build();
        when(paymentRepository.save(payment)).thenReturn(payment);

        Payment saved = paymentService.save(payment);

        assertNotNull(saved);
        assertEquals(payment.getId(), saved.getId());
        verify(paymentRepository).save(payment);
    }

    @Test
    @DisplayName("Debe encontrar el pago cuando el ID existe")
    void should_findPayment_when_idExists() {
        UUID id = UUID.randomUUID();
        Payment payment = Payment.builder().id(id).build();
        when(paymentRepository.findById(id)).thenReturn(Optional.of(payment));

        Optional<Payment> result = paymentService.findById(id);

        assertTrue(result.isPresent());
        assertEquals(id, result.get().getId());
        verify(paymentRepository).findById(id);
    }

    @Test
    @DisplayName("Debe encontrar pagos cuando el ID de usuario existe")
    void should_findPayments_when_userIdExists() {
        UUID userId = UUID.randomUUID();
        List<Payment> payments = Arrays.asList(new Payment(), new Payment());
        when(paymentRepository.findByUserId(userId)).thenReturn(payments);

        List<Payment> result = paymentService.findByUserId(userId);

        assertEquals(2, result.size());
        verify(paymentRepository).findByUserId(userId);
    }

    @Test
    @DisplayName("Debe encontrar el pago cuando el ID de carrito existe")
    void should_findPayment_when_cartIdExists() {
        UUID cartId = UUID.randomUUID();
        when(paymentRepository.findByCartId(cartId)).thenReturn(Optional.of(new Payment()));

        Optional<Payment> result = paymentService.findByCartId(cartId);

        assertTrue(result.isPresent());
        verify(paymentRepository).findByCartId(cartId);
    }

    @Test
    @DisplayName("Debe encontrar el pago cuando el código de transacción existe")
    void should_findPayment_when_transactionCodeExists() {
        String code = "TX-123";
        when(paymentRepository.findByTransactionCode(code)).thenReturn(Optional.of(new Payment()));

        Optional<Payment> result = paymentService.findByTransactionCode(code);

        assertTrue(result.isPresent());
        verify(paymentRepository).findByTransactionCode(code);
    }

    @Test
    @DisplayName("Debe retornar todos los pagos cuando se solicita")
    void should_findAllPayments_when_invoked() {
        List<Payment> payments = Arrays.asList(new Payment(), new Payment());
        when(paymentRepository.findAll()).thenReturn(payments);

        List<Payment> result = paymentService.findAll();

        assertEquals(2, result.size());
        verify(paymentRepository).findAll();
    }

    @Test
    @DisplayName("Debe eliminar el pago cuando el ID existe")
    void should_deletePayment_when_idExists() {
        UUID id = UUID.randomUUID();
        doNothing().when(paymentRepository).deleteById(id);

        paymentService.deleteById(id);

        verify(paymentRepository).deleteById(id);
    }
}
