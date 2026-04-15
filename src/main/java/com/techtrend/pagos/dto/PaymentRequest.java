package com.techtrend.pagos.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class PaymentRequest {

    @NotNull(message = "userId es obligatorio")
    private UUID userId;

    @NotNull(message = "cartId es obligatorio")
    private UUID cartId;

    @NotNull(message = "paymentMethod es obligatorio")
    private String paymentMethod;
}
