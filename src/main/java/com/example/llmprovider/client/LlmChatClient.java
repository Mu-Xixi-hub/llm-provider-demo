package com.example.llmprovider.client;

import com.example.llmprovider.model.ClientRecipe;
import com.example.llmprovider.model.ProviderSnapshot;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

public class LlmChatClient {
    private final ProviderSnapshot provider;
    private final ClientRecipe recipe;
    private final RestClient restClient;

    public LlmChatClient(ProviderSnapshot provider, ClientRecipe recipe, RestClient.Builder builder) {
        this.provider = provider;
        this.recipe = recipe;
        this.restClient = provider.baseUrl().startsWith("mock://") ? null : builder.baseUrl(provider.baseUrl()).build();
    }

    public String chat(String message) {
        if (restClient == null) {
            return "[mock/" + recipe.name().toLowerCase() + "] 收到消息：" + message;
        }
        Map<String, Object> body = Map.of(
                "model", provider.model(),
                "temperature", provider.temperature(),
                "messages", List.of(Map.of("role", "user", "content", message))
        );
        OpenAiChatResponse response = restClient.post()
                .uri(ApiPathResolver.chatPath(provider.baseUrl()))
                .contentType(MediaType.APPLICATION_JSON)
                .headers(h -> h.setBearerAuth(provider.apiKey()))
                .body(body)
                .retrieve()
                .body(OpenAiChatResponse.class);
        if (response == null || response.choices() == null || response.choices().isEmpty()) {
            throw new IllegalStateException("模型没有返回任何内容");
        }
        return response.choices().get(0).message().content();
    }

    public ClientRecipe recipe() { return recipe; }
    public record OpenAiChatResponse(List<Choice> choices) {}
    public record Choice(Message message) {}
    public record Message(String role, String content) {}
}
