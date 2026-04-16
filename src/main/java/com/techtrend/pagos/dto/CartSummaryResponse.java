package com.techtrend.pagos.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class CartSummaryResponse {

    private Long usuarioId;
    private List<CartItemResponse> items;
    private String generatedAt;
}
