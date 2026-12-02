package br.unitins.tp1.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Positive;

@Entity
public class ItemPedido extends DefaultEntity {

    @Positive
    @Column(nullable = false)
    private Integer quantidade;

    @Positive
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorUnitario;

    @Positive
    @Column(nullable = false)
    private Integer duracaoDiasUnitario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_pedido", nullable = false)
    private Pedido pedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_plano", nullable = false)
    private PlanoAcesso plano;

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public BigDecimal getValorUnitario() {
        return valorUnitario;
    }

    public void setValorUnitario(BigDecimal valorUnitario) {
        this.valorUnitario = valorUnitario;
    }

    public Integer getDuracaoDiasUnitario() {
        return duracaoDiasUnitario;
    }

    public void setDuracaoDiasUnitario(Integer duracaoDiasUnitario) {
        this.duracaoDiasUnitario = duracaoDiasUnitario;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public void setPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    public PlanoAcesso getPlano() {
        return plano;
    }

    public void setPlano(PlanoAcesso plano) {
        this.plano = plano;
    }
}
