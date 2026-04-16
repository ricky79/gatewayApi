package it.example.gateway.swagger;

import java.io.IOException;
import java.util.Map;

/**
 * Carica una specifica OpenAPI (come Map) da un URL remoto.
 */
public interface SwaggerContractLoader {

    Map<String, Object> load(String url) throws IOException, InterruptedException;
}
