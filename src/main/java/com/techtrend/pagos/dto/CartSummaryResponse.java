package com.techtrend.pagos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartSummaryResponse {

    private Long usuarioId;
    private BigDecimal totalAmount;  // Oscar lo enviará directamente
    private List<CartItemResponse> items;
    private String generatedAt;
}
