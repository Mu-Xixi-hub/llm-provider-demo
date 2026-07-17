package com.example.llmprovider.model;

public record ProviderSnapshot(
        // 从数据库中读取 Provider 配置后，复制出一份只读的配置快照，交给 ChatClient 使用。
        String id, String displayName, String baseUrl, String apiKey, String model,
        String embeddingModel, Integer embeddingDimensions, boolean supportsEmbedding,
        double temperature) {}
