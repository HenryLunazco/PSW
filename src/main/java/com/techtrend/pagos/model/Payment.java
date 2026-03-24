package com.techtrend.pagos.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    private UUID id;
    private UUID userId;
    private UUID cartId;
    private BigDecimal totalAmount;

    @Builder.Default
    private PaymentStatus status = PaymentStatus.PENDIENTE;

    @Builder.Default
    private ZonedDateTime createdAt = ZonedDateTime.now();

    @Builder.Default
    private ZonedDateTime updatedAt = ZonedDateTime.now();

    private String paymentMethod;
    private String transactionCode;

    @Builder.Default
    private String currency = "PEN";

    private String failureReason;

    public enum PaymentStatus {
        APROBADO,
        PENDIENTE,
        RECHAZADO
    }
}
