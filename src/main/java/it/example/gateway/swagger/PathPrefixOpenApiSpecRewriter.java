package it.example.gateway.swagger;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class PathPrefixOpenApiSpecRewriter implements OpenApiSpecRewriter {

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> rewrite(Map<String, Object> spec,
                                       String servicePrefix,
                                       String backendBasePath,
                                       String gatewayBaseUrl) {
        Map<String, Object> result = new LinkedHashMap<>(spec);

        result.put("servers", List.of(Map.of("url", gatewayBaseUrl)));

        Map<String, Object> originalPaths = (Map<String, Object>) spec.get("paths");
        if (originalPaths != null) {
            Map<String, Object> rewrittenPaths = new LinkedHashMap<>();
            for (Map.Entry<String, Object> entry : originalPaths.entrySet()) {
                String rewrittenPath = rewritePath(entry.getKey(), servicePrefix, backendBasePath);
                rewrittenPaths.put(rewrittenPath, entry.getValue());
            }
            result.put("paths", rewrittenPaths);
        }

        return result;
    }

    private String rewritePath(String originalPath, String servicePrefix, String backendBasePath) {
        String pathRelativeToService = originalPath;

        if (!backendBasePath.isEmpty() && originalPath.startsWith(backendBasePath)) {
            pathRelativeToService = originalPath.substring(backendBasePath.length());
        }

        if (pathRelativeToService.isEmpty() || pathRelativeToService.equals("/")) {
            return "/" + servicePrefix;
        }

        if (!pathRelativeToService.startsWith("/")) {
            pathRelativeToService = "/" + pathRelativeToService;
        }

        return "/" + servicePrefix + pathRelativeToService;
    }
}
