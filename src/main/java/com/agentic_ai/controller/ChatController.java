package com.agentic_ai.controller;

import com.agentic_ai.dto.ChatRequest;
import com.agentic_ai.dto.ChatResponse;
import com.agentic_ai.service.MemoryService;
import com.agentic_ai.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final ChatClient chatClient;
    private final MemoryService memoryService;
    private final RagService ragService;

    // Basic chat with memory
    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {

        // Get conversation history from Redis
        List<String> history = memoryService.getHistory(request.sessionId());
        String historyText = history.isEmpty() ? "" :
                "Previous conversation:\n" + String.join("\n", history) + "\n\n";

        String reply = chatClient.prompt()
                .system("You are a helpful AI assistant. " + historyText)
                .user(request.message())
                .call()
                .content();

        // Save to Redis
        memoryService.addMessage(request.sessionId(), "user", request.message());
        memoryService.addMessage(request.sessionId(), "assistant", reply);

        return new ChatResponse(reply, request.sessionId());
    }

    // Streaming chat
    @GetMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message,
                               @RequestParam String sessionId) {
        List<String> history = memoryService.getHistory(sessionId);
        String historyText = history.isEmpty() ? "" :
                "Previous conversation:\n" + String.join("\n", history) + "\n\n";

        return chatClient.prompt()
                .system("You are a helpful AI assistant. " + historyText)
                .user(message)
                .stream()
                .content();
    }

    // RAG ask with memory
    @GetMapping("/ask")
    public ChatResponse ask(@RequestParam String q,
                            @RequestParam String sessionId) {
        String reply = ragService.ask(q);
        memoryService.addMessage(sessionId, "user", q);
        memoryService.addMessage(sessionId, "assistant", reply);
        return new ChatResponse(reply, sessionId);
    }

    // Clear session memory
    @DeleteMapping("/memory/{sessionId}")
    public ResponseEntity<String> clearMemory(@PathVariable String sessionId) {
        memoryService.clearHistory(sessionId);
        return ResponseEntity.ok("Memory cleared for session: " + sessionId);
    }
}