package com.example.llmprovider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record ProviderRequest(
        @NotBlank String id,
        @NotBlank String displayName,
        @NotBlank String baseUrl,
        String apiKey,
        @NotBlank String model,
        String embeddingModel,
        @Positive Integer embeddingDimensions,
        boolean supportsEmbedding,
        Double temperature,
        Boolean enabled) {}
