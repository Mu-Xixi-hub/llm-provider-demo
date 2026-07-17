package com.example.llmprovider.client;

import com.example.llmprovider.model.ProviderSnapshot;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class LlmEmbeddingClient {
    private final ProviderSnapshot provider;
    private final RestClient restClient;

    public LlmEmbeddingClient(ProviderSnapshot provider, RestClient.Builder builder) {
        this.provider = provider;
        this.restClient = provider.baseUrl().startsWith("mock://") ? null : builder.baseUrl(provider.baseUrl()).build();
    }

    public List<Double> embed(String text) {
        if (restClient == null) {
            Random random = new Random(java.util.Arrays.hashCode(text.getBytes(StandardCharsets.UTF_8)));
            return java.util.stream.IntStream.range(0, provider.embeddingDimensions())
                    .mapToObj(i -> Math.round(random.nextDouble() * 10000.0) / 10000.0).toList();
        }
        Map<String, Object> body = Map.of("model", provider.embeddingModel(), "input", text);
        OpenAiEmbeddingResponse response = restClient.post()
                .uri(ApiPathResolver.embeddingPath(provider.baseUrl()))
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(provider.apiKey()))
                .body(body).retrieve().body(OpenAiEmbeddingResponse.class);
        if (response == null || response.data() == null || response.data().isEmpty()) {
            throw new IllegalStateException("Embedding 模型没有返回向量");
        }
        return response.data().get(0).embedding();
    }
    public record OpenAiEmbeddingResponse(List<EmbeddingData> data) {}
    public record EmbeddingData(List<Double> embedding) {}
}
