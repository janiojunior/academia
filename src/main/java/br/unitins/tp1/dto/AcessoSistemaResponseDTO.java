package br.unitins.tp1.dto;

import java.time.LocalDateTime;

import br.unitins.tp1.model.AcessoSistema;

public record AcessoSistemaResponseDTO(
        Long id,
        Long usuarioId,
        Long planoId,
        String planoNome,
        Long itemPedidoId,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        Boolean ativo,
        Boolean vigente) {

    public static AcessoSistemaResponseDTO fromEntity(AcessoSistema acesso, LocalDateTime momento) {
        return new AcessoSistemaResponseDTO(
                acesso.getId(),
                acesso.getUsuario().getId(),
                acesso.getPlano().getId(),
                acesso.getPlano().getNome(),
                acesso.getItemPedido().getId(),
                acesso.getDataInicio(),
                acesso.getDataFim(),
                acesso.getAtivo(),
                acesso.estaAtivoEm(momento));
    }
}
