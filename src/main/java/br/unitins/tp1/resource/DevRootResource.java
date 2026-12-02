package br.unitins.tp1.resource;

import java.net.URI;

import io.quarkus.arc.profile.IfBuildProfile;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/")
@PermitAll
@IfBuildProfile("dev")
public class DevRootResource {

    @GET
    public Response redirectToDevUi() {
        return Response.temporaryRedirect(URI.create("/q/dev/")).build();
    }
}
