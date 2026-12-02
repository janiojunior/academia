package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.PlanoAcesso;
import br.unitins.tp1.repository.PlanoAcessoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class PlanoAcessoServiceImpl implements PlanoAcessoService {

    @Inject
    PlanoAcessoRepository repository;

    @Override
    @Transactional
    public PlanoAcesso create(PlanoAcesso plano) {
        plano.setId(null);
        plano.setAtivo(plano.getAtivo() == null ? true : plano.getAtivo());
        repository.persist(plano);
        return plano;
    }

    @Override
    @Transactional
    public PlanoAcesso update(Long id, PlanoAcesso plano) {
        PlanoAcesso existente = findById(id);
        existente.setNome(plano.getNome());
        existente.setDescricao(plano.getDescricao());
        existente.setDuracaoDias(plano.getDuracaoDias());
        existente.setValor(plano.getValor());
        if (plano.getAtivo() != null) {
            existente.setAtivo(plano.getAtivo());
        }
        return existente;
    }

    @Override
    @Transactional
    public PlanoAcesso alterarAtivo(Long id, boolean ativo) {
        PlanoAcesso plano = findById(id);
        plano.setAtivo(ativo);
        return plano;
    }

    @Override
    public PlanoAcesso findById(Long id) {
        PlanoAcesso plano = repository.findById(id);
        if (plano == null) {
            throw new NotFoundException("Plano de acesso nao encontrado.");
        }
        return plano;
    }

    @Override
    public List<PlanoAcesso> findAll() {
        return repository.listAll();
    }

    @Override
    public List<PlanoAcesso> findAtivos() {
        return repository.findAtivos();
    }
}
