package br.unitins.tp1.dto;

import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CriarUsuarioDTO(
    @NotBlank(message = "O login deve ser informado.")
    String login,

    @NotBlank(message = "A senha deve ser informada.")
    String senha,

    @NotNull(message = "A pessoa deve ser informada.")
    Long pessoaId,

    @NotEmpty(message = "Informe ao menos um perfil.")
    Set<String> perfis,

    Long pacienteId,
    Long psicologoId
) {
}
