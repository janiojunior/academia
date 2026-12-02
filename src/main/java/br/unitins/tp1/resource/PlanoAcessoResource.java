package br.unitins.tp1.resource;

import br.unitins.tp1.dto.AlterarAtivoDTO;
import br.unitins.tp1.dto.PlanoAcessoDTO;
import br.unitins.tp1.dto.PlanoAcessoResponseDTO;
import br.unitins.tp1.model.PlanoAcesso;
import br.unitins.tp1.service.PlanoAcessoService;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/planos-acesso")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"ADM", "PSICO", "PACIENTE", "ATENDENTE"})
public class PlanoAcessoResource {

    @Inject
    PlanoAcessoService service;

    @Inject
    SecurityIdentity identity;

    @GET
    public Response listar() {
        var planos = podeGerenciar() ? service.findAll() : service.findAtivos();
        return Response.ok(planos.stream().map(PlanoAcessoResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        PlanoAcesso plano = service.findById(id);
        if (!podeGerenciar() && !Boolean.TRUE.equals(plano.getAtivo())) {
            throw new NotFoundException("Plano de acesso nao encontrado.");
        }
        return Response.ok(PlanoAcessoResponseDTO.fromEntity(plano)).build();
    }

    @POST
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response criar(@Valid PlanoAcessoDTO dto) {
        PlanoAcesso plano = service.create(toEntity(dto));
        return Response.status(Response.Status.CREATED)
                .entity(PlanoAcessoResponseDTO.fromEntity(plano))
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response atualizar(@PathParam("id") Long id, @Valid PlanoAcessoDTO dto) {
        return Response.ok(PlanoAcessoResponseDTO.fromEntity(service.update(id, toEntity(dto)))).build();
    }

    @PATCH
    @Path("/{id}/ativo")
    @RolesAllowed({"ADM", "ATENDENTE"})
    public Response alterarAtivo(@PathParam("id") Long id, @Valid AlterarAtivoDTO dto) {
        return Response.ok(
                PlanoAcessoResponseDTO.fromEntity(service.alterarAtivo(id, dto.ativo()))).build();
    }

    private boolean podeGerenciar() {
        return identity.hasRole("ADM") || identity.hasRole("ATENDENTE");
    }

    private PlanoAcesso toEntity(PlanoAcessoDTO dto) {
        PlanoAcesso plano = new PlanoAcesso();
        plano.setNome(dto.nome());
        plano.setDescricao(dto.descricao());
        plano.setValor(dto.valor());
        plano.setDuracaoDias(dto.duracaoDias());
        plano.setAtivo(dto.ativo());
        return plano;
    }
}
