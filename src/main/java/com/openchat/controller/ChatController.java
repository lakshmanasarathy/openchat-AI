package com.openchat.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.openchat.service.ChatService;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody ChatRequest request) {

        String reply = chatService.generateReply(request.message());

        return ResponseEntity.ok(
                new ChatResponse(reply)
        );
    }

    public record ChatRequest(String message) {}

    public record ChatResponse(String reply) {}
    
    
}