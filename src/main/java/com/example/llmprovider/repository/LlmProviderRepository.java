package com.example.llmprovider.repository;

import com.example.llmprovider.entity.LlmProviderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LlmProviderRepository extends JpaRepository<LlmProviderEntity, String> {}
