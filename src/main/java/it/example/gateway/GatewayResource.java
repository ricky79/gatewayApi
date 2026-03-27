package it.example.gateway;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Path("/")
public class GatewayResource {

    private static final Logger LOG = Logger.getLogger(GatewayResource.class);

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private static final Set<String> EXCLUDED_HEADERS = Set.of(
            "host", "content-length", "connection", "transfer-encoding"
    );

    @ConfigProperty(name = "gateway.routes")
    Map<String, String> routes;

    @GET
    @Path("{path: .+}")
    public Response get(@PathParam("path") String path,
                        @Context UriInfo uriInfo,
                        @Context HttpHeaders headers) throws IOException, InterruptedException {
        return proxy("GET", path, uriInfo, headers, null);
    }

    @POST
    @Path("{path: .+}")
    public Response post(@PathParam("path") String path,
                         @Context UriInfo uriInfo,
                         @Context HttpHeaders headers,
                         byte[] body) throws IOException, InterruptedException {
        return proxy("POST", path, uriInfo, headers, body);
    }

    @PUT
    @Path("{path: .+}")
    public Response put(@PathParam("path") String path,
                        @Context UriInfo uriInfo,
                        @Context HttpHeaders headers,
                        byte[] body) throws IOException, InterruptedException {
        return proxy("PUT", path, uriInfo, headers, body);
    }

    @PATCH
    @Path("{path: .+}")
    public Response patch(@PathParam("path") String path,
                          @Context UriInfo uriInfo,
                          @Context HttpHeaders headers,
                          byte[] body) throws IOException, InterruptedException {
        return proxy("PATCH", path, uriInfo, headers, body);
    }

    @DELETE
    @Path("{path: .+}")
    public Response delete(@PathParam("path") String path,
                           @Context UriInfo uriInfo,
                           @Context HttpHeaders headers) throws IOException, InterruptedException {
        return proxy("DELETE", path, uriInfo, headers, null);
    }

    private Response proxy(String method, String path, UriInfo uriInfo,
                           HttpHeaders headers, byte[] body)
            throws IOException, InterruptedException {

        // Primo segmento del path = nome servizio (es. "strumenti", "utenti")
        String[] parts = path.split("/", 2);
        String service = parts[0];
        String subPath = parts.length > 1 ? "/" + parts[1] : "";

        String backendBase = routes.get(service);
        if (backendBase == null) {
            LOG.warnf("Route non trovata per servizio: %s", service);
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Nessuna route configurata per: " + service + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        String rawQuery = uriInfo.getRequestUri().getRawQuery();
        String targetUrl = backendBase + subPath + (rawQuery != null ? "?" + rawQuery : "");

        logRequest(method, targetUrl, headers, body);

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl));

        // Propagazione degli header della richiesta
        for (Map.Entry<String, List<String>> entry : headers.getRequestHeaders().entrySet()) {
            if (!EXCLUDED_HEADERS.contains(entry.getKey().toLowerCase())) {
                for (String value : entry.getValue()) {
                    requestBuilder.header(entry.getKey(), value);
                }
            }
        }

        HttpRequest.BodyPublisher publisher = (body != null && body.length > 0)
                ? HttpRequest.BodyPublishers.ofByteArray(body)
                : HttpRequest.BodyPublishers.noBody();

        requestBuilder.method(method, publisher);

        HttpResponse<byte[]> backendResponse = HTTP_CLIENT.send(
                requestBuilder.build(), HttpResponse.BodyHandlers.ofByteArray());

        logResponse(backendResponse);

        Response.ResponseBuilder rb = Response.status(backendResponse.statusCode())
                .entity(backendResponse.body());

        // Propagazione degli header della risposta
        backendResponse.headers().map().forEach((name, values) -> {
            if (!EXCLUDED_HEADERS.contains(name.toLowerCase())) {
                values.forEach(v -> rb.header(name, v));
            }
        });

        return rb.build();
    }

    private void logRequest(String method, String targetUrl, HttpHeaders headers, byte[] body) {
        LOG.infof(">>> %s %s", method, targetUrl);
        if (isJson(headers.getMediaType()) && body != null && body.length > 0) {
            LOG.infof("    Request body: %s", new String(body, StandardCharsets.UTF_8));
        }
    }

    private void logResponse(HttpResponse<byte[]> response) {
        LOG.infof("<<< %d", response.statusCode());
        Optional<String> contentType = response.headers().firstValue("content-type");
        boolean jsonResponse = contentType.map(ct -> ct.contains("application/json")).orElse(false);
        if (jsonResponse && response.body() != null && response.body().length > 0) {
            LOG.infof("    Response body: %s", new String(response.body(), StandardCharsets.UTF_8));
        }
    }

    private boolean isJson(MediaType mediaType) {
        return mediaType != null && mediaType.isCompatible(MediaType.APPLICATION_JSON_TYPE);
    }
}


@Path("/")
public class GatewayResource {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    private static final Set<String> EXCLUDED_HEADERS = Set.of(
            "host", "content-length", "connection", "transfer-encoding"
    );

    @ConfigProperty(name = "gateway.routes")
    Map<String, String> routes;

    @GET
    @Path("{path: .+}")
    public Response get(@PathParam("path") String path,
                        @Context UriInfo uriInfo,
                        @Context HttpHeaders headers) throws IOException, InterruptedException {
        return proxy("GET", path, uriInfo, headers, null);
    }

    @POST
    @Path("{path: .+}")
    public Response post(@PathParam("path") String path,
                         @Context UriInfo uriInfo,
                         @Context HttpHeaders headers,
                         byte[] body) throws IOException, InterruptedException {
        return proxy("POST", path, uriInfo, headers, body);
    }

    @PUT
    @Path("{path: .+}")
    public Response put(@PathParam("path") String path,
                        @Context UriInfo uriInfo,
                        @Context HttpHeaders headers,
                        byte[] body) throws IOException, InterruptedException {
        return proxy("PUT", path, uriInfo, headers, body);
    }

    @PATCH
    @Path("{path: .+}")
    public Response patch(@PathParam("path") String path,
                          @Context UriInfo uriInfo,
                          @Context HttpHeaders headers,
                          byte[] body) throws IOException, InterruptedException {
        return proxy("PATCH", path, uriInfo, headers, body);
    }

    @DELETE
    @Path("{path: .+}")
    public Response delete(@PathParam("path") String path,
                           @Context UriInfo uriInfo,
                           @Context HttpHeaders headers) throws IOException, InterruptedException {
        return proxy("DELETE", path, uriInfo, headers, null);
    }

    private Response proxy(String method, String path, UriInfo uriInfo,
                           HttpHeaders headers, byte[] body)
            throws IOException, InterruptedException {

        // Primo segmento del path = nome servizio (es. "strumenti", "utenti")
        String[] parts = path.split("/", 2);
        String service = parts[0];
        String subPath = parts.length > 1 ? "/" + parts[1] : "";

        String backendBase = routes.get(service);
        if (backendBase == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Nessuna route configurata per: " + service + "\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }

        String rawQuery = uriInfo.getRequestUri().getRawQuery();
        String targetUrl = backendBase + subPath + (rawQuery != null ? "?" + rawQuery : "");

        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                .uri(URI.create(targetUrl));

        // Propagazione degli header della richiesta
        for (Map.Entry<String, List<String>> entry : headers.getRequestHeaders().entrySet()) {
            if (!EXCLUDED_HEADERS.contains(entry.getKey().toLowerCase())) {
                for (String value : entry.getValue()) {
                    requestBuilder.header(entry.getKey(), value);
                }
            }
        }

        HttpRequest.BodyPublisher publisher = (body != null && body.length > 0)
                ? HttpRequest.BodyPublishers.ofByteArray(body)
                : HttpRequest.BodyPublishers.noBody();

        requestBuilder.method(method, publisher);

        HttpResponse<byte[]> backendResponse = HTTP_CLIENT.send(
                requestBuilder.build(), HttpResponse.BodyHandlers.ofByteArray());

        Response.ResponseBuilder rb = Response.status(backendResponse.statusCode())
                .entity(backendResponse.body());

        // Propagazione degli header della risposta
        backendResponse.headers().map().forEach((name, values) -> {
            if (!EXCLUDED_HEADERS.contains(name.toLowerCase())) {
                values.forEach(v -> rb.header(name, v));
            }
        });

        return rb.build();
    }
}
