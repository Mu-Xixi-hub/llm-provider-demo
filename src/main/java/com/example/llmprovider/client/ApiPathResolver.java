package com.example.llmprovider.client;

import java.util.regex.Pattern;

public final class ApiPathResolver {
    private static final Pattern TRAILING_VERSION = Pattern.compile("/v\\d+[a-zA-Z0-9]*$");
    private ApiPathResolver() {}

    public static boolean baseUrlContainsVersion(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) return false;
        return TRAILING_VERSION.matcher(baseUrl.trim().replaceAll("/+$", "")).find();
    }
    public static String chatPath(String baseUrl) {
        return baseUrlContainsVersion(baseUrl) ? "/chat/completions" : "/v1/chat/completions";
    }
    public static String embeddingPath(String baseUrl) {
        return baseUrlContainsVersion(baseUrl) ? "/embeddings" : "/v1/embeddings";
    }
}
