package com.techtrend.pagos.service.Impl;

import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.model.PaymentRepository;
import com.techtrend.pagos.service.PaymentService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    /**
     * Procesa el pago cubriendo los 4 escenarios de prueba:
     * 1. Pago procesado correctamente → retorna true
     * 2. Carrito nulo o vacío → retorna false
     * 3. Usuario no autenticado → lanza SecurityException
     * 4. Monto inválido o negativo → lanza IllegalArgumentException
     */
    @Override
    public boolean processPayment(UUID userId, UUID cartId, BigDecimal totalAmount, String paymentMethod) {

        // Escenario 3: usuario no autenticado
        if (userId == null) {
            throw new SecurityException("El usuario no está autenticado");
        }

        // Escenario 2: carrito inexistente o vacío
        if (cartId == null) {
            return false;
        }

        // Escenario 4: monto inválido o negativo
        if (totalAmount == null || totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto calculado es inválido o negativo");
        }

        // Escenario 1: construir y guardar el pago aprobado
        Payment payment = Payment.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .cartId(cartId)
                .totalAmount(totalAmount)
                .paymentMethod(paymentMethod)
                .status(Payment.PaymentStatus.APROBADO)
                .transactionCode(UUID.randomUUID().toString())
                .build();

        paymentRepository.save(payment);
        return true;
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
