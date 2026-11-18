package br.unitins.tp1.dto;

import java.util.Set;
import br.unitins.tp1.model.Perfil;

public record UsuarioResponseDTO(
    Long id,
    String login,
    String nome,
    String email,
    String cpf,
    Set<Perfil> perfis
) {}
