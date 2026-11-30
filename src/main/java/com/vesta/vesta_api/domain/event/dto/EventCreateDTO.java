package com.vesta.vesta_api.domain.event.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EventCreateDTO(
        @NotBlank(message = "O nome do cliente não pode ser vazio.")
        @Size(min = 3, max = 100, message = "O nome deve conter entre 3 e 100 caracteres.")
        String clientName,

        @NotBlank(message = "O contato do cliente não pode ser vazio.")
        @Pattern(regexp = "^[0-9]+$", message = "O contato deve conter apenas números.")
        @Size(min = 11, max = 15, message = "O contato deve conter entre 11 e 15 caracteres.")
        String contact,

        @NotNull(message = "A data de agendamento não deve ser vazia.")
        @FutureOrPresent(message = "A data não pode ser no passado.")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
        LocalDate scheduledDate) {
}
