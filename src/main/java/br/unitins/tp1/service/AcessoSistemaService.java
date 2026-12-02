package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.AcessoSistema;

public interface AcessoSistemaService {

    List<AcessoSistema> conceder(Pedido pedido, LocalDateTime dataAprovacao);

    List<AcessoSistema> listarDoUsuario(Long usuarioId);

    List<AcessoSistema> listarTodos();
}
