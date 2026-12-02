package br.unitins.tp1.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PlanoAcessoDTO(
        @NotBlank(message = "O nome deve ser informado.")
        @Size(max = 80, message = "O nome deve ter no maximo 80 caracteres.")
        String nome,
        @Size(max = 500, message = "A descricao deve ter no maximo 500 caracteres.")
        String descricao,
        @NotNull(message = "O valor deve ser informado.")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
        BigDecimal valor,
        @NotNull(message = "A duracao deve ser informada.")
        @Positive(message = "A duracao deve ser maior que zero.")
        Integer duracaoDias,
        Boolean ativo) {
}
