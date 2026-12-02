package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.PlanoAcesso;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PlanoAcessoRepository implements PanacheRepository<PlanoAcesso> {

    public List<PlanoAcesso> findAtivos() {
        return list("ativo = true order by nome");
    }

}
