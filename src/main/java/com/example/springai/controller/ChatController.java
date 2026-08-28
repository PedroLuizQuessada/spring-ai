package com.example.springai.controller;

import com.example.springai.dto.CidadesDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatClient chatClient;

    @Value("classpath:/promptTemplates/emailPromptTemplate.st")
    private Resource emailPromptTemplate;

    @Value("classpath:/promptTemplates/systemPromptTemplate.st")
    private Resource systemPromptTemplate;

    public ChatController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "default"))
//                .stream().content();
                .call().content();
    }

    @GetMapping("/email")
    public String emailResponse(@RequestParam("customerName") String customerName, @RequestParam("customerMessage") String customerMessage) {
        return chatClient
                .prompt()
//                .advisors(new TokenUsageAuditAdvisor())
                .system("Você é um assistente de profissionais de serviço ao cliente que ajuda a esboçar respostas de e-mail para aumentar a produtividade do time de suporte ao cliente")
                .user(promptUserSpec ->
                        promptUserSpec.text(emailPromptTemplate)
                                .param("customerName", customerName)
                                .param("customerMessage", customerMessage)
                )
                .call().content();
    }

    @GetMapping("/prompt-stuffing")
    public String promptStuffing(@RequestParam String message) {
        return chatClient
                .prompt()
                .system(systemPromptTemplate)
                .user(message)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, "default"))
                .call().content();
    }

    @GetMapping("/dto")
    public ResponseEntity<CidadesDto> dto(@RequestParam String message) {
        CidadesDto cidadesDto = chatClient
                .prompt()
                .user(message)
                .call().entity(CidadesDto.class);
        return ResponseEntity.ok(cidadesDto);
    }
}
