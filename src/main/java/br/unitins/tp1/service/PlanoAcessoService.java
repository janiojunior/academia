package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.PlanoAcesso;

public interface PlanoAcessoService {

    PlanoAcesso create(PlanoAcesso plano);

    PlanoAcesso update(Long id, PlanoAcesso plano);

    PlanoAcesso alterarAtivo(Long id, boolean ativo);

    PlanoAcesso findById(Long id);

    List<PlanoAcesso> findAll();

    List<PlanoAcesso> findAtivos();
}
