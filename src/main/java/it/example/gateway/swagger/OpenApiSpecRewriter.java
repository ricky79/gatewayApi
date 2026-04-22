package it.example.gateway.swagger;

import java.util.Map;

/**
 * Riscrive una specifica OpenAPI affinché i path riflettano il routing del gateway:
 * - stripping del base path del backend
 * - prefissazione con il nome del servizio
 * - aggiornamento dei server alla URL del gateway
 */
public interface OpenApiSpecRewriter {

    /**
     * @param spec             la specifica originale del backend
     * @param servicePrefix    nome del servizio (es. "strumenti")
     * @param backendBasePath  path base da rimuovere dai path della spec (es. "/api/v1/strumenti")
     * @param gatewayBaseUrl   URL base del gateway (es. "http://localhost:9000")
     * @return nuova spec con path e server riscritti
     */
    Map<String, Object> rewrite(Map<String, Object> spec,
                                String servicePrefix,
                                String backendBasePath,
                                String gatewayBaseUrl);
}
