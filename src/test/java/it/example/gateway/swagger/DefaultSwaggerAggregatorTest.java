package it.example.gateway.swagger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DefaultSwaggerAggregatorTest {

    private DefaultSwaggerAggregator aggregator;

    @BeforeEach
    void setUp() {
        aggregator = new DefaultSwaggerAggregator();
    }

    @Test
    void shouldMergePathsFromMultipleSpecs() {
        Map<String, Object> spec1 = specWithPaths(Map.of("/strumenti/items", Map.of("get", Map.of())));
        Map<String, Object> spec2 = specWithPaths(Map.of("/utenti/users", Map.of("get", Map.of())));

        Map<String, Object> result = aggregator.aggregate(List.of(spec1, spec2));

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertTrue(paths.containsKey("/strumenti/items"), "deve contenere i path di spec1");
        assertTrue(paths.containsKey("/utenti/users"), "deve contenere i path di spec2");
    }

    @Test
    void shouldReturnValidOpenApiStructureForEmptySpecList() {
        Map<String, Object> result = aggregator.aggregate(List.of());

        assertNotNull(result);
        assertEquals("3.0.0", result.get("openapi"), "deve dichiarare openapi 3.0.0");
        assertNotNull(result.get("info"), "deve avere un info block");
        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertNotNull(paths);
        assertTrue(paths.isEmpty(), "paths deve essere vuoto se non ci sono spec");
    }

    @Test
    void shouldIncludeGatewayInfoInAggregatedSpec() {
        Map<String, Object> result = aggregator.aggregate(List.of());

        Map<?, ?> info = (Map<?, ?>) result.get("info");
        assertNotNull(info.get("title"), "info deve avere un title");
        assertNotNull(info.get("version"), "info deve avere una version");
    }

    @Test
    void shouldHandleSingleSpec() {
        Map<String, Object> spec = specWithPaths(Map.of("/strumenti/items", Map.of()));

        Map<String, Object> result = aggregator.aggregate(List.of(spec));

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertEquals(1, paths.size());
        assertTrue(paths.containsKey("/strumenti/items"));
    }

    @Test
    void shouldPreservePathOperationsDuringMerge() {
        Map<String, Object> getOp = Map.of("summary", "lista items");
        Map<String, Object> spec = specWithPaths(Map.of("/strumenti/items", Map.of("get", getOp)));

        Map<String, Object> result = aggregator.aggregate(List.of(spec));

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        Map<?, ?> itemsPath = (Map<?, ?>) paths.get("/strumenti/items");
        assertEquals(getOp, itemsPath.get("get"), "le operazioni devono essere preservate");
    }

    @Test
    void shouldSkipSpecsWithNullPaths() {
        Map<String, Object> specWithoutPaths = new HashMap<>();
        specWithoutPaths.put("openapi", "3.0.0");
        Map<String, Object> specWithPaths = specWithPaths(Map.of("/strumenti/items", Map.of()));

        Map<String, Object> result = aggregator.aggregate(List.of(specWithoutPaths, specWithPaths));

        Map<?, ?> paths = (Map<?, ?>) result.get("paths");
        assertEquals(1, paths.size());
        assertTrue(paths.containsKey("/strumenti/items"));
    }

    // -------------------------------------------------------------------------

    private Map<String, Object> specWithPaths(Map<String, Object> paths) {
        Map<String, Object> spec = new HashMap<>();
        spec.put("openapi", "3.0.0");
        spec.put("paths", new HashMap<>(paths));
        return spec;
    }
}
