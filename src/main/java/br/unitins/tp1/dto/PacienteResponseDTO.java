package br.unitins.tp1.dto;

import br.unitins.tp1.model.Paciente;

public record PacienteResponseDTO(
    Long id,
    Long pessoaId,
    String nome,
    String cpf,
    String email,
    String telefone,
    String endereco) {

    public static PacienteResponseDTO fromEntity(Paciente paciente) {
        return new PacienteResponseDTO(
            paciente.getId(),
            paciente.getPessoa().getId(),
            paciente.getPessoa().getNome(),
            paciente.getPessoa().getCpf(),
            paciente.getPessoa().getEmail(),
            paciente.getTelefone(),
            paciente.getEndereco());
    }
}