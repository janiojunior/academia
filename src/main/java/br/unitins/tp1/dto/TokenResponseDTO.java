package br.unitins.tp1.dto;

import br.unitins.tp1.model.Perfil;

public record TokenResponseDTO(
    String token,
    String login,
    Perfil perfil,
    Long usuarioId
) {}
