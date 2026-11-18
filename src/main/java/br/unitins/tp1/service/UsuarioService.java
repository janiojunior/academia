package br.unitins.tp1.service;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

import br.unitins.tp1.model.Paciente;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.model.Psicologo;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.PacienteRepository;
import br.unitins.tp1.repository.PessoaRepository;
import br.unitins.tp1.repository.PsicologoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ClientErrorException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PessoaRepository pessoaRepository;

    @Inject
    PacienteRepository pacienteRepository;

    @Inject
    PsicologoRepository psicologoRepository;

    @Inject
    TokenService tokenService;

    public Usuario autenticar(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new BadRequestException("Login ou senha inválidos"));

        if (!Usuario.validarSenha(senha, usuario.getSenha())) {
            throw new BadRequestException("Login ou senha inválidos");
        }

        return usuario;
    }

    public String gerarToken(Usuario usuario) {
        String[] perfis = usuario.getPerfis().stream()
                .map(Perfil::name)
                .toArray(String[]::new);
        
        return tokenService.gerarToken(usuario.getId(), usuario.getLogin(), perfis);
    }

    @Transactional
    public Usuario criar(Usuario usuario) {
        usuario.setSenha(Usuario.gerarHash(usuario.getSenha()));
        usuarioRepository.persist(usuario);
        return usuario;
    }

    @Transactional
    public Usuario criarUsuario(String login, String senha, Long pessoaId, Set<String> perfisSolicitados,
            Long pacienteId, Long psicologoId) {
        if (usuarioRepository.findByLogin(login).isPresent()) {
            throw new ClientErrorException("Já existe um usuário com esse login", Response.Status.CONFLICT);
        }

        Pessoa pessoa = pessoaRepository.findById(pessoaId);
        if (pessoa == null) {
            throw new NotFoundException("Pessoa não encontrada");
        }

        EnumSet<Perfil> perfis = EnumSet.noneOf(Perfil.class);
        for (String perfilSolicitado : perfisSolicitados) {
            if (perfilSolicitado == null || perfilSolicitado.isBlank()) {
                throw new BadRequestException("Perfil inválido");
            }

            try {
                perfis.add(Perfil.valueOf(perfilSolicitado.trim().toUpperCase(Locale.ROOT)));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Perfil inválido: " + perfilSolicitado);
            }
        }

        validarAssociacaoPaciente(pessoa, perfis, pacienteId);
        validarAssociacaoPsicologo(pessoa, perfis, psicologoId);

        Usuario usuario = new Usuario();
        usuario.setLogin(login);
        usuario.setSenha(senha);
        usuario.setPessoa(pessoa);
        usuario.setPerfis(perfis);
        return criar(usuario);
    }

    private void validarAssociacaoPaciente(Pessoa pessoa, Set<Perfil> perfis, Long pacienteId) {
        if (!perfis.contains(Perfil.PACIENTE)) {
            if (pacienteId != null) {
                throw new BadRequestException("pacienteId só pode ser informado com o perfil PACIENTE");
            }
            return;
        }

        if (pacienteId == null) {
            throw new BadRequestException("Informe pacienteId para o perfil PACIENTE");
        }

        Paciente paciente = pacienteRepository.findById(pacienteId);
        if (paciente == null) {
            throw new NotFoundException("Paciente não encontrado");
        }
        if (paciente.getPessoa() == null || !pessoa.getId().equals(paciente.getPessoa().getId())) {
            throw new BadRequestException("O paciente informado não pertence à pessoa do usuário");
        }
    }

    private void validarAssociacaoPsicologo(Pessoa pessoa, Set<Perfil> perfis, Long psicologoId) {
        if (!perfis.contains(Perfil.PSICO)) {
            if (psicologoId != null) {
                throw new BadRequestException("psicologoId só pode ser informado com o perfil PSICO");
            }
            return;
        }

        if (psicologoId == null) {
            throw new BadRequestException("Informe psicologoId para o perfil PSICO");
        }

        Psicologo psicologo = psicologoRepository.findById(psicologoId);
        if (psicologo == null) {
            throw new NotFoundException("Psicólogo não encontrado");
        }
        if (psicologo.getPessoa() == null || !pessoa.getId().equals(psicologo.getPessoa().getId())) {
            throw new BadRequestException("O psicólogo informado não pertence à pessoa do usuário");
        }
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario usuarioAtualizado) {
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }

        usuario.setLogin(usuarioAtualizado.getLogin());
        usuario.setPerfis(usuarioAtualizado.getPerfis());
        
        if (usuarioAtualizado.getSenha() != null && !usuarioAtualizado.getSenha().isEmpty()) {
            usuario.setSenha(Usuario.gerarHash(usuarioAtualizado.getSenha()));
        }

        usuarioRepository.persist(usuario);
        return usuario;
    }

    @Transactional
    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }

    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    public Usuario buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login)
                .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }

    public Usuario obterUsuarioById(Long id) {
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }

    @Transactional
    public void alterarSenha(Long usuarioId, String senhaAtual, String novaSenha) {
        Usuario usuario = obterUsuarioById(usuarioId);
        
        if (!Usuario.validarSenha(senhaAtual, usuario.getSenha())) {
            throw new BadRequestException("Senha atual inválida");
        }
        
        if (senhaAtual.equals(novaSenha)) {
            throw new BadRequestException("Nova senha não pode ser igual à senha atual");
        }
        
        usuario.setSenha(Usuario.gerarHash(novaSenha));
        usuarioRepository.persist(usuario);
    }
}
