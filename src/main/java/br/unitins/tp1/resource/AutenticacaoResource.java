package br.unitins.tp1.resource;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.service.UsuarioService;
import br.unitins.tp1.repository.PessoaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.jwt.JsonWebToken;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    @Inject
    UsuarioService usuarioService;
    
    @Inject
    PessoaRepository pessoaRepository;
    
    @Inject
    UsuarioRepository usuarioRepository;
    
    @Inject
    JsonWebToken jwt;

    @POST
    @Path("/login")
    @PermitAll
    public Response login(@Valid LoginDTO loginDTO) {
        Usuario usuario = usuarioService.autenticar(loginDTO.login(), loginDTO.senha());
        String token = usuarioService.gerarToken(usuario);
        
        TokenResponseDTO response = new TokenResponseDTO(
            token,
            usuario.getLogin(),
            usuario.getPerfis().stream().findFirst().orElse(null),
            usuario.getId()
        );
        
        return Response.ok(response).build();
    }
    
    @GET
    @Path("/me")
    @RolesAllowed({"ADM", "PSICO", "PACIENTE", "ATENDENTE"})
    public Response obterDadosUsuario() {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        Usuario usuario = usuarioService.obterUsuarioById(usuarioId);
        
        Pessoa pessoa = usuario.getPessoa();
        UsuarioResponseDTO response = new UsuarioResponseDTO(
            usuario.getId(),
            usuario.getLogin(),
            pessoa != null ? pessoa.getNome() : "",
            pessoa != null ? pessoa.getEmail() : "",
            pessoa != null ? pessoa.getCpf() : "",
            usuario.getPerfis()
        );
        
        return Response.ok(response).build();
    }
    
    @PUT
    @Path("/alterar-senha")
    @RolesAllowed({"ADM", "PSICO", "PACIENTE", "ATENDENTE"})
    public Response alterarSenha(@Valid AlterarSenhaDTO dto) {
        Long usuarioId = Long.valueOf(jwt.getSubject());
        
        try {
            usuarioService.alterarSenha(usuarioId, dto.senhaAtual(), dto.novaSenha());
            return Response.ok("Senha alterada com sucesso").build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
    
    @POST
    @Path("/criar-usuario-teste")
    @PermitAll
    @Transactional
    public Response criarUsuarioTeste(LoginDTO dto) {
        try {
            // Verifica se o usuário já existe
            Optional<Usuario> existente = usuarioRepository.findByLogin(dto.login());
            if (existente.isPresent()) {
                return Response.ok("Usuário já existe").build();
            }
            
            Pessoa pessoa = pessoaRepository.findById(1L);
            
            Usuario usuario = new Usuario();
            usuario.setLogin(dto.login());
            usuario.setSenha(Usuario.gerarHash(dto.senha()));
            usuario.setPessoa(pessoa);
            
            Set<Perfil> perfis = new HashSet<>();
            perfis.add(Perfil.ADM);
            usuario.setPerfis(perfis);
            
            usuarioService.criar(usuario);
            
            return Response.ok("Usuário criado com sucesso").build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }
}
