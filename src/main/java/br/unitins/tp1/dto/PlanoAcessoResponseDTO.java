package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.PlanoAcesso;

public record PlanoAcessoResponseDTO(
        Long id,
        String nome,
        String descricao,
        BigDecimal valor,
        Integer duracaoDias,
        Boolean ativo) {

    public static PlanoAcessoResponseDTO fromEntity(PlanoAcesso plano) {
        return new PlanoAcessoResponseDTO(
                plano.getId(),
                plano.getNome(),
                plano.getDescricao(),
                plano.getValor(),
                plano.getDuracaoDias(),
                plano.getAtivo());
    }
}
