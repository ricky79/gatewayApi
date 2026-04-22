package it.example.gateway.swagger;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@ApplicationScoped
public class HttpSwaggerContractLoader implements SwaggerContractLoader {

    private static final Logger LOG = Logger.getLogger(HttpSwaggerContractLoader.class);

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    @Inject
    ObjectMapper objectMapper;

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> load(String url) throws IOException, InterruptedException {
        LOG.infof("Caricamento spec OpenAPI da: %s", url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Errore nel caricamento della spec OpenAPI da " + url + ": HTTP " + response.statusCode());
        }

        return objectMapper.readValue(response.body(), Map.class);
    }
}
