package com.example.ai_assistant_service.controller;

import com.example.ai_assistant_service.dto.DiagnosisRequest;
import com.example.ai_assistant_service.dto.DiagnosisResponse;
import com.example.ai_assistant_service.service.DiagnosticService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiTestController {

    private final ChatClient chatClient;

    // ChatClient.Builder Spring AI создаёт и настраивает автоматически
    public AiTestController(ChatClient.Builder builder, DiagnosticService diagnosticService) {
        this.chatClient = builder.build();
        this.diagnosticService = diagnosticService;
    }

    private final DiagnosticService diagnosticService;
    @GetMapping("/ping")
    public String ping(@RequestParam(defaultValue = "Привет! Представься как помощник оператора листогибочного станка.") String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    @PostMapping("/diagnose")
    public DiagnosisResponse diagnose(@RequestBody DiagnosisRequest request) {
        return diagnosticService.diagnose(request);
    }
}

