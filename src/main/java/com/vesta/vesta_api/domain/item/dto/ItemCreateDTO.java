package com.vesta.vesta_api.domain.item.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ItemCreateDTO(
        @NotBlank(message = "O nome do item não pode ser vazio.")
        @Size(min = 3, max = 150, message = "O nome do item deve conter entre 3 e 150 caracteres.")
        String name,

        @NotNull(message = "O preço unitário não pode ser vazio.")
        @PositiveOrZero(message = "O valor deve ser igual ou maior que zero.")
        BigDecimal unitPrice,

        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantity
) {
    public ItemCreateDTO {
        if(quantity == null) {
            quantity = 1;
        }
    }
}
