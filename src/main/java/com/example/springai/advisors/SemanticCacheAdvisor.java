package com.example.springai.advisors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;

import java.util.List;
import java.util.Map;

public class SemanticCacheAdvisor implements CallAdvisor {

    private static final Logger logger =
            LoggerFactory.getLogger(SemanticCacheAdvisor.class);

    private final VectorStore vectorStore;

    public SemanticCacheAdvisor(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    @Override
    public ChatClientResponse adviseCall(
            ChatClientRequest request,
            CallAdvisorChain chain) {

        String question = request.prompt()
                .getUserMessage()
                .getText();

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(1)
                .similarityThreshold(0.85)
                .build();

        List<Document> documents =
                vectorStore.similaritySearch(searchRequest);

        if (!documents.isEmpty()) {

            logger.info("Resposta encontrada no cache semântico.");

            Document cachedDocument = documents.getFirst();

            String cachedAnswer =
                    (String) cachedDocument.getMetadata().get("answer");

            AssistantMessage assistantMessage =
                    new AssistantMessage(cachedAnswer);

            Generation generation =
                    new Generation(assistantMessage);

            ChatResponse chatResponse =
                    new ChatResponse(List.of(generation));

            return ChatClientResponse.builder()
                    .chatResponse(chatResponse)
                    .context(request.context())
                    .context("semantic-cache-hit", true)
                    .build();
        }

        ChatClientResponse response =
                chain.nextCall(request);

        if (response.chatResponse() != null && !response.chatResponse().hasToolCalls()) {
            String answer = response.chatResponse()
                    .getResult()
                    .getOutput()
                    .getText();

            Document document = new Document(
                    question,
                    Map.of(
                            "answer", answer
                    )
            );

            vectorStore.add(List.of(document));

            logger.info("Pergunta adicionada ao cache semântico.");
        }

        return response;
    }

    @Override
    public String getName() {
        return "SemanticCacheAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}