package it.example.gateway.swagger;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;

@QuarkusTest
class SwaggerMirrorResourceTest {

    @InjectMock
    SwaggerContractRegistry registry;

    @Test
    void getAggregatedSpec_shouldReturn200WithOpenApiStructure() {
        Map<String, Object> aggregated = aggregatedSpec();
        when(registry.getAggregatedSpec()).thenReturn(aggregated);

        given()
                .when().get("/q/openapi")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("openapi", equalTo("3.0.0"))
                .body("info.title", equalTo("Gateway API"));
    }

    @Test
    void getSpecForService_shouldReturn200WhenServiceExists() {
        Map<String, Object> serviceSpec = aggregatedSpec();
        when(registry.getRewrittenSpecForService("strumenti")).thenReturn(Optional.of(serviceSpec));

        given()
                .when().get("/q/openapi/strumenti")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("openapi", equalTo("3.0.0"));
    }

    @Test
    void getSpecForService_shouldReturn404WhenServiceNotConfigured() {
        when(registry.getRewrittenSpecForService("sconosciuto")).thenReturn(Optional.empty());

        given()
                .when().get("/q/openapi/sconosciuto")
                .then()
                .statusCode(404)
                .contentType(ContentType.JSON)
                .body("error", containsString("sconosciuto"));
    }

    @Test
    void getAggregatedSpec_shouldReturn200EvenWithEmptyPaths() {
        Map<String, Object> emptySpec = new LinkedHashMap<>();
        emptySpec.put("openapi", "3.0.0");
        emptySpec.put("info", Map.of("title", "Gateway API", "version", "1.0.0"));
        emptySpec.put("paths", Map.of());
        when(registry.getAggregatedSpec()).thenReturn(emptySpec);

        given()
                .when().get("/q/openapi")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON);
    }

    // -------------------------------------------------------------------------

    private Map<String, Object> aggregatedSpec() {
        Map<String, Object> spec = new LinkedHashMap<>();
        spec.put("openapi", "3.0.0");
        spec.put("info", Map.of("title", "Gateway API", "version", "1.0.0"));
        spec.put("paths", Map.of("/strumenti/items", Map.of("get", Map.of())));
        return spec;
    }
}
