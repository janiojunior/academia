package br.unitins.tp1.resource;

import java.time.LocalDateTime;

import br.unitins.tp1.dto.AcessoSistemaResponseDTO;
import br.unitins.tp1.model.AcessoSistema;
import br.unitins.tp1.service.AcessoSistemaService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/acessos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "PSICO", "PACIENTE", "ATENDENTE"})
public class AcessoSistemaResource {

    @Inject
    AcessoSistemaService service;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @GET
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response listar(@jakarta.ws.rs.QueryParam("vigentes") Boolean vigentes) {
        var acessos = service.listarTodos().stream();
        LocalDateTime momento = LocalDateTime.now();
        if (Boolean.TRUE.equals(vigentes)) {
            acessos = acessos.filter(acesso -> acesso.estaAtivoEm(momento));
        }
        return Response.ok(acessos.map(acesso -> toResponse(acesso, momento)).toList()).build();
    }

    @GET
    @Path("/me")
    public Response listarMeus(@jakarta.ws.rs.QueryParam("vigentes") Boolean vigentes) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        var acessos = service.listarDoUsuario(usuarioId).stream();
        LocalDateTime momento = LocalDateTime.now();
        if (Boolean.TRUE.equals(vigentes)) {
            acessos = acessos.filter(acesso -> acesso.estaAtivoEm(momento));
        }
        return Response.ok(acessos.map(acesso -> toResponse(acesso, momento)).toList()).build();
    }

    private AcessoSistemaResponseDTO toResponse(AcessoSistema acesso, LocalDateTime momento) {
        return AcessoSistemaResponseDTO.fromEntity(acesso, momento);
    }
}
