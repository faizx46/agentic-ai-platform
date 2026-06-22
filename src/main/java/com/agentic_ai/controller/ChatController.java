package com.agentic_ai.controller;


import com.agentic_ai.dto.ChatRequest;
import com.agentic_ai.dto.ChatResponse;
import com.agentic_ai.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient chatClient;

    @Autowired
    private RagService ragService;

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        String reply = chatClient.prompt()
                .system("You are a helpful AI assistant.")
                .user(request.message())
                .call()
                .content();

        return new ChatResponse(reply, request.sessionId());
    }
    @GetMapping("/ask")
    public ChatResponse ask(@RequestParam String q, @RequestParam String sessionId) {
        String reply = ragService.ask(q);
        return new ChatResponse(reply, sessionId);
    }
}
