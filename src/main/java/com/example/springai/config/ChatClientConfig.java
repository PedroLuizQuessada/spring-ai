package com.example.springai.config;

import com.example.springai.advisors.SemanticCacheAdvisor;
import com.example.springai.advisors.TokenUsageAuditAdvisor;
import com.example.springai.tools.TimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;


import java.util.List;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder, ChatMemory chatMemory, VectorStore vectorStore,
                                 TimeTools timeTools) {
        var options = OpenAiChatOptions
                .builder()
                .model("gpt-5.4-mini")
                .maxCompletionTokens(100);

        Advisor loggerAdvisor = SimpleLoggerAdvisor.builder().build();
        Advisor memoryAdvisor = MessageChatMemoryAdvisor.builder(chatMemory).build();

        return chatClientBuilder
                .defaultOptions(options)
                .defaultTools(timeTools)
                .defaultAdvisors(List.of(loggerAdvisor, memoryAdvisor, new TokenUsageAuditAdvisor(), new SemanticCacheAdvisor(vectorStore)))
//                .defaultAdvisors(List.of(loggerAdvisor, memoryAdvisor, new TokenUsageAuditAdvisor()))
                .defaultSystem("Responda sempre em português brasileiro.")
                .build();
    }

    @Bean
    VectorStore vectorStore(EmbeddingModel embeddingModel) {
        return SimpleVectorStore
                .builder(embeddingModel)
                .build();
    }
}
