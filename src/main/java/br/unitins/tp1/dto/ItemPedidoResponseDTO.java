package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.ItemPedido;

public record ItemPedidoResponseDTO(
        Long id,
        Long planoId,
        String planoNome,
        Integer quantidade,
        BigDecimal valorUnitario,
        Integer duracaoDiasUnitario,
        BigDecimal subtotal) {

    public static ItemPedidoResponseDTO fromEntity(ItemPedido item) {
        BigDecimal subtotal = item.getValorUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));
        return new ItemPedidoResponseDTO(
                item.getId(),
                item.getPlano().getId(),
                item.getPlano().getNome(),
                item.getQuantidade(),
                item.getValorUnitario(),
                item.getDuracaoDiasUnitario(),
                subtotal);
    }
}
