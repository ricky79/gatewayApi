package it.example.gateway.swagger;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.Map;

/**
 * Espone le specifiche OpenAPI aggregate e per singolo servizio.
 *
 * <ul>
 *   <li>{@code GET /q/openapi}            → spec aggregata di tutti i servizi configurati</li>
 *   <li>{@code GET /q/openapi/{service}}  → spec del singolo servizio riscritta per il gateway</li>
 * </ul>
 */
@Path("/q/openapi")
@Produces(MediaType.APPLICATION_JSON)
public class SwaggerMirrorResource {

    @Inject
    SwaggerContractRegistry registry;

    @GET
    public Response getAggregatedSpec() {
        return Response.ok(registry.getAggregatedSpec()).build();
    }

    @GET
    @Path("/{service}")
    public Response getSpecForService(@PathParam("service") String service) {
        return registry.getRewrittenSpecForService(service)
                .map(spec -> Response.ok(spec).build())
                .orElse(Response
                        .status(Response.Status.NOT_FOUND)
                        .entity(Map.of("error", "Nessuna swagger-docs configurata per il servizio: " + service))
                        .build());
    }
}
