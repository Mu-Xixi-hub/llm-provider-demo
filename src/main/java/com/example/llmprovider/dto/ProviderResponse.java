package com.example.llmprovider.dto;

import com.example.llmprovider.entity.LlmProviderEntity;

public record ProviderResponse(String id, String displayName, String baseUrl, String apiKey,
                               String model, String embeddingModel, Integer embeddingDimensions,
                               boolean supportsEmbedding, double temperature, boolean enabled) {
    public static ProviderResponse from(LlmProviderEntity p) {
        String masked = p.getApiKey() == null || p.getApiKey().isBlank() ? "" : "******";
        return new ProviderResponse(p.getId(), p.getDisplayName(), p.getBaseUrl(), masked, p.getModel(),
                p.getEmbeddingModel(), p.getEmbeddingDimensions(), p.isSupportsEmbedding(), p.getTemperature(), p.isEnabled());
    }
}
