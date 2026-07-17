package com.example.llmprovider.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "llm_global_setting")
@Getter @Setter @NoArgsConstructor
public class LlmGlobalSettingEntity {
    public static final Long SINGLETON_ID = 1L;
    @Id private Long id = SINGLETON_ID;
    private String defaultProviderId;
    private String defaultEmbeddingProviderId;
}
