package br.unitins.tp1.resource;

import java.net.URI;

import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/")
@PermitAll
public class DevRootResource {

    @GET
    public Response redirectToSwaggerUi() {
        return Response.temporaryRedirect(URI.create("/swagger-ui/")).build();
    }
}
