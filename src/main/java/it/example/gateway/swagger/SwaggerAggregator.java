package it.example.gateway.swagger;

import java.util.List;
import java.util.Map;

/**
 * Aggrega più specifiche OpenAPI (già riscritte per il gateway) in un'unica spec unificata.
 */
public interface SwaggerAggregator {

    Map<String, Object> aggregate(List<Map<String, Object>> specs);
}
