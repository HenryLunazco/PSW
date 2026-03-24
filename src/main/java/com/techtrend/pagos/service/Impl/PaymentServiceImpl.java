package com.techtrend.pagos.service.Impl;

import com.techtrend.pagos.model.Payment;
import com.techtrend.pagos.model.PaymentRepository;
import com.techtrend.pagos.service.PaymentService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    // Inyección de dependencia
    public PaymentServiceImpl(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public Payment save(Payment payment) {
        // Guarda o actualiza un pago
        return paymentRepository.save(payment);
    }

    @Override
    public Optional<Payment> findById(UUID id) {
        // Busca un pago por ID
        return paymentRepository.findById(id);
    }

    @Override
    public List<Payment> findByUserId(UUID userId) {
        // Obtiene todos los pagos de un usuario
        return paymentRepository.findByUserId(userId);
    }

    @Override
    public Optional<Payment> findByCartId(UUID cartId) {
        // Busca un pago por carrito
        return paymentRepository.findByCartId(cartId);
    }

    @Override
    public Optional<Payment> findByTransactionCode(String transactionCode) {
        // Busca un pago por código de transacción
        return paymentRepository.findByTransactionCode(transactionCode);
    }

    @Override
    public List<Payment> findAll() {
        // Retorna todos los pagos
        return paymentRepository.findAll();
    }

    @Override
    public void deleteById(UUID id) {
        // Elimina un pago por ID
        paymentRepository.deleteById(id);
    }
}