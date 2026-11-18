package br.unitins.tp1.resource;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.CriarUsuarioDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.Pessoa;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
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

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AutenticacaoResource {

    @Inject
    UsuarioService usuarioService;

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
            usuario.getPerfis(),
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

        usuarioService.alterarSenha(usuarioId, dto.senhaAtual(), dto.novaSenha());
        return Response.ok("Senha alterada com sucesso").build();
    }

    @POST
    @Path("/usuarios")
    @RolesAllowed("ADM")
    public Response criarUsuario(@Valid CriarUsuarioDTO dto) {
        Usuario usuario = usuarioService.criarUsuario(
                dto.login(),
                dto.senha(),
                dto.pessoaId(),
                dto.perfis(),
                dto.pacienteId(),
                dto.psicologoId());

        Pessoa pessoa = usuario.getPessoa();
        UsuarioResponseDTO response = new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getLogin(),
                pessoa.getNome(),
                pessoa.getEmail(),
                pessoa.getCpf(),
                usuario.getPerfis());
        return Response.status(Response.Status.CREATED).entity(response).build();
    }
}
