package com.example.llmprovider.service;

import com.example.llmprovider.config.LlmProviderProperties;
import com.example.llmprovider.dto.ProviderRequest;
import com.example.llmprovider.dto.ProviderResponse;
import com.example.llmprovider.entity.LlmGlobalSettingEntity;
import com.example.llmprovider.entity.LlmProviderEntity;
import com.example.llmprovider.repository.LlmGlobalSettingRepository;
import com.example.llmprovider.repository.LlmProviderRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LlmProviderConfigService {
    private static final Map<String, String> RECOMMENDED = Map.of("dashscope", "text-embedding-v3", "glm", "embedding-3");
    private final LlmProviderRepository providers;
    private final LlmGlobalSettingRepository settings;
    private final LlmProviderProperties properties;
    private final LlmProviderRegistry registry;

    @PostConstruct
    @Transactional
    public void seed() {
        if (providers.count() == 0) properties.getProviders().forEach((id, c) -> providers.save(fromConfig(id, c)));
        if (!settings.existsById(1L)) {
            LlmGlobalSettingEntity s = new LlmGlobalSettingEntity();
            s.setDefaultProviderId(properties.getDefaultProvider());
            s.setDefaultEmbeddingProviderId(properties.getDefaultEmbeddingProvider());
            settings.save(s);
        }
    }

    public List<ProviderResponse> list() { return providers.findAll().stream().map(ProviderResponse::from).toList(); }
    public ProviderResponse get(String id) { return ProviderResponse.from(find(id)); }

    @Transactional
    public ProviderResponse save(String pathId, ProviderRequest r) {
        String id = pathId == null ? r.id().trim() : pathId;
        if (pathId != null && !pathId.equals(r.id())) throw new IllegalArgumentException("路径 id 与请求体 id 不一致");
        validate(r);
        LlmProviderEntity p = providers.findById(id).orElseGet(LlmProviderEntity::new);
        p.setId(id); p.setDisplayName(r.displayName()); p.setBaseUrl(stripSlash(r.baseUrl()));
        if (r.apiKey() != null && !r.apiKey().isBlank() && !"******".equals(r.apiKey())) p.setApiKey(r.apiKey());
        p.setModel(r.model()); p.setEmbeddingModel(r.embeddingModel()); p.setEmbeddingDimensions(r.embeddingDimensions());
        p.setSupportsEmbedding(r.supportsEmbedding()); p.setTemperature(r.temperature() == null ? 0.7 : r.temperature());
        p.setEnabled(r.enabled() == null || r.enabled());
        ProviderResponse result = ProviderResponse.from(providers.save(p)); registry.reload(); return result;
    }

    @Transactional
    public void delete(String id) {
        var s = settings.findById(1L).orElseThrow();
        if (id.equals(s.getDefaultProviderId()) || id.equals(s.getDefaultEmbeddingProviderId()))
            throw new IllegalArgumentException("默认 Provider 不能删除，请先切换默认 Provider");
        providers.delete(find(id)); registry.reload();
    }

    @Transactional
    public void setDefaults(String chatId, String embeddingId) {
        LlmProviderEntity chat = find(chatId);
        if (!chat.isEnabled()) throw new IllegalArgumentException("默认 Chat Provider 必须启用");
        LlmProviderEntity embedding = find(embeddingId);
        if (!embedding.isEnabled() || !embedding.isSupportsEmbedding()) throw new IllegalArgumentException("默认 Embedding Provider 必须启用且支持 Embedding");
        var s = settings.findById(1L).orElseThrow(); s.setDefaultProviderId(chatId); s.setDefaultEmbeddingProviderId(embeddingId);
        settings.save(s); registry.reload();
    }

    private void validate(ProviderRequest r) {
        if (!r.supportsEmbedding()) return;
        if (r.embeddingModel() == null || r.embeddingModel().isBlank()) throw new IllegalArgumentException("支持 Embedding 时必须填写 embeddingModel");
        String m = r.embeddingModel().toLowerCase();
        if (m.startsWith("qwen") || m.startsWith("deepseek") || m.startsWith("kimi") || m.startsWith("glm-")) {
            String tip = RECOMMENDED.get(r.id().toLowerCase());
            throw new IllegalArgumentException("Embedding Model 不能填写聊天模型 '" + r.embeddingModel() + "'" + (tip == null ? "" : "，推荐 " + tip));
        }
        if (r.embeddingDimensions() == null || r.embeddingDimensions() <= 0) throw new IllegalArgumentException("向量维度必须为正整数");
    }
    private LlmProviderEntity find(String id) { return providers.findById(id).orElseThrow(() -> new IllegalArgumentException("Provider 不存在: " + id)); }
    private static String stripSlash(String s) { return s.trim().replaceAll("/+$", ""); }
    private static LlmProviderEntity fromConfig(String id, LlmProviderProperties.ProviderConfig c) {
        LlmProviderEntity p = new LlmProviderEntity(); p.setId(id); p.setDisplayName(c.getDisplayName()); p.setBaseUrl(stripSlash(c.getBaseUrl()));
        p.setApiKey(c.getApiKey()); p.setModel(c.getModel()); p.setEmbeddingModel(c.getEmbeddingModel()); p.setEmbeddingDimensions(c.getEmbeddingDimensions());
        p.setSupportsEmbedding(c.isSupportsEmbedding()); p.setTemperature(c.getTemperature()); p.setEnabled(c.isEnabled()); return p;
    }
}
