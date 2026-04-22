package it.example.gateway.swagger;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class DefaultSwaggerAggregator implements SwaggerAggregator {

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> aggregate(List<Map<String, Object>> specs) {
        Map<String, Object> aggregated = new LinkedHashMap<>();
        aggregated.put("openapi", "3.0.0");
        aggregated.put("info", Map.of("title", "Gateway API", "version", "1.0.0"));

        Map<String, Object> mergedPaths = new LinkedHashMap<>();
        for (Map<String, Object> spec : specs) {
            Map<String, Object> paths = (Map<String, Object>) spec.get("paths");
            if (paths != null) {
                mergedPaths.putAll(paths);
            }
        }
        aggregated.put("paths", mergedPaths);

        return aggregated;
    }
}
