package org.vvs.vroom.frontoffice.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.vvs.vroom.frontoffice.service.ApiService;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
public class ApiServiceImpl implements ApiService {

    @Value("${api.base-url}")
    private String apiUrl;

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public <T> T get(String url, Class<T> responseType, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + url))
                .GET();
        applyHeaders(builder, headers);
        return execute(builder.build(), responseType);
    }

    @Override
    public <T> T post(String url, Object body, Class<T> responseType, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + url))
                .header("Content-Type", "application/json")
                .POST(toBodyPublisher(body));
        applyHeaders(builder, headers);
        return execute(builder.build(), responseType);
    }

    @Override
    public <T> T put(String url, Object body, Class<T> responseType, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + url))
                .header("Content-Type", "application/json")
                .PUT(toBodyPublisher(body));
        applyHeaders(builder, headers);
        return execute(builder.build(), responseType);
    }

    @Override
    public <T> T delete(String url, Class<T> responseType, Map<String, String> headers) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl + url))
                .DELETE();
        applyHeaders(builder, headers);
        return execute(builder.build(), responseType);
    }

    private void applyHeaders(HttpRequest.Builder builder, Map<String, String> headers) {
        if (headers != null) headers.forEach(builder::header);
    }

    private HttpRequest.BodyPublisher toBodyPublisher(Object body) {
        if (body == null) return HttpRequest.BodyPublishers.noBody();
        try {
            return HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body));
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize request body", e);
        }
    }

    private <T> T execute(HttpRequest request, Class<T> responseType) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (responseType == Void.class || response.body() == null || response.body().isBlank()) return null;
            return objectMapper.readValue(response.body(), responseType);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("HTTP request failed: " + e.getMessage(), e);
        }
    }
}

