package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemPedidoDTO(
        @NotNull(message = "O plano deve ser informado.")
        @Positive(message = "O plano informado e invalido.")
        Long planoId,
        @NotNull(message = "A quantidade deve ser informada.")
        @Positive(message = "A quantidade deve ser maior que zero.")
        Integer quantidade) {
}
