package br.unitins.tp1.service;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class UsuarioService {

    @Inject
    UsuarioRepository usuarioRepository;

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
