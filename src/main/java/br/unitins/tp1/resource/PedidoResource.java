package br.unitins.tp1.resource;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.PagamentoService;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "PSICO", "PACIENTE", "ATENDENTE"})
public class PedidoResource {

    @Inject
    PedidoService pedidoService;

    @Inject
    PagamentoService pagamentoService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @Inject
    SecurityIdentity identity;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response criar(@Valid CriarPedidoDTO dto) {
        Usuario usuario = usuarioAutenticadoService.obter();
        return Response.status(Response.Status.CREATED)
                .entity(PedidoResponseDTO.fromEntity(pedidoService.criar(usuario.getId(), dto)))
                .build();
    }

    @GET
    @Path("/me")
    public Response listarMeus() {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        return Response.ok(pedidoService.listarDoComprador(usuarioId).stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response listar(@QueryParam("status") StatusPedido status) {
        return Response.ok(pedidoService.listarTodos(status).stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        return Response.ok(PedidoResponseDTO.fromEntity(
                pedidoService.buscarVisivel(id, usuarioId, podeGerenciar()))).build();
    }

    @POST
    @Path("/{id}/cancelar")
    public Response cancelar(@PathParam("id") Long id) {
        Long usuarioId = usuarioAutenticadoService.obter().getId();
        return Response.ok(PedidoResponseDTO.fromEntity(
                pedidoService.cancelar(id, usuarioId, podeGerenciar()))).build();
    }

    @POST
    @Path("/{id}/pagamentos/aprovar")
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response aprovarPagamento(@PathParam("id") Long id) {
        return Response.ok(PedidoResponseDTO.fromEntity(pagamentoService.aprovar(id))).build();
    }

    @POST
    @Path("/{id}/pagamentos/recusar")
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response recusarPagamento(@PathParam("id") Long id) {
        return Response.ok(PedidoResponseDTO.fromEntity(pagamentoService.recusar(id))).build();
    }

    private boolean podeGerenciar() {
        return identity.hasRole("ADM") || identity.hasRole("ATENDENTE");
    }
}
