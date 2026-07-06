package com.youssef.multiplayerquiz.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper mapper;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.mapper = new ObjectMapper();
    }

    public JsonNode get(String path, String token) throws IOException, InterruptedException {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .header("Accept", "application/json");
        addAuth(builder, token);
        return send(builder.build());
    }

    public JsonNode post(String path, Map<String, Object> body, String token) throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(body);
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15))
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");
        addAuth(builder, token);
        return send(builder.build());
    }

    private JsonNode send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        String body = response.body() == null ? "" : response.body();
        JsonNode json;
        try {
            json = mapper.readTree(body);
        } catch (Exception e) {
            throw new RuntimeException("Réponse non JSON du serveur. Vérifiez que le backend PHP est lancé sur 127.0.0.1:8000. Réponse: " + body);
        }

        if (response.statusCode() >= 400 || (json.has("success") && !json.get("success").asBoolean())) {
            String message = json.has("message") ? json.get("message").asText() : "Erreur API";
            throw new RuntimeException(message + " | HTTP " + response.statusCode());
        }
        return json;
    }

    private void addAuth(HttpRequest.Builder builder, String token) {
        if (token != null && !token.isBlank()) {
            builder.header("Authorization", "Bearer " + token);
        }
    }
}
