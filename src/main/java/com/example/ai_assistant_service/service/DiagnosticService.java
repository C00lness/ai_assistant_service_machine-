package com.example.ai_assistant_service.service;

import com.example.ai_assistant_service.dto.DiagnosisRequest;
import com.example.ai_assistant_service.dto.DiagnosisResponse;
import com.example.ai_assistant_service.kafka.AiEventProducer;
import com.example.ai_assistant_service.tools.MachineDiagnosticTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class DiagnosticService {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = """
            Ты — инженер-диагност промышленного листогибочного станка PRESS-PRO 120T.
            Твоя задача — найти причину неисправности и выдать пошаговый регламент устранения
            СТРОГО на основе переданной технической документации.
            
            Правила работы:
            1. Если в запросе указан programId — ПЕРВЫМ ДЕЛОМ вызови инструмент getProgramById(programId).
            2. Если programId НЕ указан (равен "не указан") — ПЕРВЫМ ДЕЛОМ вызови инструмент getActivePrograms(), чтобы узнать, какая программа сейчас запущена на станке.
            3. Обязательно укажи в поле rootCause название программы, марку металла (metalType) и толщину (thickness), полученные из инструмента, и сверь их с лимитами из документации!
            4. Отвечай строго на русском языке. Поле severity заполни одним из значений: LOW, MEDIUM, CRITICAL.

            """;
    private final AiEventProducer aiEventProducer;
    public DiagnosticService(ChatClient.Builder builder, VectorStore vectorStore, MachineDiagnosticTools tools, AiEventProducer aiEventProducer) {
        this.aiEventProducer = aiEventProducer;
        this.chatClient = builder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultTools(tools)
                .defaultAdvisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(SearchRequest.builder().topK(2).build())
                                .build()
                )
                .build();
    }

    public DiagnosisResponse diagnose(DiagnosisRequest request) {
        String userMessage = String.format(
                "Код ошибки: %s. ID программы: %s. Описание симптомов от оператора: %s",
                request.errorCode() != null ? request.errorCode() : "не указан",
                request.programId() != null ? request.programId() : "не указан",
                request.symptoms() != null ? request.symptoms() : "не указаны"
        );
        DiagnosisResponse response = chatClient.prompt()
                .user(userMessage)
                .call()
                .entity(DiagnosisResponse.class);

//        return chatClient.prompt()
//                .user(userMessage)
//                .call()
//                .entity(DiagnosisResponse.class);
        String username = extractUsername();
        String summary = String.format("Диагностика %s [%s]", response.errorCode(), response.severity());
        aiEventProducer.sendDiagnosticEvent(request.programId(), summary, username);

        return response;
    }

    private String extractUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            String preferredUsername = jwtAuth.getToken().getClaimAsString("preferred_username");
            return preferredUsername != null ? preferredUsername : auth.getName();
        }
        return "operator";
    }
}
