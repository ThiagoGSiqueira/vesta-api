package com.vesta.vesta_api.domain.item.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ItemUpdateDTO(
        @Size(min = 3, max = 150, message = "O nome do item deve conter entre 3 e 150 caracteres.")
        String name,

        @PositiveOrZero(message = "O valor deve ser igual ou maior que zero.")
        BigDecimal unitPrice,

        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantity
) {
}
