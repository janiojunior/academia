package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Psicologo;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.repository.PsicologoRepository;
import br.unitins.tp1.repository.PessoaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class PsicologoServiceImpl implements PsicologoService {

    @Inject
    PsicologoRepository repository;

    @Inject
    PessoaRepository pessoaRepository;

    @Override
    @Transactional
    public Psicologo create(Psicologo psicologo) {
        psicologo.setPessoa(resolverPessoa(psicologo.getPessoa()));
        repository.persist(psicologo);
        return psicologo;
    }

    @Override
    @Transactional
    public void update(Long id, Psicologo psicologo) {
        Psicologo novoPsicologo = repository.findById(id);
        if (novoPsicologo == null) {
            throw new NotFoundException("Psicologo nao encontrado.");
        }
        Pessoa pessoa;
        if (psicologo.getPessoa().getId() == null) {
            pessoa = novoPsicologo.getPessoa();
            pessoa.setNome(psicologo.getPessoa().getNome());
            pessoa.setCpf(psicologo.getPessoa().getCpf());
            pessoa.setEmail(psicologo.getPessoa().getEmail());
        } else {
            pessoa = resolverPessoa(psicologo.getPessoa());
        }
        novoPsicologo.setPessoa(pessoa);
        novoPsicologo.setCrp(psicologo.getCrp());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Psicologo nao encontrado.");
        }
    }

    @Override
    public Psicologo findById(Long id) {
        Psicologo psicologo = repository.findById(id);
        if (psicologo == null) {
            throw new NotFoundException("Psicologo nao encontrado.");
        }
        return psicologo;
    }

    @Override
    public List<Psicologo> findByNome(String nome) {
        return repository.findByNome(nome);
    }

    @Override
    public List<Psicologo> findAll() {
        return repository.listAll();
    }

    private Pessoa resolverPessoa(Pessoa pessoa) {
        if (pessoa.getId() == null) {
            return pessoa;
        }

        Pessoa pessoaExistente = pessoaRepository.findById(pessoa.getId());
        if (pessoaExistente == null) {
            throw new NotFoundException("Pessoa nao encontrada.");
        }
        return pessoaExistente;
    }
}