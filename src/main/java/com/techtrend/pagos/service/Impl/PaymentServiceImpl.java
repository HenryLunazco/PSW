package com.techtrend.pagos.service.Impl;

import com.techtrend.pagos.client.CartClient;
import com.techtrend.pagos.dto.CartItemResponse;
import com.techtrend.pagos.dto.CartSummaryResponse;
import com.techtrend.pagos.dto.PaymentRequest;
import com.techtrend.pagos.exception.UnauthorizedException;
import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.repository.PaymentRepository;
import com.techtrend.pagos.service.PaymentService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final CartClient cartClient;

    public PaymentServiceImpl(PaymentRepository paymentRepository, CartClient cartClient) {
        this.paymentRepository = paymentRepository;
        this.cartClient = cartClient;
    }

    @Override
    public Payment processPayment(PaymentRequest request, String token) {
        // Paso 1: validar token
        if (token == null || token.isBlank()) {
            throw new UnauthorizedException("No autenticado o token invalido");
        }

        // Paso 2: consultar carrito por HTTP (lanza 404/422 si aplica)
        CartSummaryResponse cart = cartClient.getCartSummary(request.getUserId(), token);

        // Paso 3: calcular totalAmount sumando (cantidad * precioUnitario) de cada item
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (cart.getItems() != null && !cart.getItems().isEmpty()) {
            for (CartItemResponse item : cart.getItems()) {
                if (item.getPrecioUnitario() == null || item.getCantidad() == null) {
                    throw new IllegalArgumentException("El monto calculado es inválido o negativo");
                }
                BigDecimal subtotal = item.getPrecioUnitario()
                        .multiply(new BigDecimal(item.getCantidad()));
                totalAmount = totalAmount.add(subtotal);
            }
        }

        // Paso 4: validar que el total sea mayor a 0
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto calculado es inválido o negativo");
        }

        // Paso 5: construir y guardar pago
        Payment payment = Payment.builder()
                .userId(request.getUserId())
                .cartId(request.getCartId())
                .totalAmount(totalAmount)
                .paymentMethod(request.getPaymentMethod())
                .status(Payment.PaymentStatus.APROBADO)
                .transactionCode(UUID.randomUUID().toString())
                .build();

        return paymentRepository.save(payment);
    }

    @Override
    public Payment save(Payment payment) {
        return paymentRepository.save(payment);
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        return paymentRepository.findById(id);
    }

    @Override
    public List<Payment> findByUserId(UUID userId) {
        return paymentRepository.findByUserId(userId);
    }

    @Override
    public Optional<Payment> findByCartId(UUID cartId) {
        return paymentRepository.findByCartId(cartId);
    }

    @Override
    public Optional<Payment> findByTransactionCode(String transactionCode) {
        return paymentRepository.findByTransactionCode(transactionCode);
    }

    @Override
    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    @Override
    public void deleteById(UUID id) {
        paymentRepository.deleteById(id);
    }
}
