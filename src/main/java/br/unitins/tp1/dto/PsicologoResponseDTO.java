package br.unitins.tp1.dto;

import br.unitins.tp1.model.Psicologo;

public record PsicologoResponseDTO(
    Long id,
    Long pessoaId,
    String nome,
    String cpf,
    String email,
    String crp) {

    public static PsicologoResponseDTO fromEntity(Psicologo psicologo) {
        return new PsicologoResponseDTO(
            psicologo.getId(),
            psicologo.getPessoa().getId(),
            psicologo.getPessoa().getNome(),
            psicologo.getPessoa().getCpf(),
            psicologo.getPessoa().getEmail(),
            psicologo.getCrp());
    }
}