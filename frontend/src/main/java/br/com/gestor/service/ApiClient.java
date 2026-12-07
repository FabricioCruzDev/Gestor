package br.com.gestor.service;

import br.com.gestor.model.Asset;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.Map;
import java.util.HashMap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ApiClient {

    private static final String BASE_URL = "http://127.0.0.1:8000";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public ApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();

        this.objectMapper = new ObjectMapper();
    }


//    Health
    public CompletableFuture<String> healthCheck() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/health"))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        return httpClient.sendAsync(
                request, HttpResponse.BodyHandlers.ofString()).thenApply(response -> {

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                throw new CompletionException(
                        new RuntimeException(
                                "Erro HTTP: " + response.statusCode()
                        )
                );
            }

            return response.body();
        });
    }


//    Get
    public CompletableFuture<List<Asset>> getAssets() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/assets/"))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        return httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenApply(response -> {
            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {
                throw new CompletionException(
                        new RuntimeException(
                                "ERRO HTTP: " + response.statusCode()
                        )
                );
            }

            try {
                return objectMapper.readValue(
                        response.body(),
                        new TypeReference<List<Asset>>() {}
                );
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        });
    }


//    Create
    public CompletableFuture<String> createAsset(
                String ticker, String name, String assetType, String sector) {
        try {
            Map<String, String> assetData = new HashMap<>();

            assetData.put("ticker", ticker);
            assetData.put("name", name);
            assetData.put("asset_type", assetType);
            assetData.put("sector", sector);

            String json = objectMapper.writeValueAsString(assetData);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "/assets/"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return httpClient.sendAsync(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            ).thenApply(response -> {
                if (response.statusCode() < 200 ||
                        response.statusCode() >= 300) {
                    throw new CompletionException(
                            new RuntimeException(
                                    "Erro HTTP " +
                                            response.statusCode() +
                                            ": " + response.body()
                            )
                    );
                }
                return response.body();
            });
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }


//    Get Types
    public CompletableFuture<List<String>> getAssetTypes() {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/assets/types"))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .GET()
                .build();

        return httpClient.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofString()
        ).thenApply(response -> {

            if (response.statusCode() < 200 ||
                    response.statusCode() >= 300) {

                throw new CompletionException(
                        new RuntimeException(
                                "Erro HTTP" +
                                        response.statusCode() +
                                        ": " + response.body()
                        )
                );
            }

            try {
                return objectMapper.readValue(
                        response.body(),
                        new TypeReference<List<String>>() {}
                );
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        });
    }


//    Update
    public CompletableFuture<String> updateAsset(
            int assetId,
            String name,
            String assetType,
            String sector
    ) {

        try {
            Map<String, String> assetData = new HashMap<>();

            assetData.put("name", name);
            assetData.put("asset_type", assetType);
            assetData.put("sector", sector);

            String json = objectMapper.writeValueAsString(assetData);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(   URI.create(BASE_URL + "/assets/" + assetId))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply( response -> {
                if (response.statusCode() < 200 || response.statusCode() >= 300) {

                    throw new CompletionException(
                            new RuntimeException(
                                    "Erro HTTP " + response.statusCode() + ": " + response.body()
                            )
                    );
                }

                return response.body();
            });
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }


//    Delete
    public CompletableFuture<Void> deleteAsset(int assetId) {

        HttpRequest request = HttpRequest.newBuilder()
                .uri( URI.create(BASE_URL + "/assets/" + assetId))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json")
                .DELETE()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() < 200 || response.statusCode() >= 300) {

                        throw new CompletionException(
                                new RuntimeException(
                                        "Erro HTTP " + response.statusCode() + ": " + response.body()

                                )
                        );
                    }

                    return null;
                });
    }
}
