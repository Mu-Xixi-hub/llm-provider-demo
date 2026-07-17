package com.example.llmprovider;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LlmProviderApiTest {
    @Autowired MockMvc mvc;

    @Test void listProvidersMasksApiKey() throws Exception {
        mvc.perform(get("/api/llm/providers"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].apiKey").value("******"));
    }
    @Test void mockChatSupportsPlainRecipe() throws Exception {
        mvc.perform(post("/api/llm/chat").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"providerId\":\"mock\",\"message\":\"你好\",\"recipe\":\"plain\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.recipe").value("PLAIN"))
                .andExpect(jsonPath("$.content").value("[mock/plain] 收到消息：你好"));
    }
    @Test void mockEmbeddingHasEightDimensions() throws Exception {
        mvc.perform(post("/api/llm/embed").contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"hello\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.embedding.length()").value(8));
    }
}
