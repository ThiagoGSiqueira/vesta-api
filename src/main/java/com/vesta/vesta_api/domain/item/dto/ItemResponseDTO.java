package com.vesta.vesta_api.domain.item.dto;

import java.math.BigDecimal;

public record ItemResponseDTO(Long id, String name, BigDecimal unitPrice, BigDecimal quantity, BigDecimal subtotal) {
}
