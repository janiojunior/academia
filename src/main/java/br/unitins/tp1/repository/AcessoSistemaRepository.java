package br.unitins.tp1.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import br.unitins.tp1.model.AcessoSistema;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AcessoSistemaRepository implements PanacheRepository<AcessoSistema> {

    public List<AcessoSistema> findByUsuario(Long usuarioId) {
        return list("usuario.id = ?1 order by dataInicio", usuarioId);
    }

    public List<AcessoSistema> findAtivos(Long usuarioId, LocalDateTime momento) {
        return list("""
                usuario.id = ?1 and ativo = true
                and dataInicio <= ?2 and (dataFim is null or dataFim > ?2)
                order by dataInicio
                """, usuarioId, momento);
    }

    public Optional<AcessoSistema> findUltimoDoPlano(Long usuarioId, Long planoId) {
        return find("""
                usuario.id = ?1 and plano.id = ?2
                order by dataFim desc
                """, usuarioId, planoId).firstResultOptional();
    }

    public Optional<AcessoSistema> findByItemPedido(Long itemPedidoId) {
        return find("itemPedido.id = ?1", itemPedidoId).firstResultOptional();
    }
}
