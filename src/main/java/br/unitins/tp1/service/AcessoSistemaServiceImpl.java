package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.unitins.tp1.model.AcessoSistema;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.repository.AcessoSistemaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AcessoSistemaServiceImpl implements AcessoSistemaService {

    @Inject
    AcessoSistemaRepository repository;

    @Override
    @Transactional
    public List<AcessoSistema> conceder(Pedido pedido, LocalDateTime dataAprovacao) {
        List<AcessoSistema> criados = new ArrayList<>();
        for (ItemPedido item : pedido.getItens()) {
            if (repository.findByItemPedido(item.getId()).isPresent()) {
                continue;
            }

            LocalDateTime dataInicio = dataAprovacao;
            AcessoSistema ultimo = repository
                    .findUltimoDoPlano(pedido.getComprador().getId(), item.getPlano().getId())
                    .orElse(null);
            if (ultimo != null && ultimo.getDataFim() != null && ultimo.getDataFim().isAfter(dataInicio)) {
                dataInicio = ultimo.getDataFim();
            }

            long duracaoDias = (long) item.getQuantidade() * item.getDuracaoDiasUnitario();
            AcessoSistema acesso = new AcessoSistema();
            acesso.setUsuario(pedido.getComprador());
            acesso.setPlano(item.getPlano());
            acesso.setItemPedido(item);
            acesso.setDataInicio(dataInicio);
            acesso.setDataFim(dataInicio.plusDays(duracaoDias));
            acesso.setAtivo(true);
            repository.persist(acesso);
            criados.add(acesso);
        }
        return criados;
    }

    @Override
    public List<AcessoSistema> listarDoUsuario(Long usuarioId) {
        return repository.findByUsuario(usuarioId);
    }

    @Override
    public List<AcessoSistema> listarTodos() {
        return repository.find("order by dataInicio desc").list();
    }
}
