package it.example.gateway.swagger;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Carica e mette in cache le specifiche OpenAPI per ciascun servizio configurato
 * con la property {@code gateway.swagger-docs.<servizio>}.
 * Le spec vengono caricate pigramente alla prima richiesta e poi tenute in cache.
 */
@ApplicationScoped
public class SwaggerContractRegistry {

    private static final Logger LOG = Logger.getLogger(SwaggerContractRegistry.class);

    @Inject
    SwaggerContractLoader contractLoader;

    @Inject
    OpenApiSpecRewriter specRewriter;

    @Inject
    SwaggerAggregator swaggerAggregator;

    @ConfigProperty(name = "gateway.swagger-docs")
    Optional<Map<String, String>> swaggerDocs;

    @ConfigProperty(name = "gateway.routes")
    Map<String, String> routes;

    @ConfigProperty(name = "quarkus.http.port", defaultValue = "9000")
    int gatewayPort;

    // Usa Optional come valore per distinguere "non configurato" da "caricamento fallito"
    private final ConcurrentHashMap<String, Optional<Map<String, Object>>> specsCache =
            new ConcurrentHashMap<>();

    /**
     * Restituisce la spec OpenAPI riscritta per il gateway relativa al servizio richiesto,
     * oppure {@link Optional#empty()} se il servizio non ha swagger-docs configurati
     * o se il caricamento è fallito.
     */
    public Optional<Map<String, Object>> getRewrittenSpecForService(String service) {
        return specsCache.computeIfAbsent(service, this::loadAndRewrite);
    }

    /**
     * Restituisce la spec aggregata di tutti i servizi con swagger-docs configurati.
     */
    public Map<String, Object> getAggregatedSpec() {
        List<Map<String, Object>> specs = new ArrayList<>();
        swaggerDocs.ifPresent(docs ->
                docs.keySet().forEach(service ->
                        getRewrittenSpecForService(service).ifPresent(specs::add)));
        return swaggerAggregator.aggregate(specs);
    }

    // -------------------------------------------------------------------------

    private Optional<Map<String, Object>> loadAndRewrite(String service) {
        if (swaggerDocs.isEmpty() || !swaggerDocs.get().containsKey(service)) {
            return Optional.empty();
        }

        String swaggerUrl = swaggerDocs.get().get(service);
        String backendBaseUrl = routes.get(service);

        try {
            Map<String, Object> rawSpec = contractLoader.load(swaggerUrl);
            String backendBasePath = extractPath(backendBaseUrl);
            String gatewayBaseUrl = "http://localhost:" + gatewayPort;
            return Optional.of(specRewriter.rewrite(rawSpec, service, backendBasePath, gatewayBaseUrl));
        } catch (Exception e) {
            LOG.warnf("Impossibile caricare la spec OpenAPI per il servizio '%s' da '%s': %s",
                    service, swaggerUrl, e.getMessage());
            return Optional.empty();
        }
    }

    private String extractPath(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        try {
            return URI.create(url).getPath();
        } catch (Exception e) {
            return "";
        }
    }
}
