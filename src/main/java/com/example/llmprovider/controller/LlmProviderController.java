package com.example.llmprovider.controller;

import com.example.llmprovider.dto.ProviderRequest;
import com.example.llmprovider.dto.ProviderResponse;
import com.example.llmprovider.service.LlmProviderConfigService;
import com.example.llmprovider.service.LlmProviderRegistry;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
public class LlmProviderController {
    private final LlmProviderConfigService configService;
    private final LlmProviderRegistry registry;

    @GetMapping("/providers") public List<ProviderResponse> list() { return configService.list(); }
    @GetMapping("/providers/{id}") public ProviderResponse get(@PathVariable String id) { return configService.get(id); }
    @PostMapping("/providers") @ResponseStatus(HttpStatus.CREATED)
    public ProviderResponse create(@Valid @RequestBody ProviderRequest r) { return configService.save(null, r); }
    @PutMapping("/providers/{id}") public ProviderResponse update(@PathVariable String id, @Valid @RequestBody ProviderRequest r) { return configService.save(id, r); }
    @DeleteMapping("/providers/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) { configService.delete(id); }

    @PutMapping("/defaults") public Map<String, String> defaults(@RequestBody DefaultRequest r) {
        configService.setDefaults(r.chatProviderId(), r.embeddingProviderId());
        return Map.of("chatProviderId", r.chatProviderId(), "embeddingProviderId", r.embeddingProviderId());
    }
    @PostMapping("/chat") public Map<String, String> chat(@RequestBody ChatRequest r) {
        var client = switch (r.recipe() == null ? "default" : r.recipe().toLowerCase()) {
            case "plain" -> registry.getPlainChatClient(r.providerId());
            case "voice" -> registry.getVoiceChatClient(r.providerId());
            default -> r.providerId() == null ? registry.getDefaultChatClient() : registry.getChatClient(r.providerId());
        };
        return Map.of("providerId", r.providerId() == null ? "default" : r.providerId(), "recipe", client.recipe().name(), "content", client.chat(r.message()));
    }
    @PostMapping("/embed") public Map<String, Object> embed(@RequestBody EmbedRequest r) {
        return Map.of("providerId", r.providerId() == null ? "default" : r.providerId(), "embedding", registry.getEmbeddingModel(r.providerId()).embed(r.text()));
    }
    @GetMapping("/cache") public Map<String, Integer> cache() { return registry.cacheStats(); }
    @PostMapping("/reload") public Map<String, String> reload() { registry.reload(); return Map.of("message", "缓存已清空，下次请求会重新创建客户端"); }

    public record ChatRequest(String providerId, @NotBlank String message, String recipe) {}
    public record EmbedRequest(String providerId, @NotBlank String text) {}
    public record DefaultRequest(@NotBlank String chatProviderId, @NotBlank String embeddingProviderId) {}
}
