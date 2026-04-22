package it.example.gateway.swagger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PathPrefixOpenApiSpecRewriterTest {

    private PathPrefixOpenApiSpecRewriter rewriter;

    @BeforeEach
    void setUp() {
        rewriter = new PathPrefixOpenApiSpecRewriter();
    }

    @Test
    void shouldPrefixPathsWithServiceNameAfterStrippingBasePath() {
        Map<String, Object> spec = specWithPaths(Map.of(
                "/api/v1/strumenti/items", Map.of("get", Map.of()),
                "/api/v1/strumenti/items/{id}", Map.of("get", Map.of())
        ));

        Map<String, Object> result = rewriter.rewrite(spec, "strumenti", "/api/v1/strumenti", "http://localhost:9000");

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertTrue(paths.containsKey("/strumenti/items"), "deve contenere /strumenti/items");
        assertTrue(paths.containsKey("/strumenti/items/{id}"), "deve contenere /strumenti/items/{id}");
        assertFalse(paths.containsKey("/api/v1/strumenti/items"), "non deve contenere il path originale");
    }

    @Test
    void shouldMapRootResourcePathToServicePrefix() {
        Map<String, Object> spec = specWithPaths(Map.of(
                "/api/v1/strumenti", Map.of("get", Map.of())
        ));

        Map<String, Object> result = rewriter.rewrite(spec, "strumenti", "/api/v1/strumenti", "http://localhost:9000");

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertTrue(paths.containsKey("/strumenti"), "il path radice del servizio deve diventare /strumenti");
    }

    @Test
    void shouldRewriteServersToGatewayBaseUrl() {
        Map<String, Object> spec = new HashMap<>();
        spec.put("servers", List.of(Map.of("url", "http://localhost:9001")));
        spec.put("paths", new HashMap<>());

        Map<String, Object> result = rewriter.rewrite(spec, "strumenti", "", "http://localhost:9000");

        List<?> servers = (List<?>) result.get("servers");
        assertEquals(1, servers.size());
        assertEquals("http://localhost:9000", ((Map<?, ?>) servers.get(0)).get("url"));
    }

    @Test
    void shouldHandleSpecWithNoPaths() {
        Map<String, Object> spec = new HashMap<>();
        spec.put("openapi", "3.0.0");

        Map<String, Object> result = rewriter.rewrite(spec, "strumenti", "/api/v1/strumenti", "http://localhost:9000");

        assertNull(result.get("paths"), "paths assenti nella spec originale devono restare assenti");
    }

    @Test
    void shouldPrefixPathsWhenBasePathIsEmpty() {
        Map<String, Object> spec = specWithPaths(Map.of(
                "/items", Map.of("get", Map.of())
        ));

        Map<String, Object> result = rewriter.rewrite(spec, "strumenti", "", "http://localhost:9000");

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertTrue(paths.containsKey("/strumenti/items"), "deve aggiungere il prefisso anche senza base path da strippare");
    }

    @Test
    void shouldPreservePathOperationsAfterRewrite() {
        Map<String, Object> getOp = Map.of("summary", "lista items");
        Map<String, Object> spec = specWithPaths(Map.of(
                "/api/v1/strumenti/items", Map.of("get", getOp)
        ));

        Map<String, Object> result = rewriter.rewrite(spec, "strumenti", "/api/v1/strumenti", "http://localhost:9000");

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        Map<?, ?> itemsPath = (Map<?, ?>) paths.get("/strumenti/items");
        assertNotNull(itemsPath);
        assertEquals(getOp, itemsPath.get("get"), "le operazioni del path devono essere preservate");
    }

    // -------------------------------------------------------------------------

    private Map<String, Object> specWithPaths(Map<String, Object> paths) {
        Map<String, Object> spec = new HashMap<>();
        spec.put("openapi", "3.0.0");
        spec.put("paths", new HashMap<>(paths));
        return spec;
    }
}
