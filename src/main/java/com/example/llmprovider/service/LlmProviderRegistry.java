package com.example.llmprovider.service;

import com.example.llmprovider.client.LlmChatClient;
import com.example.llmprovider.client.LlmEmbeddingClient;
import com.example.llmprovider.entity.LlmProviderEntity;
import com.example.llmprovider.model.ClientRecipe;
import com.example.llmprovider.model.ProviderSnapshot;
import com.example.llmprovider.repository.LlmGlobalSettingRepository;
import com.example.llmprovider.repository.LlmProviderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class LlmProviderRegistry {
    private final LlmProviderRepository providerRepository;
    private final LlmGlobalSettingRepository globalSettingRepository;
    private final RestClient.Builder restClientBuilder;
    private final Map<String, LlmChatClient> clientCache = new ConcurrentHashMap<>();
    private final Map<String, LlmEmbeddingClient> embeddingCache = new ConcurrentHashMap<>();

    public LlmChatClient getDefaultChatClient() { return getChatClient(defaultChatProviderId()); }
    public LlmChatClient getChatClient(String id) { return get(id, ClientRecipe.DEFAULT, ""); }
    public LlmChatClient getPlainChatClient(String id) { return get(id, ClientRecipe.PLAIN, ":plain"); }
    public LlmChatClient getVoiceChatClient(String id) { return get(id, ClientRecipe.VOICE, ":voice"); }
    private LlmChatClient get(String id, ClientRecipe recipe, String suffix) {
        String resolved = resolveId(id, defaultChatProviderId());
        return clientCache.computeIfAbsent(resolved + suffix,
                key -> new LlmChatClient(loadProvider(resolved), recipe, restClientBuilder.clone()));
    }

    public LlmEmbeddingClient getEmbeddingModel(String id) {
        String resolved = resolveId(id, defaultEmbeddingProviderId());
        return embeddingCache.computeIfAbsent(resolved, key -> {
            ProviderSnapshot p = loadProvider(resolved);
            if (!p.supportsEmbedding() || isBlank(p.embeddingModel())) {
                throw new IllegalArgumentException("Provider '" + resolved + "' 未配置可用的 Embedding 模型");
            }
            return new LlmEmbeddingClient(p, restClientBuilder.clone());
        });
    }

    public void reload() { clientCache.clear(); embeddingCache.clear(); }
    public Map<String, Integer> cacheStats() {
        return Map.of("chatClients", clientCache.size(), "embeddingClients", embeddingCache.size());
    }

    private ProviderSnapshot loadProvider(String id) {
        LlmProviderEntity p = providerRepository.findById(id).filter(LlmProviderEntity::isEnabled)
                .orElseThrow(() -> new IllegalArgumentException("未知或已禁用的 Provider: " + id));
        return new ProviderSnapshot(p.getId(), p.getDisplayName(), p.getBaseUrl(), p.getApiKey(), p.getModel(),
                p.getEmbeddingModel(), p.getEmbeddingDimensions(), p.isSupportsEmbedding(), p.getTemperature());
    }
    private String defaultChatProviderId() { return globalSettingRepository.findById(1L).orElseThrow().getDefaultProviderId(); }
    private String defaultEmbeddingProviderId() {
        var s = globalSettingRepository.findById(1L).orElseThrow();
        return isBlank(s.getDefaultEmbeddingProviderId()) ? s.getDefaultProviderId() : s.getDefaultEmbeddingProviderId();
    }
    private static String resolveId(String id, String fallback) { return isBlank(id) ? fallback : id.trim(); }
    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
